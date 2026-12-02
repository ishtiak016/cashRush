#!/usr/bin/env node
import { spawn } from 'node:child_process';
import { mkdir, writeFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const project = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const output = path.join(project, 'store', 'screenshots');
const chrome = process.env.CHROME_PATH || '/usr/bin/google-chrome';
const webPort = 8765;
const debugPort = 9223;
const sleep = ms => new Promise(resolve => setTimeout(resolve, ms));

await mkdir(output, { recursive: true });
const server = spawn('python3', ['-m', 'http.server', String(webPort), '--directory', path.join(project, 'app/src/main/assets')], { stdio: 'ignore' });
const browser = spawn(chrome, [
  '--headless', '--no-sandbox', '--disable-gpu', '--hide-scrollbars',
  `--remote-debugging-port=${debugPort}`, '--window-size=360,640',
  `http://127.0.0.1:${webPort}/index.html`
], { stdio: 'ignore' });

let socket;
try {
  let target;
  for (let attempt = 0; attempt < 40; attempt++) {
    try {
      const pages = await fetch(`http://127.0.0.1:${debugPort}/json`).then(r => r.json());
      target = pages.find(page => page.type === 'page');
      if (target) break;
    } catch {}
    await sleep(150);
  }
  if (!target) throw new Error('Chrome debugging target did not start.');

  socket = new WebSocket(target.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => { socket.addEventListener('open', resolve, { once: true }); socket.addEventListener('error', reject, { once: true }); });
  let nextId = 1;
  const waiting = new Map();
  socket.addEventListener('message', event => {
    const message = JSON.parse(event.data);
    if (!message.id || !waiting.has(message.id)) return;
    const { resolve, reject } = waiting.get(message.id);
    waiting.delete(message.id);
    if (message.error) reject(new Error(message.error.message)); else resolve(message.result);
  });
  const command = (method, params = {}) => new Promise((resolve, reject) => {
    const id = nextId++;
    waiting.set(id, { resolve, reject });
    socket.send(JSON.stringify({ id, method, params }));
  });
  const evaluate = expression => command('Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true });
  const click = async action => { await evaluate(`document.querySelector('[data-act="${action}"]').click()`); await sleep(250); };
  const shot = async name => {
    const { data } = await command('Page.captureScreenshot', { format: 'png', fromSurface: true, captureBeyondViewport: false });
    await writeFile(path.join(output, name), Buffer.from(data, 'base64'));
  };

  await command('Page.enable');
  await command('Runtime.enable');
  await command('Emulation.setDeviceMetricsOverride', { width: 360, height: 640, deviceScaleFactor: 3, mobile: true, screenWidth: 360, screenHeight: 640 });
  await command('Emulation.setTouchEmulationEnabled', { enabled: true, maxTouchPoints: 5 });
  await sleep(250);
  await shot('01-splash.png');
  await sleep(1100);
  await shot('02-home.png');
  await click('levels:classic');
  await shot('03-levels.png');
  await click('start:1');
  await shot('04-gameplay.png');
  const session = await evaluate(`JSON.parse(localStorage.getItem('cashrush-session-v1'))`);
  for (const note of session.result.value.game.solution) await click(`note:${note}`);
  await click('submit');
  await sleep(350);
  await shot('05-level-complete.png');
  await click('home');
  await click('currency');
  await shot('06-currencies.png');
  await click('back');
  await click('settings');
  await shot('07-settings.png');
  await click('back');
  await click('levels:time');
  await click('start:1');
  await shot('08-time-rush.png');
  console.log(`Created 8 Play Store screenshots in ${output}`);
} finally {
  if (socket?.readyState === WebSocket.OPEN) socket.close();
  browser.kill('SIGTERM');
  server.kill('SIGTERM');
}
