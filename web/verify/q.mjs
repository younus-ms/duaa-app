import { spawn } from 'node:child_process';
const FILE='file:///downloads/duas-app.html';
const chrome=spawn('/usr/bin/google-chrome',['--headless=new','--remote-debugging-port=9351','--no-sandbox','--disable-gpu','--user-data-dir=/tmp/chromeprof-q','--allow-file-access-from-files','about:blank'],{stdio:['ignore','ignore','ignore']});
const sleep=ms=>new Promise(r=>setTimeout(r,ms));
async function ws(){ for(let i=0;i<80;i++){ try{ const r=await fetch('http://127.0.0.1:9351/json/list'); const l=await r.json(); const p=l.find(t=>t.type==='page'); if(p) return p.webSocketDebuggerUrl; }catch(e){} await sleep(250);} throw new Error('no target'); }
class C{ constructor(u){ this.ws=new WebSocket(u); this.id=0; this.p=new Map(); this.ready=new Promise(r=>this.ws.addEventListener('open',r));
 this.ws.addEventListener('message',ev=>{ const m=JSON.parse(ev.data); if(m.id&&this.p.has(m.id)){ const{res,rej}=this.p.get(m.id); this.p.delete(m.id); m.error?rej(new Error(JSON.stringify(m.error))):res(m.result);} }); }
 send(method,params={}){ const id=++this.id; return new Promise((res,rej)=>{ this.p.set(id,{res,rej}); this.ws.send(JSON.stringify({id,method,params})); }); }
 async ev(e){ const r=await this.send('Runtime.evaluate',{expression:e,awaitPromise:true,returnByValue:true}); if(r.exceptionDetails) throw new Error('EVAL '+JSON.stringify(r.exceptionDetails).slice(0,300)); return r.result.value; } }
const c=new C(await ws()); await c.ready; await c.send('Page.enable'); await c.send('Runtime.enable');
await c.send('Emulation.setDeviceMetricsOverride',{width:390,height:844,deviceScaleFactor:2,mobile:true});
await c.send('Page.navigate',{url:FILE+'#/1'}); await sleep(900);
console.log(await c.ev(`(()=>{
  const q=document.getElementById('q');
  const out={};
  for (const v of ['اغفر','الغفار','قدَّمت','رحمتك']){
    q.value=v; q.dispatchEvent(new Event('input',{bubbles:true}));
    out[v]={note:document.querySelector('.count-note').textContent.trim(),
            badges:[...document.querySelectorAll('.tag.book')].map(e=>e.textContent).slice(0,6),
            cards:document.querySelectorAll('#app .dua').length};
  }
  return JSON.stringify(out);
})()`));
chrome.kill(); process.exit(0);
