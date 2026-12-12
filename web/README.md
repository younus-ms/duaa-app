# الأدعية — two-book dua app (source)

Single self-contained offline HTML app: «١٠٠ دعاء» (100 duas, 11 sections + appendix) and
«الأسماء الحسنى» (45 names, 134 dua bullets), Arabic RTL, night mode, font size, cross-book
search and favourites. No network calls.

## Files
- `build2.py` — the whole build: embeds the two JSON data files and the two font subsets as
  base64 and writes `duas-app.html`. Python 3 standard library only.
- `data/duas-100.json` — book 1 extraction (100 numbered duas, sections, appendix notes).
- `data/asmaa-allah.json` — book 2 extraction (45 names with المعنى / الدعاء المخصوص / الفائدة).
- `fonts/naskh-reg.woff`, `fonts/naskh-bold.woff` — Noto Naskh Arabic subsets covering every
  character in both books (no ASCII brackets or asterisk; those fall back to the system font).
- `duas-app.html` — the built output (179,809 bytes).
- `verify/checks3.mjs`, `verify/q.mjs`, `verify/shoot4.mjs` — Node harnesses driving headless
  Chrome over the DevTools protocol: DOM assertions, search checks, and the phone/desktop
  screenshots.

## Rebuild
Paths are absolute, so either keep the layout under `/downloads` and `/tmp` as the script
expects, or edit the four path constants at the top of `build2.py`:

    python3 build2.py     # reads /downloads/duas-100.json, /downloads/asmaa-allah.json,
                          # /tmp/naskh-reg.woff, /tmp/naskh-bold.woff
                          # writes /downloads/duas-app.html

The JSON files are the stable contract for the Android build; the app is generated from them.
