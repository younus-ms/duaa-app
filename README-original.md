# دعاء — an offline Android reader for two books of dua

A native Android app (Java, no Gradle, no Kotlin, no network) that reads two Arabic
books from JSON files inside its own APK:

1. **١٠٠ دعاء من الكتاب وصحيح السنة** — محمد صالح المنجد: 100 numbered duas in 11
   chapters, plus 7 supplications in an appendix.
2. **دعاء الأسماء الحسنى لابن القيم الجوزية** — 45 names of Allah, each with its
   meaning, its supplications and its benefit, plus an introduction, a method,
   benefits, etiquette and a closing.

The Arabic is data, not code: the app ships the two JSON files exactly as they
were handed over and never edits a character. A sha256 of the concatenated text
of each book is printed by the desktop test and compared against an independent
Python computation of the same file (see TEST-REPORT.md).

## What it does

- Home lists the books as a switcher, then the chapters of the open book with
  their counts, the appendix, favourites, search, font size and night mode.
- A chapter lists its duas with their numbers; a name lists its supplications.
- An entry shows the full text at the reader's chosen size, with the page, the
  printed footnote when there is one, the benefit when the book prints one, a
  favourite star and a copy button.
- Search runs across both books and ignores tashkeel and the shapes of alef,
  hamza, yaa and taa marbuta.
- Favourites are stored per book and listed together.
- Night mode and font size (85% … 200%) are remembered.
- No ads, no analytics, no tracking, and **no permissions at all** — not even
  INTERNET. The app cannot reach the network because it never asks for it.

## Build

```sh
ANDROID_SDK_ROOT=/path/to/android-sdk JAVA_HOME=/path/to/jdk17 ./build-apk.sh
ANDROID_SDK_ROOT=/path/to/android-sdk ./verify-apk.sh     # static checks on the APK
ANDROID_SDK_ROOT=/path/to/android-sdk ./smoke-device.sh   # install + launch on a device
python3 audit.py                                          # checks over sources and books
```

`build-apk.sh` compiles resources with aapt2, Java with javac, dexes with d8,
packs, aligns and signs with apksigner. The signing key lives outside the tree at
`$DUAS_KEYSTORE` (default `~/.agent-office/duas.keystore`); its password is read
from `KS_PASS` or from the mode-600 file beside it. Nothing secret is in the
project.

## The book files

`app/assets/books/index.json` names the books; adding a book is one entry plus
its JSON file, with no code change:

```json
{ "books": [
  { "id": "duas100", "asset": "books/duas100.json", "short": "١٠٠ دعاء", "noun": "دعاء", "noun_few": "أدعية" },
  { "id": "asmaa",   "asset": "books/asmaa.json",   "short": "أسماء الله", "noun": "اسم", "noun_few": "أسماء" }
] }
```

A book file is read for these keys, all optional except a title and its entries:

| key | meaning |
| --- | --- |
| `book_title` or `title` | the title on the home screen |
| `author`, `subtitle` | shown under the title |
| `method_note` | how the text was extracted (book 1 only) |
| `section_heading` | the heading over a book that has no chapters |
| `sections` / `groups` | chapters: `order`, `title`, `first`, `last`, `count` |
| `duas` / `items` / `entries` / `names` | the entries |
| `appendix` | `{title, note, items[]}`, listed apart and counted apart |
| `intro`, `method`, `benefits`, `etiquette`, `closing` | pages of front and back matter |

An entry may carry `number` (or `n`), `section`, `title` (or `name`), `qualifier`,
`meaning`, `text` or `duas[]`, `benefit`, `notes`, `page`, `page_end`. A page of
matter is read generically: every string becomes a paragraph, a `verse` keeps its
own style, `verse_ref` becomes a small reference line, and every list of objects
becomes items with their headings and example lines. Nothing is reordered.

## The sources, file by file

`app/src/com/duas100/app/`

- **App.java** — the `Application`. Installs the crash handler before any screen
  exists. `onCreate` does only that.
- **MainActivity.java** — the launcher and the home screen. `onCreate` picks the
  palette and the theme, loads the library, and calls `build`. `build` draws the
  switcher, the title block, the search bar, the favourites row, the chapters (or
  the single list for a book without chapters), the appendix, the front and back
  matter rows, the font card, the night card and the version line.
  `onResume` re-reads the favourite count, and rebuilds the screen when the font
  size or the night setting changed elsewhere. `switcher` draws one chip per book,
  `searchBar` opens the search screen, `linkRow` builds a tappable card,
  `fontCard` and `nightCard` are the two settings rows, `openList` and `openExtra`
  start the next screen, and `versionName` reads the real version from the package.
- **SectionActivity.java** — a list of entries: a chapter, the appendix, the whole
  book, or the favourites. `onCreate` reads `mode`/`group`/`title` and calls
  `build`; `build` chooses the entries, writes the count and the appendix note, and
  adds one row per entry; `buildFavourites` walks every book and shows the saved
  entries with their book; `itemRow` is one card with its number badge, its title,
  its two-line preview and its star; `open` starts the entry screen.
- **DuaActivity.java** — one entry. `build` writes the title, the qualifier, the
  meaning, the number and page, one card per supplication, the benefit, the printed
  footnote and the action bar. `actions` builds the favourite, copy and two font
  buttons; `paintFavourite` keeps the star in step with the saved set; `applyFont`
  resizes the reading text without leaving the screen; `copyText` copies the entry
  to the clipboard.
- **SearchActivity.java** — search across every book. `build` draws the field, the
  status line and the results list; `render` runs `Search.findAll` on every
  keystroke and fills the list; `hitRow` is one result with its number, its book
  and a three-line preview. A query handed in through the `q` extra opens with the
  keyboard down so the results are visible.
- **ReadingActivity.java** — a page of front or back matter. `build` walks the
  blocks in printed order: a paragraph, a verse card, a reference line, or an item
  card with its heading, its text and its example lines. `onResume` re-applies the
  font size.
- **CrashActivity.java** — the reason screen. Deliberately bare: no palette, no
  book, no preferences, only text and three buttons, so it opens when something
  else has already failed.
- **Crash.java** — the safety net. `install` sets a handler for whatever escapes a
  tap; `show` records a screen that failed to open and starts the reason screen;
  `describe` keeps the type, the message and four frames; `save` appends to
  `crash.txt`; `last`, `clear` and `path` read, clear and locate that file.
- **Book.java** — the model and the reader. `Section`/`Group` is a chapter,
  `Item` is an entry (`first()` is its first supplication), `Block` is one piece of
  a matter page, `Extra` is a matter page. `parse` walks the top-level keys in the
  order the file prints them, so front matter stays in front; `items`, `appendix`,
  `groups` and `extra` read the nested shapes; `texts` accepts either one `text` or
  a `duas` list; `groupItems`, `groupOf`, `item`, `extra` and `withNouns` are the
  lookups; `summary` builds the count line. It has no Android import.
- **Search.java** — the search key. `normalize` drops diacritics, tatweel and
  punctuation, folds أ إ آ ٱ to ا, ى ئ to ي, ؤ to و and ة to ه, and collapses
  spaces; `terms` splits a query into unique words; `hit` requires every word;
  `key` joins an entry's text, title and meaning into the searchable key; `find`
  searches one book and `findAll` every book; `isDiacritic`, `isZeroWidth` and
  `mapLetter` are the character rules. No Android import.
- **Json.java** — a strict JSON reader: objects (key order kept), arrays, strings
  with `\u` escapes and surrogate pairs, numbers, booleans and null. `parse` is the
  entry point; `object`, `array`, `string`, `number`, `literal` and `skipSpace` do
  the work. Trailing data, an unterminated string or a bad escape is an error, so a
  damaged book fails loudly instead of showing something invented. No Android
  import.
- **Library.java** — the shelf. `load` reads `books/index.json`, parses every book
  it names, applies the short label and the nouns, and remembers a warning for any
  book that failed instead of hiding it; `book` finds one by id; `read` reads an
  asset as UTF-8.
- **Prefs.java** — what the app remembers and nothing else: `fontScale`,
  `stepFont`, `fontPercent`, `night`/`setNight`, `book`/`setBook`, `favourites`,
  `isFav`, `toggleFav`, `favCount`. Favourites are a string set keyed
  `bookId/key`, so the two books never collide. No timestamps, no counters.
- **Palette.java** — the two palettes: warm paper for day, dark warm grey for
  night, with the accent, the soft accent, the border, the chip and the gold.
- **Ui.java** — the view helpers every screen shares: `dp`, `column`, `row`,
  `text`, `bold`, `box`, `pad`, `wide`, `weighted`, `spacer`, `button`, `badge`,
  `window` (status and navigation bar follow the page) and `topBar`. Every root is
  given an explicit RTL layout direction, which is what puts the first child on
  the right.
- **Num.java** — Arabic-Indic digits: `of` converts a number, `digits` converts
  the digits inside a string (the version line), `noun` picks the singular or the
  few form, `pages` writes a page or a page range.

`app/res/`

- `values/strings.xml` (Arabic name), `values-en/strings.xml` (English name),
  `values/colors.xml` and `values-night/colors.xml` (the launch colour only),
  `values/themes.xml` (`AppThemeLight`, `AppThemeDark`, `SplashTheme`),
  `drawable/splash.xml` (a flat colour, never a bitmap — see TEST-REPORT.md),
  `mipmap-anydpi-v26/ic_launcher.xml` (adaptive icon) and five densities of
  `ic_launcher.png` and `ic_foreground.png`.

`test/com/duas100/app/DuaTest.java` — the desktop test over the real asset files;
it runs the same Json, Book and Search classes the phone runs.

## Scripts

- `build-apk.sh` — aapt2 compile and link, javac, d8, zip, zipalign, apksigner.
- `verify-apk.sh` — 63 checks on the built APK: identity, version, SDK levels,
  labels, declared activities, zero permissions, signature, no WebView, no logging,
  no network classes, the assets byte for byte, the flat splash, the icon set.
- `smoke-device.sh` — installs the APK on the attached device, launches it, proves
  the home screen is resumed, looks for a fatal exception, and writes `smoke.txt`
  with the APK's sha256.
- `audit.py` — 149 checks over the books, the sources and the manifest that need no
  SDK and no device.
- `tools_icons.py` — draws the launcher icon at every density.

## Limits

- Tested on an API 25 emulator only (see TEST-REPORT.md); no API 26+ device was
  available here.
- The app has no data to sync, so there is nothing to test about the network.
- Book 2's Arabic is mostly unvocalised in the source; the app prints it as it is
  and does not add tashkeel.
