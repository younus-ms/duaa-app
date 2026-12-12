import { spawn } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
const OUT='/downloads/shots3';
fs.rmSync(OUT,{recursive:true,force:true}); fs.mkdirSync(OUT,{recursive:true});
const FILE='file:///downloads/duas-app.html';
const chrome=spawn('/usr/bin/google-chrome',['--headless=new','--remote-debugging-port=9361','--no-sandbox','--disable-gpu','--hide-scrollbars','--force-device-scale-factor=1','--user-data-dir=/tmp/chromeprof-sh4','--allow-file-access-from-files','about:blank'],{stdio:['ignore','ignore','ignore']});
const sleep=ms=>new Promise(r=>setTimeout(r,ms));
async function ws(){ for(let i=0;i<80;i++){ try{ const r=await fetch('http://127.0.0.1:9361/json/list'); const l=await r.json(); const p=l.find(t=>t.type==='page'); if(p) return p.webSocketDebuggerUrl; }catch(e){} await sleep(250);} throw new Error('no target'); }
class C{ constructor(u){ this.ws=new WebSocket(u); this.id=0; this.p=new Map(); this.events=[];
 this.ready=new Promise(r=>this.ws.addEventListener('open',r));
 this.ws.addEventListener('message',ev=>{ const m=JSON.parse(ev.data); if(m.method) this.events.push(m);
  if(m.id&&this.p.has(m.id)){ const{res,rej}=this.p.get(m.id); this.p.delete(m.id); m.error?rej(new Error(JSON.stringify(m.error))):res(m.result);} }); }
 send(method,params={}){ const id=++this.id; return new Promise((res,rej)=>{ this.p.set(id,{res,rej}); this.ws.send(JSON.stringify({id,method,params})); }); }
 async ev(e){ const r=await this.send('Runtime.evaluate',{expression:e,awaitPromise:true,returnByValue:true}); if(r.exceptionDetails) throw new Error('EVAL '+JSON.stringify(r.exceptionDetails).slice(0,300)); return r.result.value; } }
const c=new C(await ws()); await c.ready;
await c.send('Page.enable'); await c.send('Runtime.enable'); await c.send('Network.enable');
const phone={w:390,h:844,dpr:2,mobile:true}, desk={w:1280,h:900,dpr:1,mobile:false};
async function go(hash,m,setup){ await c.send('Emulation.setDeviceMetricsOverride',{width:m.w,height:m.h,deviceScaleFactor:m.dpr,mobile:m.mobile});
 await c.send('Page.navigate',{url:FILE+hash}); await sleep(350); await c.send('Page.reload',{ignoreCache:false}); await sleep(600);
 if(setup){ await c.ev(setup); await sleep(400);} }
async function snap(n){ const {data}=await c.send('Page.captureScreenshot',{format:'png',fromSurface:true}); const p=path.join(OUT,n+'.png'); fs.writeFileSync(p,Buffer.from(data,'base64')); console.log('shot',n,fs.statSync(p).size); }

await go('#/1',phone,`localStorage.clear()`);
await snap('01-home-phone');
await go('#/1',desk); await snap('02-home-desktop');
await go('#/1/s/2',phone); await snap('03-section-phone');
await go('#/1/s/2',desk); await snap('04-section-desktop');
await go('#/1',phone,`(()=>{const q=document.getElementById('q');q.value='اغفر';q.dispatchEvent(new Event('input',{bubbles:true}));})()`);
await snap('05-search-phone');
await go('#/1',desk,`(()=>{const q=document.getElementById('q');q.value='الخوف';q.dispatchEvent(new Event('input',{bubbles:true}));})()`);
await snap('06-search-desktop');
await go('#/1/s/9',phone,`localStorage.setItem('duas.theme',JSON.stringify('dark'))`);
await go('#/1/s/9',phone); await snap('07-night-phone');
await go('#/2',phone,`localStorage.setItem('duas.theme',JSON.stringify('light'))`);
await go('#/2',phone); await snap('08-b2-home-phone');
await go('#/2',desk); await snap('09-b2-home-desktop');
await go('#/2/n/7',phone); await snap('10-b2-name-phone');
await go('#/2/n/7',desk); await snap('11-b2-name-desktop');
await go('#/2/n/40',phone,`localStorage.setItem('duas.theme',JSON.stringify('dark'))`);
await go('#/2/n/40',phone); await snap('12-night-b2-phone');
await go('#/1/s/1',phone,`(()=>{localStorage.setItem('duas.theme',JSON.stringify('light'));localStorage.removeItem('duas.favs');location.hash='#/1/s/1';})()`);
await go('#/1/s/1',phone,`(()=>{const s=document.querySelectorAll('[data-act="fav"]');s[0].click();s[2].click();})()`);
await go('#/2/n/4',phone,`(()=>{document.querySelector('[data-act="fav"]').click();})()`);
await go('#/favs',phone); await snap('13-favs-phone');
await go('#/2/n/4',phone,`(()=>{for(let i=0;i<5;i++)document.getElementById('fsplus').click();})()`);
await snap('14-bigfont-b2-phone');
const reqs=c.events.filter(e=>e.method==='Network.requestWillBeSent').map(e=>e.params.request.url);
console.log('http requests:', reqs.filter(u=>/^https?:/.test(u)).length);
const errs=c.events.filter(e=>e.method==='Runtime.exceptionThrown');
console.log('exceptions:', errs.length);
chrome.kill(); process.exit(0);
