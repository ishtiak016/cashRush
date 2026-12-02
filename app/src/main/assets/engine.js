/* Pure game rules, independently testable in Node. Amounts use integer minor units. */
(function(root){
  'use strict';
  const currencies={USD:{name:'US Dollar',symbol:'$',flag:'🇺🇸',unit:100,notes:[10000,5000,2000,1000,500,100,50,25,10,5,1]},BDT:{name:'Bangladeshi Taka',symbol:'৳',flag:'🇧🇩',unit:100,notes:[100000,50000,20000,10000,5000,2000,1000,500,200,100]},EUR:{name:'Euro',symbol:'€',flag:'🇪🇺',unit:100,notes:[10000,5000,2000,1000,500,200,100,50,20,10,5,1]},GBP:{name:'British Pound',symbol:'£',flag:'🇬🇧',unit:100,notes:[5000,2000,1000,500,200,100,50,20,10,5,2,1]},INR:{name:'Indian Rupee',symbol:'₹',flag:'🇮🇳',unit:100,notes:[50000,20000,10000,5000,2000,1000,500,200,100]},JPY:{name:'Japanese Yen',symbol:'¥',flag:'🇯🇵',unit:1,notes:[10000,5000,1000,500,100,50,10,5,1]}};
  const modes=['classic','time','cashier','daily'];
  const sum=a=>a.reduce((s,n)=>s+n,0);
  const rand=(seed)=>()=>{seed=(Math.imul(seed,1664525)+1013904223)>>>0;return seed/4294967296;};
  const day=()=>{const d=new Date();return d.getFullYear()+'-'+String(d.getMonth()+1).padStart(2,'0')+'-'+String(d.getDate()).padStart(2,'0');};
  function format(code,n){const c=currencies[code];return c.symbol+(n/c.unit).toLocaleString('en-US',{minimumFractionDigits:c.unit===1?0:2,maximumFractionDigits:c.unit===1?0:2});}
  function denomination(code,n){const c=currencies[code];return c.symbol+(n/c.unit).toLocaleString('en-US',{maximumFractionDigits:2});}
  function puzzle(code,mode,level,dayKey=day()){
    const c=currencies[code];const seed=mode==='daily'?Number(dayKey.replace(/-/g,''))+code.charCodeAt(0):level*179+code.charCodeAt(0)*53+(modes.indexOf(mode)+1)*991;
    const r=rand(seed);const whole=c.notes.filter(n=>n>=c.unit);const notes=(level<4?whole.slice(Math.max(0,whole.length-6)):level<9?whole:c.notes).slice();
    const count=Math.min(7,2+Math.floor(level/4));const solution=Array.from({length:count},()=>notes[Math.floor(r()*notes.length)]);
    const target=sum(solution);const price=notes[Math.floor(r()*notes.length)]+notes[Math.floor(r()*notes.length)];
    return {target,notes,solution,price,paid:price+target,seconds:mode==='time'?Math.max(18,40-Math.floor(level/3)):null};
  }
  function defaults(){return {currency:'USD',coins:100,best:0,unlocked:{},stars:{},sound:true,music:false,vibration:true,theme:'dark',dailyReward:'',dailyDone:'',played:0,wins:0};}
  function hydrate(raw){const d=defaults(); if(!raw||typeof raw!=='object')return d; for(const k of ['coins','best','played','wins'])if(Number.isSafeInteger(raw[k])&&raw[k]>=0)d[k]=raw[k];for(const k of ['sound','music','vibration'])if(typeof raw[k]==='boolean')d[k]=raw[k];if(currencies[raw.currency])d.currency=raw.currency;if(raw.theme==='light')d.theme='light';for(const k of ['dailyReward','dailyDone'])if(typeof raw[k]==='string')d[k]=raw[k];for(const mode of modes)for(const code of Object.keys(currencies)){const key=code+':'+mode;const value=raw.unlocked?.[key];if(Number.isSafeInteger(value)&&value>=1)d.unlocked[key]=Math.min(1000,value);}if(raw.stars&&typeof raw.stars==='object')for(const [k,v] of Object.entries(raw.stars))if(/^[A-Z]{3}:(classic|time|cashier):\d{1,4}$/.test(k)&&Number.isInteger(v)&&v>=1&&v<=3)d.stars[k]=v;return d;}
  const api={currencies,modes,sum,day,format,denomination,puzzle,defaults,hydrate};if(typeof module==='object'&&module.exports)module.exports=api;else root.CashEngine=api;
})(typeof globalThis!=='undefined'?globalThis:this);
