import { spawn } from 'node:child_process';
const FILE = 'file:///downloads/duas-app.html';
const chrome = spawn('/usr/bin/google-chrome', ['--headless=new','--remote-debugging-port=9343','--no-sandbox','--disable-gpu','--hide-scrollbars','--force-device-scale-factor=1','--user-data-dir=/tmp/chromeprof-chk3','--allow-file-access-from-files','about:blank'], { stdio:['ignore','ignore','ignore'] });
const sleep = ms => new Promise(r=>setTimeout(r,ms));
async function wsUrl(){ for(let i=0;i<80;i++){ try{ const r=await fetch('http://127.0.0.1:9343/json/list'); const l=await r.json(); const p=l.find(t=>t.type==='page'); if(p) return p.webSocketDebuggerUrl; }catch(e){} await sleep(250);} throw new Error('no target'); }
class CDP{
  constructor(url){ this.ws=new WebSocket(url); this.id=0; this.pending=new Map(); this.events=[];
    this.ready=new Promise(r=>this.ws.addEventListener('open',r));
    this.ws.addEventListener('message',ev=>{ const m=JSON.parse(ev.data); if(m.method) this.events.push(m);
      if(m.id&&this.pending.has(m.id)){ const {res,rej}=this.pending.get(m.id); this.pending.delete(m.id); m.error?rej(new Error(JSON.stringify(m.error))):res(m.result); } }); }
  send(method,params={}){ const id=++this.id; return new Promise((res,rej)=>{ this.pending.set(id,{res,rej}); this.ws.send(JSON.stringify({id,method,params})); }); }
  async ev(expr){ const r=await this.send('Runtime.evaluate',{expression:expr,awaitPromise:true,returnByValue:true}); if(r.exceptionDetails) throw new Error('EVAL '+JSON.stringify(r.exceptionDetails).slice(0,300)); return r.result.value; }
}
const cdp=new CDP(await wsUrl()); await cdp.ready;
await cdp.send('Page.enable'); await cdp.send('Runtime.enable'); await cdp.send('Network.enable');
try{ await cdp.send('Browser.grantPermissions',{origin:'file://',permissions:['clipboardReadWrite','clipboardSanitizedWrite']}); }catch(e){ console.log('grant:',e.message); }
const phone={w:390,h:844,dpr:2,mobile:true};
async function go(hash,setup){ await cdp.send('Emulation.setDeviceMetricsOverride',{width:phone.w,height:phone.h,deviceScaleFactor:phone.dpr,mobile:true});
  await cdp.send('Page.navigate',{url:FILE+hash}); await sleep(400); await cdp.send('Page.reload',{ignoreCache:false}); await sleep(650);
  if(setup){ await cdp.ev(setup); await sleep(400);} }
async function clickEl(sel){ const b=await cdp.ev(`(()=>{const e=document.querySelector(${JSON.stringify(sel)}); if(!e) return null; const r=e.getBoundingClientRect(); return JSON.stringify({x:r.x+r.width/2,y:r.y+r.height/2});})()`);
  if(!b){ console.log('missing',sel); return; } const {x,y}=JSON.parse(b);
  await cdp.send('Input.dispatchMouseEvent',{type:'mousePressed',x,y,button:'left',clickCount:1});
  await cdp.send('Input.dispatchMouseEvent',{type:'mouseReleased',x,y,button:'left',clickCount:1}); await sleep(400); }

await go('#/2/n/1', `localStorage.clear()`);
await clickEl('#app [data-act="copy"]');
console.log('copy(book2):', await cdp.ev(`(async()=>{ let c=''; try{ c=await navigator.clipboard.readText(); }catch(e){ c='ERR:'+e.message; } return JSON.stringify({toast:document.querySelector('.toast').textContent, clip:c}); })()`));

await go('#/1/s/1');
await clickEl('#app [data-act="copy"]');
console.log('copy(book1):', await cdp.ev(`(async()=>{ let c=''; try{ c=await navigator.clipboard.readText(); }catch(e){ c='ERR'; } return JSON.stringify({toast:document.querySelector('.toast').textContent, clip:c.slice(0,100)}); })()`));

await go('#/2/n/1');
console.log('fontsize:', await cdp.ev(`(()=>{ const a=getComputedStyle(document.documentElement).getPropertyValue('--tsize'); document.getElementById('fsplus').click(); const b=getComputedStyle(document.documentElement).getPropertyValue('--tsize'); const s=localStorage.getItem('duas.fs'); const li=document.querySelector('#app .bullets li'); return JSON.stringify({a,b,s,liFont:getComputedStyle(li).fontSize}); })()`));
console.log('theme:', await cdp.ev(`(()=>{ document.getElementById('themebtn').click(); const t=document.documentElement.getAttribute('data-theme'); const s=localStorage.getItem('duas.theme'); const bg=getComputedStyle(document.body).backgroundColor; document.getElementById('themebtn').click(); return JSON.stringify({t,s,bg,back:document.documentElement.getAttribute('data-theme')}); })()`));
console.log('overflow:', await cdp.ev(`(()=>{ const bad=[]; document.querySelectorAll('#app *').forEach(e=>{ const r=e.getBoundingClientRect(); if(r.width>0&&(r.right>window.innerWidth+1||r.left<-1)) bad.push(e.className||e.tagName); }); return JSON.stringify({docW:document.documentElement.scrollWidth,winW:window.innerWidth,bad:bad.slice(0,8)}); })()`));
console.log('header:', await cdp.ev(`(()=>{ const b=document.querySelector('.books').getBoundingClientRect(); const t=document.querySelector('.tools').getBoundingClientRect(); const s=document.querySelector('.searchbar .box').getBoundingClientRect(); return JSON.stringify({booksW:Math.round(b.width),toolsW:Math.round(t.width),searchW:Math.round(s.width),gap:Math.round(t.left-b.right)}); })()`));
const reqs=cdp.events.filter(e=>e.method==='Network.requestWillBeSent').map(e=>e.params.request.url);
const bad=reqs.filter(u=>/^https?:/.test(u)); console.log("requests:",reqs.length,"http:",bad.length,JSON.stringify(bad.slice(0,5)));
const errs=cdp.events.filter(e=>e.method==='Runtime.exceptionThrown').map(e=>e.params.exceptionDetails.exception?.description||e.params.exceptionDetails.text);
console.log('exceptions:', errs.length, JSON.stringify(errs.slice(0,4)));
chrome.kill(); process.exit(0);
