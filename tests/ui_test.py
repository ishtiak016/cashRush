from pathlib import Path
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from functools import partial
from threading import Thread
from playwright.sync_api import sync_playwright
import json, os
root=Path(__file__).resolve().parents[1]; assets=root/'app/src/main/assets'; out=root/'store'/'ui-previews';out.mkdir(parents=True,exist_ok=True)
class QuietHandler(SimpleHTTPRequestHandler):
    def log_message(self,*args): pass
server=ThreadingHTTPServer(('127.0.0.1',0),partial(QuietHandler,directory=str(assets)));Thread(target=server.serve_forever,daemon=True).start()
with sync_playwright() as p:
    browser=p.chromium.launch(executable_path=os.environ.get('CHROMIUM_PATH','/usr/bin/chromium'),args=['--no-sandbox'])
    page=browser.new_page(viewport={'width':360,'height':800},device_scale_factor=3,is_mobile=True,has_touch=True)
    errors=[]; page.on('pageerror',lambda err: errors.append(str(err)))
    page.goto(f'http://127.0.0.1:{server.server_port}/index.html');page.locator('.splash').wait_for();page.screenshot(path=str(out/'01-splash.png'));page.locator('[data-act="levels:classic"]').wait_for();page.screenshot(path=str(out/'02-home.png'))
    def tap(act):page.locator(f'[data-act="{act}"]').first.click()
    tap('levels:classic');page.screenshot(path=str(out/'03-levels.png'));assert page.locator('[data-act="start:2"]').is_disabled();tap('start:1')
    s=page.evaluate("JSON.parse(localStorage.getItem('cashrush-session-v1'))");assert s['game']['target']>0
    for n in s['game']['solution']:tap('note:'+str(n))
    page.screenshot(path=str(out/'04-gameplay.png'));tap('submit');page.locator('text=Level Complete!').wait_for();page.wait_for_timeout(2500);page.screenshot(path=str(out/'05-complete.png'))
    tap('next');assert page.locator('h1').inner_text()=='Level 2';tap('pause');tap('savehome');assert page.locator('[data-act="continue"]').is_visible();tap('continue');assert page.locator('h1').inner_text()=='Level 2'
    for i in range(3):tap('submit')
    page.locator('text=Game Over').wait_for();page.screenshot(path=str(out/'06-gameover.png'));tap('home');tap('currency');page.screenshot(path=str(out/'07-currency.png'));tap('currency:BDT');tap('back');tap('settings');page.screenshot(path=str(out/'08-settings.png'));tap('toggle:sound');assert page.locator('[data-act="toggle:sound"]').get_attribute('aria-checked')=='false';tap('theme');assert page.locator('body').get_attribute('class')=='light';tap('theme');tap('back');tap('levels:time');tap('start:1');assert 's' in page.locator('#clock').inner_text();tap('pause');tap('savehome');tap('continue');tap('pause');tap('savehome');tap('currency');tap('currency:USD');tap('confirmcurrency');tap('back');tap('levels:cashier');tap('start:1');assert page.locator('.cashier-details').is_visible();tap('pause');tap('savehome');tap('dailyreward');page.reload();page.locator('[data-act="levels:classic"]').wait_for();data=page.evaluate("JSON.parse(localStorage.getItem('cashrush-state-v1'))");assert data['unlocked']['USD:classic']==2;assert data['currency']=='USD';assert data['sound']==False;assert data['dailyReward'];assert not errors,errors
    browser.close()
server.shutdown();print('PASS: 8 screens, correct/incorrect submissions, unlock, retry state, saved round, currencies, timed mode, cashier, settings, daily reward and persistence. No JavaScript page errors.')
