import base64, json, os

ROOT = '/downloads'
B1 = json.load(open(os.path.join(ROOT, 'duas-100.json')))
B2 = json.load(open(os.path.join(ROOT, 'asmaa-allah.json')))
font_reg = base64.b64encode(open('/tmp/naskh-reg.woff', 'rb').read()).decode()
font_bold = base64.b64encode(open('/tmp/naskh-bold.woff', 'rb').read()).decode()
b1j = json.dumps(B1, ensure_ascii=False, separators=(',', ':'))
b2j = json.dumps(B2, ensure_ascii=False, separators=(',', ':'))
assert '</' not in b1j and '</' not in b2j

HTML = r'''<!DOCTYPE html>
<html lang="ar" dir="rtl" data-theme="light">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; font-src data:; img-src data:; connect-src 'none'; base-uri 'none'; form-action 'none'">
<title>الأدعية · ١٠٠ دعاء وأسماء الله الحسنى</title>
<style>
@font-face{font-family:'NaskhApp';src:url(data:font/woff;base64,__FONT_REG__) format('woff');font-weight:400;font-style:normal;font-display:block}
@font-face{font-family:'NaskhApp';src:url(data:font/woff;base64,__FONT_BOLD__) format('woff');font-weight:700;font-style:normal;font-display:block}
:root{
  --tsize:20px;
  --bg:#f7f4ec; --bg2:#efe9dc; --fg:#1e1b16; --muted:#6d6558; --card:#fffdf8;
  --line:#e0d8c7; --accent:#0f6b4f; --accent-soft:#e3f0e9; --gold:#9a7b21;
  --ui:system-ui,-apple-system,'Segoe UI',Tahoma,sans-serif;
  --shadow:0 1px 2px rgba(60,45,20,.05),0 6px 18px rgba(60,45,20,.05);
}
html[data-theme="dark"]{
  --bg:#0f1210; --bg2:#161b17; --fg:#e9e6dd; --muted:#9d9a8e; --card:#171c18;
  --line:#2a322b; --accent:#69d3a7; --accent-soft:#1b2a23; --gold:#d8b45a;
  --shadow:0 1px 2px rgba(0,0,0,.4),0 6px 18px rgba(0,0,0,.35);
}
*{box-sizing:border-box}
html{-webkit-text-size-adjust:100%}
body{margin:0;background:var(--bg);color:var(--fg);
  font-family:'NaskhApp','Traditional Arabic','Noto Naskh Arabic','Times New Roman',serif;
  line-height:1.9;padding-bottom:56px}
a{color:inherit;text-decoration:none}
button{font:inherit;color:inherit;background:none;border:0;cursor:pointer}
.wrap{max-width:860px;margin:0 auto;padding:0 14px}
header.top{position:sticky;top:0;z-index:20;background:color-mix(in srgb,var(--bg) 88%,transparent);backdrop-filter:blur(10px);border-bottom:1px solid var(--line)}
@supports not (background:color-mix(in srgb,red,blue)){header.top{background:var(--bg)}}
.bar{display:flex;align-items:center;gap:8px;padding:10px 14px;max-width:860px;margin:0 auto}
.books{display:flex;gap:2px;background:var(--bg2);border:1px solid var(--line);border-radius:12px;padding:3px;margin-inline-end:auto}
.books a{font-family:var(--ui);font-size:12.5px;color:var(--muted);padding:6px 10px;border-radius:9px;white-space:nowrap;line-height:1.2}
.books a.on{background:var(--card);color:var(--fg);box-shadow:var(--shadow);font-weight:600}
.tools{display:flex;align-items:center;gap:2px}
.ibtn{display:inline-flex;align-items:center;justify-content:center;width:38px;height:38px;border-radius:11px;color:var(--fg);opacity:.85}
.ibtn:hover{background:var(--bg2);opacity:1}
.ibtn:active{transform:scale(.96)}
.ibtn svg{width:20px;height:20px;fill:none;stroke:currentColor;stroke-width:1.7;stroke-linecap:round;stroke-linejoin:round}
.ibtn#fsplus,.ibtn#fsminus{font-size:15px;font-weight:700;gap:1px}
.ibtn .sm{font-size:11px;font-weight:400;margin-top:6px}
.ibtn.star svg{stroke:var(--muted)}
.ibtn.star.on svg{fill:var(--gold);stroke:var(--gold)}
.ibtn.star.on{opacity:1}
.searchbar{display:flex;align-items:center;gap:8px;padding:0 14px 10px;max-width:860px;margin:0 auto}
.searchbar .box{display:flex;align-items:center;gap:8px;flex:1;background:var(--card);border:1px solid var(--line);border-radius:13px;padding:0 12px;height:42px}
.searchbar svg{width:18px;height:18px;fill:none;stroke:var(--muted);stroke-width:1.8;stroke-linecap:round;flex:none}
#q{flex:1;border:0;outline:0;background:none;color:var(--fg);font-family:'NaskhApp',serif;font-size:17px;padding:6px 0}
#q::placeholder{color:var(--muted);font-family:var(--ui);font-size:14px}
#qclear{color:var(--muted);font-size:20px;line-height:1;padding:0 2px}
main{padding-top:16px}
h1.hero{font-size:26px;margin:6px 0 2px;font-weight:700;line-height:1.5}
.hero-sub{font-family:var(--ui);color:var(--muted);font-size:13px;margin:0 0 14px}
.chips{display:flex;flex-wrap:wrap;gap:8px;margin-bottom:18px}
.chip{font-family:var(--ui);font-size:12px;background:var(--accent-soft);color:var(--accent);border-radius:999px;padding:5px 11px}
.sec-list{display:grid;gap:10px}
@media(min-width:720px){.sec-list{grid-template-columns:1fr 1fr}}
.sec{display:flex;align-items:center;gap:12px;background:var(--card);border:1px solid var(--line);border-radius:15px;padding:14px 15px;box-shadow:var(--shadow);text-align:start;width:100%}
.sec:hover{border-color:var(--accent)}
.sec .idx{flex:none;width:34px;height:34px;border-radius:10px;background:var(--accent-soft);color:var(--accent);display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700}
.sec .body{flex:1;min-width:0;display:block}
.sec .t{display:block;font-size:18.5px;font-weight:700;line-height:1.55}
.sec .m{display:block;font-family:var(--ui);font-size:12px;color:var(--muted);margin-top:2px}
.sec .arrow{color:var(--muted);flex:none}
.divider{display:flex;align-items:center;gap:10px;margin:22px 0 12px;font-family:var(--ui);font-size:12px;color:var(--muted)}
.divider::before,.divider::after{content:"";height:1px;background:var(--line);flex:1}
.appx-card{border-style:dashed}
.appx-card .idx{background:transparent;border:1px dashed var(--line);color:var(--muted)}
.dua{background:var(--card);border:1px solid var(--line);border-radius:15px;padding:12px 14px 14px;margin-bottom:12px;box-shadow:var(--shadow)}
.dua-top{display:flex;align-items:center;gap:8px;margin-bottom:6px}
.num{flex:none;min-width:30px;height:30px;padding:0 7px;border-radius:9px;background:var(--accent-soft);color:var(--accent);display:inline-flex;align-items:center;justify-content:center;font-size:15px;font-weight:700}
.tag{font-family:var(--ui);font-size:11.5px;color:var(--muted);background:var(--bg2);border-radius:8px;padding:3px 8px;max-width:100%;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
.tag.book{color:var(--accent);background:var(--accent-soft);flex:none}
.tag:not(.book){min-width:0}
.spacer{flex:1}
.dua .text{font-size:var(--tsize);line-height:2.15;margin:0;word-break:break-word}
.dua .notes{font-size:calc(var(--tsize) * .66);color:var(--muted);line-height:1.95;margin:10px 0 0;padding-inline-start:10px;border-inline-start:2px solid var(--line)}
.ibtn.done{color:var(--accent)}
.ibtn.done svg{stroke:var(--accent)}
.viewhead{display:flex;align-items:center;gap:10px;margin:4px 0 14px}
.back{display:inline-flex;align-items:center;gap:6px;font-family:var(--ui);font-size:13px;color:var(--accent);padding:6px 2px}
.viewhead h2{font-size:21px;margin:0;line-height:1.5;flex:1;text-align:start}
.empty{text-align:center;color:var(--muted);padding:36px 12px;font-family:var(--ui);font-size:14px;line-height:2}
.count-note{font-family:var(--ui);font-size:12px;color:var(--muted);margin:0 0 12px}
.pager{display:flex;justify-content:space-between;gap:10px;margin:18px 0 8px;font-family:var(--ui);font-size:13px}
.pager a{color:var(--accent);padding:8px 0}
footer{font-family:var(--ui);font-size:11.5px;color:var(--muted);text-align:center;padding:26px 14px 10px;line-height:2}
footer b{font-weight:600;color:var(--fg)}
.toast{position:fixed;inset-inline:0;bottom:18px;margin:auto;width:max-content;max-width:90%;background:var(--fg);color:var(--bg);font-family:var(--ui);font-size:13px;padding:9px 16px;border-radius:999px;opacity:0;transform:translateY(8px);transition:.18s;pointer-events:none;z-index:40}
.toast.show{opacity:.95;transform:none}
.name-list{display:grid;gap:8px}
@media(min-width:640px){.name-list{grid-template-columns:1fr 1fr}}
.nc{display:flex;align-items:center;gap:11px;background:var(--card);border:1px solid var(--line);border-radius:13px;padding:10px 12px;box-shadow:var(--shadow)}
.nc:hover{border-color:var(--accent)}
.nc .idx{flex:none;min-width:30px;height:30px;padding:0 6px;border-radius:9px;background:var(--accent-soft);color:var(--accent);display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:700}
.nc .t{flex:1;min-width:0;font-size:18px;font-weight:700;line-height:1.5;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.nc .q{font-family:var(--ui);font-size:11px;color:var(--muted);font-weight:400}
.nc .arrow{color:var(--muted);flex:none}
.nblock .nhead{display:flex;align-items:center;gap:10px;margin-bottom:4px}
.nblock h3{font-size:24px;margin:0;line-height:1.5;font-weight:700}
.nblock .qual{font-family:var(--ui);font-size:12px;color:var(--muted)}
.lbl{font-family:var(--ui);font-size:11.5px;color:var(--muted);letter-spacing:.2px;margin:12px 0 4px}
.dua .meaning{font-size:calc(var(--tsize) * .92);line-height:2.05;margin:0}
.dua .benefit{font-size:calc(var(--tsize) * .8);line-height:1.95;margin:10px 0 0;padding-top:9px;border-top:1px dashed var(--line);color:var(--muted)}
.bullets{list-style:none;margin:0;padding:0}
.bullets li{font-size:var(--tsize);line-height:2.1;padding-inline-start:18px;position:relative;margin-bottom:4px;word-break:break-word}
.bullets li::before{content:"•";position:absolute;inset-inline-start:0;color:var(--accent)}
.intro-card{background:var(--card);border:1px solid var(--line);border-radius:15px;padding:14px 16px;box-shadow:var(--shadow);margin-bottom:16px}
.intro-card .verse{font-size:calc(var(--tsize) * .95);line-height:2.1;margin:6px 0 2px}
.intro-card .ref{font-family:var(--ui);font-size:11.5px;color:var(--muted);margin:0 0 10px}
.intro-card p{margin:8px 0}
.intro-card .lv{font-size:calc(var(--tsize) * .88);line-height:1.95;margin:6px 0 0;padding-inline-start:14px;border-inline-start:2px solid var(--line)}
.item-card{background:var(--card);border:1px solid var(--line);border-radius:15px;padding:13px 15px;margin-bottom:12px;box-shadow:var(--shadow)}
.item-card .h{font-size:17.5px;font-weight:700;margin:0 0 6px}
.item-card .x{font-size:calc(var(--tsize) * .85);line-height:2;margin:0;color:var(--muted)}
</style>
</head>
<body>
<header class="top">
  <div class="bar">
    <nav class="books" id="books">
      <a href="#/1" data-book="1">١٠٠ دعاء</a>
      <a href="#/2" data-book="2">الأسماء الحسنى</a>
    </nav>
    <div class="tools">
      <button class="ibtn" id="fsminus" aria-label="تصغير الخط" title="تصغير الخط">أ<span class="sm">−</span></button>
      <button class="ibtn" id="fsplus" aria-label="تكبير الخط" title="تكبير الخط">أ<span class="sm">+</span></button>
      <button class="ibtn" id="themebtn" aria-label="الوضع الليلي" title="الوضع الليلي"></button>
      <a class="ibtn" id="favlink" href="#/favs" aria-label="المفضلة" title="المفضلة">
        <svg viewBox="0 0 24 24"><path d="M12 3.6l2.6 5.3 5.9.9-4.3 4.1 1 5.8-5.2-2.8-5.2 2.8 1-5.8L3.5 9.8l5.9-.9z"/></svg>
      </a>
    </div>
  </div>
  <div class="searchbar">
    <div class="box">
      <svg viewBox="0 0 24 24"><circle cx="11" cy="11" r="7"/><path d="M16.5 16.5L21 21"/></svg>
      <input id="q" type="search" inputmode="search" autocomplete="off" spellcheck="false" placeholder="ابحث في الكتابين…" aria-label="بحث في الكتابين">
      <button id="qclear" aria-label="مسح البحث" hidden>&times;</button>
    </div>
  </div>
</header>
<main class="wrap" id="app"></main>
<footer>
  <div>المصدران: <b>١٠٠ دعاء من الكتاب وصحيح السنة</b> — محمد صالح المنجد</div>
  <div><b>أسماء الله الحسنى</b> — دعاء الأسماء الحسنى لابن القيم الجوزية</div>
  <div>يعمل دون إنترنت، ولا يجمع أي بيانات.</div>
</footer>
<div class="toast" id="toast"></div>
<script type="application/json" id="book1">__BOOK1__</script>
<script type="application/json" id="book2">__BOOK2__</script>
<script>
(function(){
"use strict";
var B1 = JSON.parse(document.getElementById('book1').textContent);
var B2 = JSON.parse(document.getElementById('book2').textContent);
var AR = '٠١٢٣٤٥٦٧٨٩';
function ar(n){ return String(n).replace(/[0-9]/g, function(d){ return AR[+d]; }); }
function esc(s){ return String(s==null?'':s).replace(/[&<>"]/g, function(c){ return ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'})[c]; }); }
function norm(s){
  return String(s)
    .replace(/[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640]/g,'')
    .replace(/[\u0622\u0623\u0625\u0671]/g,'\u0627')
    .replace(/\u0624/g,'\u0648').replace(/\u0626/g,'\u064A')
    .replace(/\u0649/g,'\u064A').replace(/\u0629/g,'\u0647')
    .replace(/[\u0660-\u0669]/g, function(d){ return String(d.charCodeAt(0)-0x0660); })
    .replace(/[\u06F0-\u06F9]/g, function(d){ return String(d.charCodeAt(0)-0x06F0); })
    .replace(/[\u200B-\u200F\u061C\uFEFF]/g,'')
    .replace(/\s+/g,' ').trim().toLowerCase();
}

var SECS = B1.sections, APPX = B1.appendix, APPX_TITLE = APPX.title;
var CLOSING = (APPX.items.filter(function(a){ return a.section==='خاتمة'; })[0] || null);
var NAMES = B2.names;

var ALL = [];
B1.duas.forEach(function(d){
  ALL.push({ id:'b1:d'+d.number, book:1, num:d.number, kind:'dua', section:d.section, text:d.text,
             notes:d.notes||'', page:d.page,
             n:norm(d.text+' '+(d.notes||'')+' '+d.section) });
});
APPX.items.forEach(function(a,i){
  if(a.section === 'خاتمة'){ return; }
  ALL.push({ id:'b1:a'+i, book:1, num:null, kind:'dua', section:APPX_TITLE, text:a.text, notes:'',
             page:a.page, n:norm(a.text+' '+APPX_TITLE) });
});
NAMES.forEach(function(m){
  ALL.push({ id:'b2:n'+m.n, book:2, num:m.n, kind:'name', name:m.name, qualifier:m.qualifier||'',
             meaning:m.meaning, duas:m.duas||[], benefit:m.benefit, page:m.page,
             n:norm([m.name,m.qualifier||'',m.meaning,(m.duas||[]).join(' '),m.benefit].join(' ')) });
});

var LS = {
  get:function(k,d){ try{ var v=localStorage.getItem(k); return v==null?d:JSON.parse(v); }catch(e){ return d; } },
  set:function(k,v){ try{ localStorage.setItem(k, JSON.stringify(v)); }catch(e){} }
};
var favs = LS.get('duas.favs', []);
if(!Array.isArray(favs)) favs = [];
var migrated = false;
favs = favs.map(function(id){
  if(/^[da]\d+$/.test(id)){ migrated = true; return 'b1:'+id; }
  return id;
});
if(migrated){ LS.set('duas.favs', favs); }
var theme = LS.get('duas.theme', null);
var fsIdx = LS.get('duas.fs', 1);
var FS = [17,20,23,26,30,34];

var ICON = {
  moon:'<svg viewBox="0 0 24 24"><path d="M20 14.5A8.5 8.5 0 019.5 4a8.5 8.5 0 1010.5 10.5z"/></svg>',
  sun:'<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="4.2"/><path d="M12 2.5v2.2M12 19.3v2.2M4.2 4.2l1.6 1.6M18.2 18.2l1.6 1.6M2.5 12h2.2M19.3 12h2.2M4.2 19.8l1.6-1.6M18.2 5.8l1.6-1.6"/></svg>',
  star:'<svg viewBox="0 0 24 24"><path d="M12 3.6l2.6 5.3 5.9.9-4.3 4.1 1 5.8-5.2-2.8-5.2 2.8 1-5.8L3.5 9.8l5.9-.9z"/></svg>',
  copy:'<svg viewBox="0 0 24 24"><rect x="9" y="9" width="11" height="11" rx="2.2"/><path d="M15 6.5A2.5 2.5 0 0012.5 4h-6A2.5 2.5 0 004 6.5v6A2.5 2.5 0 006.5 15"/></svg>',
  check:'<svg viewBox="0 0 24 24"><path d="M4.5 12.5l4.5 4.5L19.5 6.5"/></svg>',
  fwd:'<svg viewBox="0 0 24 24" style="width:18px;height:18px;fill:none;stroke:currentColor;stroke-width:1.7;stroke-linecap:round"><path d="M14.5 5.5L8 12l6.5 6.5"/></svg>',
  back:'<svg viewBox="0 0 24 24" style="width:18px;height:18px;fill:none;stroke:currentColor;stroke-width:1.7;stroke-linecap:round"><path d="M9.5 5.5L16 12l-6.5 6.5"/></svg>'
};

var app = document.getElementById('app');
var qInput = document.getElementById('q');
var qClear = document.getElementById('qclear');
var toastEl = document.getElementById('toast');
var booksEl = document.getElementById('books');
var toastT = null;
function toast(msg){
  toastEl.textContent = msg; toastEl.classList.add('show');
  clearTimeout(toastT); toastT = setTimeout(function(){ toastEl.classList.remove('show'); }, 1600);
}
function applyFs(){ document.documentElement.style.setProperty('--tsize', FS[fsIdx] + 'px'); }
function currentTheme(){
  if(theme) return theme;
  return (window.matchMedia && matchMedia('(prefers-color-scheme: dark)').matches) ? 'dark' : 'light';
}
function applyTheme(){
  var t = currentTheme();
  document.documentElement.setAttribute('data-theme', t);
  document.getElementById('themebtn').innerHTML = t === 'dark' ? ICON.sun : ICON.moon;
}
function isFav(id){ return favs.indexOf(id) !== -1; }
function toggleFav(id){
  var i = favs.indexOf(id);
  if(i === -1){ favs.push(id); toast('أُضيف إلى المفضلة'); }
  else { favs.splice(i,1); toast('أُزيل من المفضلة'); }
  LS.set('duas.favs', favs);
  render();
}
function bookLabel(b){ return b === 1 ? '١٠٠ دعاء' : 'الأسماء الحسنى'; }
function itemById(id){ return ALL.filter(function(x){ return x.id === id; })[0]; }

function favBtn(item){
  var fav = isFav(item.id);
  return '<button class="ibtn star'+(fav?' on':'')+'" data-act="fav" data-id="'+item.id+'" aria-label="'+(fav?'إزالة من المفضلة':'إضافة إلى المفضلة')+'" aria-pressed="'+fav+'">'+ICON.star+'</button>';
}
function copyBtn(item){
  return '<button class="ibtn copy" data-act="copy" data-id="'+item.id+'" aria-label="نسخ">'+ICON.copy+'</button>';
}
function cardDua(item, opts){
  opts = opts || {};
  return '<article class="dua" data-id="'+item.id+'">'
    + '<div class="dua-top">'
    + (item.num ? '<span class="num">'+ar(item.num)+'</span>' : '<span class="num">&#8211;</span>')
    + (opts.badge ? '<span class="tag book">'+bookLabel(item.book)+'</span>' : '')
    + (opts.showSection ? '<span class="tag">'+esc(item.section)+'</span>' : '')
    + '<span class="spacer"></span>' + favBtn(item) + copyBtn(item)
    + '</div>'
    + '<p class="text">'+esc(item.text)+'</p>'
    + (item.notes ? '<p class="notes">'+esc(item.notes)+'</p>' : '')
    + '</article>';
}
function cardName(item, opts){
  opts = opts || {};
  var body = '<div class="dua-top">'
    + '<span class="num">'+ar(item.num)+'</span>'
    + (opts.badge ? '<span class="tag book">'+bookLabel(item.book)+'</span>' : '')
    + '<span class="spacer"></span>' + favBtn(item) + copyBtn(item)
    + '</div>'
    + '<div class="nhead"><h3>'+esc(item.name)+'</h3>'
    + (item.qualifier ? '<span class="qual">'+esc(item.qualifier)+'</span>' : '') + '</div>'
    + '<p class="lbl">المعنى</p><p class="meaning">'+esc(item.meaning)+'</p>'
    + '<p class="lbl">الدعاء المخصوص</p><ul class="bullets">'
    + item.duas.map(function(d){ return '<li>'+esc(d)+'</li>'; }).join('')
    + '</ul>'
    + '<p class="benefit"><b>الفائدة:</b> '+esc(item.benefit)+'</p>';
  if(opts.link){
    return '<a class="dua nblock" href="#/2/n/'+item.num+'" data-id="'+item.id+'">'+body+'</a>';
  }
  return '<article class="dua nblock" data-id="'+item.id+'">'+body+'</article>';
}
function card(item, opts){
  return item.kind === 'name' ? cardName(item, opts) : cardDua(item, opts);
}

function viewHome1(){
  var html = '<h1 class="hero">١٠٠ دعاء من الكتاب وصحيح السنة</h1>'
    + '<p class="hero-sub">محمد صالح المنجد · '+ar(SECS.length)+' قسمًا · '+ar(B1.counts.numbered_duas)+' دعاء</p>'
    + '<div class="chips"><span class="chip">'+ar(B1.counts.numbered_duas)+' دعاء مرقّم</span>'
    + '<span class="chip">'+ar(SECS.length)+' قسمًا</span>'
    + '<span class="chip">يعمل دون إنترنت</span></div>'
    + '<div class="sec-list">';
  SECS.forEach(function(s){
    html += '<a class="sec" href="#/1/s/'+s.order+'">'
      + '<span class="idx">'+ar(s.order)+'</span>'
      + '<span class="body"><span class="t">'+esc(s.title)+'</span>'
      + '<span class="m">'+ar(s.count)+' أدعية · من '+ar(s.first)+' إلى '+ar(s.last)+'</span></span>'
      + '<span class="arrow">'+ICON.fwd+'</span></a>';
  });
  html += '</div>'
    + '<div class="divider">ملحق</div>'
    + '<a class="sec appx-card" href="#/1/appendix">'
    + '<span class="idx">&#8211;</span>'
    + '<span class="body"><span class="t">'+esc(APPX_TITLE)+'</span>'
    + '<span class="m">'+ar(APPX.items.length)+' عناصر غير مرقّمة · خارج المئة</span></span>'
    + '<span class="arrow">'+ICON.fwd+'</span></a>';
  return html;
}
function viewSection(n){
  var s = SECS.filter(function(x){ return x.order === n; })[0];
  if(!s) return viewHome1();
  var items = ALL.filter(function(x){ return x.book===1 && x.kind==='dua' && x.num && x.section === s.title; });
  var prev = SECS.filter(function(x){ return x.order === n-1; })[0];
  var next = SECS.filter(function(x){ return x.order === n+1; })[0];
  return '<div class="viewhead"><a class="back" href="#/1">'+ICON.back+' الرئيسية</a></div>'
    + '<h2>'+esc(s.title)+'</h2>'
    + '<p class="count-note">'+ar(items.length)+' أدعية · من '+ar(s.first)+' إلى '+ar(s.last)+'</p>'
    + items.map(function(x){ return cardDua(x, {}); }).join('')
    + '<div class="pager">'
    + (prev ? '<a href="#/1/s/'+prev.order+'">&#8594; '+esc(prev.title)+'</a>' : '<span></span>')
    + (next ? '<a href="#/1/s/'+next.order+'">'+esc(next.title)+' &#8592;</a>' : '<span></span>')
    + '</div>';
}
function viewAppendix(){
  var items = ALL.filter(function(x){ return x.book===1 && !x.num; });
  var html = '<div class="viewhead"><a class="back" href="#/1">'+ICON.back+' الرئيسية</a></div>'
    + '<h2>'+esc(APPX_TITLE)+'</h2>'
    + '<p class="count-note">عناصر غير مرقّمة في آخر الكتاب، ليست ضمن المئة</p>'
    + items.map(function(x){ return cardDua(x, {}); }).join('');
  if(CLOSING){ html += '<article class="dua"><p class="text">'+esc(CLOSING.text)+'</p></article>'; }
  return html;
}
function viewHome2(){
  var I = B2.intro || {};
  var html = '<h1 class="hero">أسماء الله الحسنى</h1>'
    + '<p class="hero-sub">دعاء الأسماء الحسنى لابن القيم الجوزية · '+ar(NAMES.length)+' اسمًا</p>';
  if(I.verse){
    html += '<div class="intro-card">'
      + '<p class="ref">'+esc(I.lead||'')+'</p>'
      + '<p class="verse">'+esc(I.verse)+'</p>'
      + '<p class="ref">'+esc(I.verse_ref||'')+'</p>';
    if(I.levels_intro){ html += '<p>'+esc(I.levels_intro)+'</p>'; }
    (I.levels||[]).forEach(function(l){
      html += '<p class="lv"><b>'+ar(l.n)+'. '+esc(l.title)+':</b> '+esc(l.text)+'</p>';
    });
    if(I.closing){ html += '<p class="lv">'+esc(I.closing)+'</p>'; }
    html += '</div>';
  }
  html += '<div class="name-list">';
  NAMES.forEach(function(m){
    html += '<a class="nc" href="#/2/n/'+m.n+'">'
      + '<span class="idx">'+ar(m.n)+'</span>'
      + '<span class="t">'+esc(m.name)+(m.qualifier ? ' <span class="q">'+esc(m.qualifier)+'</span>' : '')+'</span>'
      + '<span class="arrow">'+ICON.fwd+'</span></a>';
  });
  html += '</div>'
    + '<div class="divider">أقسام الكتاب</div>'
    + '<div class="sec-list">'
    + '<a class="sec" href="#/2/method"><span class="idx">&#8226;</span><span class="body"><span class="t">طريقة الدعاء بالأسماء الحسنى</span><span class="m">'+ar((B2.method.ways||[]).length)+' طرق</span></span><span class="arrow">'+ICON.fwd+'</span></a>'
    + '<a class="sec" href="#/2/benefits"><span class="idx">&#8226;</span><span class="body"><span class="t">فوائد وآداب الدعاء</span><span class="m">'+ar((B2.benefits.items||[]).length)+' فوائد · '+ar((B2.etiquette.items||[]).length)+' آداب</span></span><span class="arrow">'+ICON.fwd+'</span></a>'
    + '<a class="sec" href="#/2/closing"><span class="idx">&#8226;</span><span class="body"><span class="t">'+esc((B2.closing||{}).heading||'الخاتمة')+'</span><span class="m">دعاء ختامي</span></span><span class="arrow">'+ICON.fwd+'</span></a>'
    + '</div>';
  return html;
}
function viewName(n){
  var m = NAMES.filter(function(x){ return x.n === n; })[0];
  if(!m) return viewHome2();
  var item = itemById('b2:n'+n);
  var prev = NAMES.filter(function(x){ return x.n === n-1; })[0];
  var next = NAMES.filter(function(x){ return x.n === n+1; })[0];
  return '<div class="viewhead"><a class="back" href="#/2">'+ICON.back+' قائمة الأسماء</a></div>'
    + '<p class="count-note">الاسم '+ar(n)+' من '+ar(NAMES.length)+' · صفحة '+ar(m.page)+'</p>'
    + cardName(item, {})
    + '<div class="pager">'
    + (prev ? '<a href="#/2/n/'+prev.n+'">&#8594; '+esc(prev.name)+'</a>' : '<span></span>')
    + (next ? '<a href="#/2/n/'+next.n+'">'+esc(next.name)+' &#8592;</a>' : '<span></span>')
    + '</div>';
}
function viewMethod(){
  var M = B2.method;
  var html = '<div class="viewhead"><a class="back" href="#/2">'+ICON.back+' الرئيسية</a></div>'
    + '<h2>'+esc(M.heading)+'</h2>';
  (M.ways||[]).forEach(function(w){
    html += '<div class="item-card"><p class="h">'+esc(w.title)+'</p><ul class="bullets">'
      + (w.examples||[]).map(function(e){ return '<li>'+esc(e)+'</li>'; }).join('')
      + '</ul></div>';
  });
  return html;
}
function viewBenefits(){
  var B = B2.benefits, E = B2.etiquette;
  var html = '<div class="viewhead"><a class="back" href="#/2">'+ICON.back+' الرئيسية</a></div>'
    + '<h2>'+esc(B.heading)+'</h2>';
  (B.items||[]).forEach(function(it){
    html += '<div class="item-card"><p class="h">'+ar(it.n)+'. '+esc(it.title)+'</p><p class="x">'+esc(it.text)+'</p></div>';
  });
  html += '<div class="divider">'+esc(E.heading)+'</div>';
  (E.items||[]).forEach(function(it){
    html += '<div class="item-card"><p class="h">'+ar(it.n)+'. '+esc(it.title)+'</p><p class="x">'+esc(it.text)+'</p></div>';
  });
  return html;
}
function viewClosing(){
  var C = B2.closing || {};
  var html = '<div class="viewhead"><a class="back" href="#/2">'+ICON.back+' الرئيسية</a></div>'
    + '<h2>'+esc(C.heading||'الخاتمة')+'</h2>';
  if(C.paragraph){ html += '<article class="dua"><p class="text">'+esc(C.paragraph)+'</p></article>'; }
  if(C.verse){
    html += '<div class="intro-card"><p class="ref">'+esc(C.verse_lead||'')+'</p>'
      + '<p class="verse">'+esc(C.verse)+'</p>'
      + '<p class="ref">'+esc(C.verse_ref||'')+'</p></div>';
  }
  if(C.dua){ html += '<article class="dua"><p class="text">'+esc(C.dua)+'</p></article>'; }
  if(C.updated){ html += '<p class="count-note">'+esc(C.updated)+'</p>'; }
  return html;
}
function viewSearch(q){
  var words = norm(q).split(' ').filter(Boolean);
  if(!words.length) return viewHome1();
  var hits = ALL.filter(function(x){ return words.every(function(w){ return x.n.indexOf(w) !== -1; }); });
  var c1 = hits.filter(function(x){ return x.book===1; }).length;
  var c2 = hits.length - c1;
  var html = '<h2>نتائج البحث</h2>'
    + '<p class="count-note">'+(hits.length ? ar(c1)+' في «١٠٠ دعاء» · '+ar(c2)+' في «الأسماء الحسنى»' : '')+'</p>';
  if(!hits.length){
    html += '<div class="empty">لا نتائج لـ «'+esc(q)+'»<br>جرّب كلمة أقصر، أو ابحث دون تشكيل.</div>';
  } else {
    html += hits.map(function(x){ return card(x, { badge:true, showSection:true }); }).join('');
  }
  return html;
}
function viewFavs(){
  var items = ALL.filter(function(x){ return isFav(x.id); });
  var c1 = items.filter(function(x){ return x.book===1; }).length;
  var c2 = items.length - c1;
  var html = '<div class="viewhead"><a class="back" href="#/1">'+ICON.back+' الرئيسية</a></div>'
    + '<h2>المفضلة</h2>'
    + '<p class="count-note">'+(items.length ? ar(items.length)+' عنصرًا محفوظًا على هذا الجهاز · '+ar(c1)+' من «١٠٠ دعاء» و'+ar(c2)+' من «الأسماء الحسنى»' : '')+'</p>';
  if(!items.length){
    html += '<div class="empty">لا مفضلة بعد.<br>اضغط النجمة على أي دعاء أو اسم لحفظه هنا.</div>';
  } else {
    html += items.map(function(x){ return card(x, { badge:true }); }).join('');
  }
  return html;
}

var state = { view:'home1', book:1, sec:1, name:1, q:'' };
function render(){
  var h;
  if(state.view === 'section') h = viewSection(state.sec);
  else if(state.view === 'appendix') h = viewAppendix();
  else if(state.view === 'home2') h = viewHome2();
  else if(state.view === 'name') h = viewName(state.name);
  else if(state.view === 'method') h = viewMethod();
  else if(state.view === 'benefits') h = viewBenefits();
  else if(state.view === 'closing') h = viewClosing();
  else if(state.view === 'search') h = viewSearch(state.q);
  else if(state.view === 'favs') h = viewFavs();
  else h = viewHome1();
  app.innerHTML = h;
  qClear.hidden = !qInput.value;
  var act = (state.view === 'search' || state.view === 'favs') ? 0 : (state.book || 0);
  Array.prototype.forEach.call(booksEl.children, function(a){
    var b = +a.getAttribute('data-book');
    a.className = (b === act) ? 'on' : '';
    a.setAttribute('aria-current', b === act ? 'page' : 'false');
  });
}
function parseHash(){
  var h = location.hash.replace(/^#\/?/, '');
  state = { view:'home1', book:1, sec:1, name:1, q:'' };
  if(h === '1'){ state = { view:'home1', book:1, sec:1, name:1, q:'' }; }
  else if(h.indexOf('1/s/') === 0){
    var n = parseInt(h.slice(4), 10);
    state = { view:'section', book:1, sec:(n>=1 && n<=SECS.length)?n:1, name:1, q:'' };
  }
  else if(h === '1/appendix'){ state = { view:'appendix', book:1, sec:1, name:1, q:'' }; }
  else if(h === '2'){ state = { view:'home2', book:2, sec:1, name:1, q:'' }; }
  else if(h.indexOf('2/n/') === 0){
    var m = parseInt(h.slice(4), 10);
    state = { view:'name', book:2, sec:1, name:(m>=1 && m<=NAMES.length)?m:1, q:'' };
  }
  else if(h === '2/method'){ state = { view:'method', book:2, sec:1, name:1, q:'' }; }
  else if(h === '2/benefits'){ state = { view:'benefits', book:2, sec:1, name:1, q:'' }; }
  else if(h === '2/closing'){ state = { view:'closing', book:2, sec:1, name:1, q:'' }; }
  else if(h === 'favs'){ state = { view:'favs', book:0, sec:1, name:1, q:'' }; }
  else if(h.indexOf('search/') === 0){
    var q = decodeURIComponent(h.slice(7));
    state = { view:'search', book:0, sec:1, name:1, q:q };
    qInput.value = q;
  }
  if(state.view !== 'search'){ qInput.value = state.q || ''; }
  render();
  window.scrollTo(0,0);
}
function copyPayload(item){
  if(item.kind === 'name'){
    return item.name + (item.qualifier ? ' ' + item.qualifier : '')
      + '\nالمعنى: ' + item.meaning
      + '\nالدعاء المخصوص:\n' + item.duas.map(function(d){ return '• ' + d; }).join('\n')
      + '\nالفائدة: ' + item.benefit;
  }
  return item.text;
}
function copyText(t, btn){
  function done(){
    var old = btn.innerHTML;
    btn.innerHTML = ICON.check; btn.classList.add('done');
    toast('تم النسخ');
    setTimeout(function(){ btn.innerHTML = old; btn.classList.remove('done'); }, 1400);
  }
  function fallback(){
    var ta = document.createElement('textarea');
    ta.value = t; ta.setAttribute('readonly','');
    ta.style.position = 'fixed'; ta.style.top = '-1000px'; ta.style.opacity = '0';
    document.body.appendChild(ta); ta.select();
    var ok = false;
    try { ok = document.execCommand('copy'); } catch(e){ ok = false; }
    document.body.removeChild(ta);
    if(ok) done(); else toast('تعذّر النسخ تلقائيًا');
  }
  if(navigator.clipboard && navigator.clipboard.writeText){
    navigator.clipboard.writeText(t).then(done, fallback);
  } else { fallback(); }
}
app.addEventListener('click', function(e){
  var b = e.target.closest('[data-act]');
  if(!b) return;
  var id = b.getAttribute('data-id');
  var item = itemById(id);
  if(!item) return;
  e.preventDefault(); e.stopPropagation();
  if(b.getAttribute('data-act') === 'fav') toggleFav(id);
  else copyText(copyPayload(item), b);
});
qInput.addEventListener('input', function(){
  var v = qInput.value;
  qClear.hidden = !v;
  if(v.trim()){
    state = { view:'search', book:0, sec:1, name:1, q:v };
    history.replaceState(null, '', '#/search/' + encodeURIComponent(v));
  } else {
    state = { view:'home1', book:1, sec:1, name:1, q:'' };
    history.replaceState(null, '', '#/1');
  }
  render();
});
qClear.addEventListener('click', function(){
  qInput.value = ''; qInput.focus();
  state = { view:'home1', book:1, sec:1, name:1, q:'' };
  history.replaceState(null, '', '#/1');
  render();
});
document.getElementById('fsplus').addEventListener('click', function(){
  if(fsIdx < FS.length-1){ fsIdx++; LS.set('duas.fs', fsIdx); applyFs(); }
});
document.getElementById('fsminus').addEventListener('click', function(){
  if(fsIdx > 0){ fsIdx--; LS.set('duas.fs', fsIdx); applyFs(); }
});
document.getElementById('themebtn').addEventListener('click', function(){
  theme = (currentTheme() === 'dark') ? 'light' : 'dark';
  LS.set('duas.theme', theme); applyTheme();
});
window.addEventListener('hashchange', parseHash);

applyTheme(); applyFs(); parseHash();
})();
</script>
</body>
</html>
'''

out = (HTML.replace('__FONT_REG__', font_reg)
           .replace('__FONT_BOLD__', font_bold)
           .replace('__BOOK1__', b1j)
           .replace('__BOOK2__', b2j))
path = os.path.join(ROOT, 'duas-app.html')
open(path, 'w', encoding='utf-8').write(out)
print('wrote', path, os.path.getsize(path), 'bytes')
print('book1 duas', len(B1['duas']), 'sections', len(B1['sections']), 'appendix', len(B1['appendix']['items']))
print('book2 names', len(B2['names']), 'duas', sum(len(n['duas']) for n in B2['names']))
