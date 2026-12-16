# Changelog

Notable changes to Purrsi. Versions follow `vX.Y.Z` tags on `main`; the numeric
suffix in the project's internal notes (v13.x, v14.x) maps to these releases.

## 3.0.1 (`versionCode 57`)

- Fixed Dynamic Island layout customization: adjust safe horizontal position, top offset, width and height independently; changes apply live, persist across restarts, and can be reset. Existing island themes remain available in the theme picker.
- Improved island placement stability by keeping side activity bubbles within the screen and applying vertical placement through the overlay window layout.
- Clarified Accessibility disclosure for Focus mode and documented the phone permissions used by optional features.

## 2.7.0 (`versionCode 56`)

- Bundled offline conversions for metric/imperial length, area, speed, time, mass, volume, and temperature, including hectares, weeks, pints, spoken Persian/English numbers, and cross-dimension rejection.
- Added offline, read-only status checks for screen brightness/auto-brightness, auto-rotate, Do Not Disturb, and ringer mode. These queries require no new permission; existing explicit settings changes remain permission-gated.
- Hardened timer adjustments: safely clamp added/removed time to the supported 24-hour limit and prevent overflow or invalid persisted timer state.
- Offline translation now handles long passages in sentence/word-boundary chunks without silently truncating the tail, preserves Unicode and spacing, and reports when input exceeds its safe limit.
- Learned phone routines and per-app interaction memory are now encrypted at rest with the Android Keystore; existing plaintext records migrate on first read and fail closed if the key is unavailable.
- Clipboard history now skips Android-marked sensitive clips, credential/verification strings, one-time numeric codes, and valid payment-card numbers; each item is removed from session memory 15 minutes after capture.
- Voice-note transcripts and summaries now use Android Keystore encryption in app storage; legacy plaintext indexes migrate when opened, and clear-all removes the stored index directly.

## 2.6.1 (`versionCode 55`)

- Includes offline unit conversions from 2.6.0; corrected the spoken-number regression case to verify conversion from kilograms to grams.

## 2.6.0 (`versionCode 54`)

- Added on-device, offline conversions for common length, mass, volume, and temperature units. Supports Persian/Arabic digits and Persian unit names as well as English, and rejects unknown units or cross-dimension conversions.

## 2.5.3 (`versionCode 53`)

- Fixed command precedence so spoken screen-timeout changes are not mistaken for screen-usage questions. Includes the offline timeout query and calculator from 2.5.2.

## 2.5.2 (`versionCode 52`)

- Expanded offline phone-setting help: ask for the current screen timeout, or set it in natural Persian/English even when duration words appear between the screen and timeout phrase. The read-only query needs no special permission; changes still use the existing system-settings consent.
- Includes the deterministic offline calculator for arithmetic and percentage questions in Persian and English, with parentheses, common spoken operator words, and Persian/Arabic numerals. Ambiguous text and division by zero fall back safely.

## 2.5.1 (`versionCode 51`)

- Added a deterministic offline calculator for arithmetic and percentage questions in Persian and English. Supports parentheses, the four basic operations, common spoken operator words, and Persian/Arabic numerals; ambiguous text and division by zero fall back safely.

## 2.5.0 (`versionCode 50`)

- Added a Persian/English natural-language screen timeout control in Phone Access (e.g. "keep the screen on for 10 minutes"). Requests are bounded, require the existing Modify System Settings permission, and report Android's effective timeout; "keep it on" uses a disclosed 30-minute limit rather than pretending to detect gaze.

## 2.4.9 (`versionCode 49`)

- Replaced the 5 s live-activity loop with event-driven app-visibility callbacks for foreground-only clipboard reads and deadline-based call expiry. No clipboard polling was added; stale calls now expire at their actual deadline.

## 2.4.8 (`versionCode 48`)

- The pose watchdog now polls every 6 s while the pet is idle and retains its 1.5 s cadence during motion/transient poses or scale recovery, reducing idle wakeups without weakening active-pose recovery.

## 2.4.7 (`versionCode 47`)

- The live-media pill now follows MediaSession playback-state and active-session callbacks. Only an actual `PLAYING` session is shown; paused, buffering, stopped, empty and stale sessions clear the cached track.

## 2.4.6 (`versionCode 46`)

- On cutout-free Android 9+ devices, compact island capsules now fit within the status-bar center lane instead of covering app toolbars such as Chrome's address bar. Oversized call/event/game/expanded cards retain their full layout.

## 2.4.5 (`versionCode 45`)

- The island's clock visuals now share one lifecycle-aware ticker instead of running separate 250 ms, 500 ms and 1 s coroutines. The ticker stops when the clock is not visible; countdowns update once per second and a running stopwatch at 4 Hz.

## 2.4.4 (`versionCode 44`)

- Avoid polling active media sessions for ordinary notifications; playback is refreshed only on listener connection and media-session notification updates/removals.
- Reuse a single media-notification classifier and add regression coverage.

## 2.4.3 (`versionCode 43`)

- Reduced notification-listener hot-path PackageManager work by lazily resolving each app label once per notification instead of repeating the lookup across consumers.

## 2.4.2 (`versionCode 42`)

- Charging time-to-full now uses Android's battery-history estimate instead of extrapolating from coarse percentage changes, which could produce unstable or misleading ETAs. If the system has no estimate, Purrsi no longer invents one.

## 2.4.1 (`versionCode 41`)

- Clock activity visuals now distinguish paused from running states, and compact timer bubbles expose a clearer screen-reader description for remaining versus elapsed time.
- All 13 themes remain unchanged; the update only clarifies the clock indicator state.

## 2.4.0 (`versionCode 40`)

- The Dynamic Island can now mirror a running timer or stopwatch from a source app's notification (including generic countdown text/chronometer notifications), alongside Purrsi's own timer.
- Tap/long-press reuse the source notification's pause/resume/stop actions when present; otherwise they open the source app. No new permission is requested.
- Clock notifications are excluded from the generic download-progress lane to prevent timer cards being mislabeled as downloads.
- OTP digits are masked on the lock screen; tapping Copy remains explicit, and the copied code is marked sensitive in the system clipboard.

## 2.3.1 (`versionCode 39`)

Source audit found and fixed several interaction bugs:

- A MediaStyle notification repost on pause/buffer no longer forces the island into a false playing state; MediaSession playback state is authoritative.
- OTP and clipboard cards now expire at their intended 45/30-second limits; stale expiry jobs cannot clear a newer alert.
- Dismissing an OTP or battery alert no longer lets routine notification/percentage updates immediately resurrect the same alert. A new source notification or a new low-battery/charging cycle can alert again.
- A caller label containing “from” is no longer misclassified as a missed call.
- Charging ETA input rejects NaN and infinite rates instead of emitting invalid output.

## 2.3.0 (`versionCode 38`)

- Incoming-call cards now transition to an active-call card when the same call notification exposes a hang-up action (or an explicit in-call state).
- The elapsed timer is preserved across the ringing-to-active transition; an End call action appears only when the dialer's own notification supplies its PendingIntent. No phone/call-log permission was added.

## 2.2.2 (`versionCode 37`)

Clipboard privacy/reliability pass.

- Removed background clipboard polling. Android 10+ limits reads to the app with input focus or the default IME; Purrsi now checks once when it returns to the foreground, never repeatedly while another app is active.
- Skip clipboard items that explicitly carry Android's sensitive-content marker (API 33+), and mark OTPs copied from Purrsi as sensitive so Android can hide their preview.

## 2.2.1 (`versionCode 36`)

Bug-fix release after a source and integration review of 2.2.0.

- Fixed low-battery alerts: the battery observer previously cleared state before the unplugged low-battery rule could run, and the island filtered that alert out while unplugged. Low battery now appears only at 15% or below and remains dismissible.
- Localized step counts with Persian digits and decimal separators when Persian is selected.

## 2.2.0 (`versionCode 35`)

The "the island answers the phone" pass — new live activities for the Dynamic Island, and a UI/UX polish sweep.

### Incoming call card
A ringing call turns the island into a wide 330×44 card: the caller's name (Persian or English), the app that owns
the ring, a running elapsed timer, and **Answer / Decline** buttons. The call is recognised from the notification's
answer/decline actions, never from a hard-coded package list, so any dialer works. A "call ended" or a swipe-away
clears the card; a ring that has gone stale for three minutes expires by itself. Robolectric builds a real
`Notification` to check it.

### One-time codes, one tap
Any notification that reads like a verification code (six or so digits near "code", "OTP", «کد», «رمز») becomes an
**OTP** pill: the code in monospace, tap to copy. The matcher folds Persian digits, so a code written «۵۵۱۲۰۴» is
found and copied as digits.

### Clipboard with manners
Copying a link surfaces a **CLIP** bubble showing the host (`example.com`) — tap to copy again/open, and it stays
quiet for repeated copies of the same text. Nothing is shown for a plain word or a number.

### Charging, honestly
Plugging in shows a **CHARGING** pill with the current percentage and, once there is enough slope to trust it, the
estimated minutes to full, computed from an EMA of the battery readings rather than from a fixed guess. "Full" is
said when it is full.

### Priority ladder
Only one thing can occupy the pill. The island decides per frame, most urgent first: game > call > expanded >
event > voice > thinking > OTP > recording > tasbih > nav > captions > clock > focus > next prayer > download >
charging > media > status > clipboard > cat > idle. Anything that loses still sits in the side bubble when it is
compact-friendly (OTP, clipboard, charging).

### No new permissions
Call state, OTPs and the clipboard are all derived from access the app already holds (notification listener,
clipboard listener). Nothing is requested in the manifest for this release.

### Everything else
* Version `2.2.0` / `versionCode 35`; OTA notes and the CI version assertion follow.
* CI stages and audits the permanent-key APKs only when a real signing key is present; a dev push with no key
  now uploads a `dev-debugsigned` APK instead of failing the audit.
* New unit tests: `IslandSmartAlertsTest` (pure alert rules) and `V220IslandLiveTest` (call detection, expiry,
  priority ladder).

## 2.1.4 (`versionCode 34`)

The "fill the phone" pass.

### The home stage fills the screen
The home screen of every theme was laid out as a block that sat in the middle of the display with a large empty
band above or below it. The band was not a spacing bug: three themes simply had fewer blocks than the others.
Stretching the existing blocks and growing the sprites were both measured and both made the number worse, so
the only honest fix was more content, in the themes' own visual language:

* **SAKURA** — «هفتهٔ باغ»: seven petals, Monday to Sunday, lit for the days with ticks. One call to
  `DexPetDay.week()`, which walks the same tick log `today()` uses; no invented history.
* **MATRIX** — a console panel with two extra real lines (`mem/live`, `pets/streak`) and a `> _` cursor.
* **SYNTHWAVE** — «مسیر هفته»: an outrun horizon week track with the sun on today.

### Shrink, never clip
`DexFitBox` now scales down to **0.80** (was 0.86) when a theme's blocks do not fit, because the SAKURA block was
being cut off under the dock. Clipping is unacceptable; shrinking is not.

Measured worst empty band on a 20:9 phone: **15.6 % → 9.2 %** (MATRIX 15.6 → 3.6, SYNTHWAVE 7.9, SAKURA 9.2,
EMBER 5.7, GOLD 4.7, NOIR 4.2, and eight themes under 2 %).

### Evidence goes to the chat
`tools/telegram_report.py` can send pictures (`--photo`, repeatable) as a real Telegram album via
`sendMediaGroup`, and the CI job attaches the screenshots and the cat's frame strip to every build report — a
document that renders as a file card is not a screenshot anyone can judge.

## 2.1.3 (`versionCode 33`)

The "delete the duplicates, standardise the scale, add motion" pass.

### CLASSIC is retired, NOIR takes the slot
CLASSIC was the app's original violet HUD and, thirteen themes later, the only one that was never *designed* —
it was the default everything else was measured against. Its slot is now **NOIR**: near-black paper, warm gold
hairlines, serif-weight numerals, an editorial masthead, no neon. It is deliberately the quiet theme of the set.
Existing installs that stored `"classic"` are migrated to OCEAN (`DexSkin.fromId` has a `RETIRED` map) instead
of silently landing on whatever happens to be first; a unit test asserts that mapping. `DexSkin.DEFAULT`
(CYBER) is now explicit rather than "index 0".

### One card set, no duplicates
Every theme's four tiles repeated something the dock already does: `VOICE` *is* the dock microphone, `ISLAND`
*is* the dock's «نمایش روی صفحه», and GLASS paired `SEE` with a `CLIPBOARD` tile that opens the same screen.
The set is one list for all thirteen themes now — **Command · Focus · See · Clipboard** — and the rule is
written down where the list is: a tile must be an action the dock does not have.

### One scale, checked in
The remaining literals went onto `DexMetrics`: `Tile.stacked` (72dp), `Tile.dock` (84dp), `Space.s` (8dp between
tiles), `Type.label` (11sp). The tile geometry had been 8dp apart on twelve themes and 12dp on BRUTAL, and the
label was 11.5sp in one file and 10sp in four others.

### Motion
New tokens in `DexMotion`: `STAGGER_STEP_MS`, `BLOCK_RISE_DP`, `HERO_ENTER_MS`, `PULSE_MS`, `DOCK_TRAVEL_MS`,
`PRESS_SCALE` and a four-curve `Ease` set, so a screen cannot invent its own timing. The home column uses them:
each block rises and fades in reading order (`rememberStagger`, which already honours reduce-motion and the
effects switch). GLASS's hero got a slow ring + halo; the media card breathes while it plays.

### The cat, frame by frame
`V213SpriteFrameTest` walks every frame of every clip used on the home screens and fails on an empty frame, a
frame identical to its predecessor (a stalled animation) or a bounding box that jumps more than a quarter of the
canvas between frames (the cat twitching inside its own box). It also writes every frame plus one contact sheet
per clip to `app/build/sprite-frames/`, uploaded as the `sprite-frames` CI artifact — so the frames can be
looked at, not just asserted.

## 2.1.2 (`versionCode 32`)

The three things the phone screenshots caught on top of 2.1.1.

### The clock that was not there
NOTHING's hero is a dot-matrix clock, and the clock was invisible on a Persian device. `clockNow()` built its
string with `"%02d:%02d".format(...)`, which uses the *default* locale — on an fa-IR phone that is `۱۰:۲۴` in
Persian-Indic digits. `DotFont` only holds ASCII glyphs, so every character fell through to the blank 3×7
fallback and the hero drew a grid of unlit dots. Formatted in `Locale.US` now (the clock is drawn as dots, not
typeset as text); the same trap in the level digits (`%02d`) and the NOTHING date line went with it.

### HOLO said D·E·X·T·E·R
The header printed `D·E·X·T·E·R`, the name of a product that does not exist. Every other theme prints the app's
own name there, so HOLO prints `PURRSI` with the same Orbitron face, spacing and glow.

### The empty plate and the bottom gap
GLASS's hero was a fixed 256dp plate holding ~170dp of content, with a 124dp sprite rattling around inside it.
It is `heightIn(min = 168dp)` now — sized by its content — with a 150dp sprite in the space that was wasted.
And the leftover space of a theme column is no longer pinned to the top: `Arrangement.spacedBy(12.dp,
Alignment.CenterVertically)` (SpaceBetween) spreads it *between* the blocks. Every theme has a different block
count, so a per-theme fix only moved the gap around; distributing it is the one rule that holds for all thirteen,
and on a full screen nothing changes (12dp stays 12dp).

## 2.1.1 (`versionCode 31`)

The "same block, same band" pass. 2.1.0 fixed the clipping and the centre axis; what was still unequal was
the *rhythm*: each theme sized its own hero, its own control block and its own dock, so the same phone drew
a different screen depending on which of the thirteen was selected.

### One hero band
`heroHeightFor` kept three families (238 / 256 / 272dp). Three steps is still three screens: measured against
the block below it, the tall family drew the same information in 34dp more room, so the blocks never lined up
theme to theme. Every theme now draws its hero in one band (256dp). The function stays, so call sites still
ask the scale instead of writing a literal.

### One control block
`DexSkinTile` gave each theme its own tile height (52 / 58 / 64 / 72 / 74 / 80dp) and one of two shapes — a
stacked icon-over-label column on five themes, a one-line row on the other eight — on the theory that "a pixel
theme gets a short hard box". Switching theme changed the height of the control block by up to 28dp and turned
a row into a box. The tile is now one shape (icon above label, which also survives the 1.3× and 1.8× text
scales) and one height (`DexMetrics.Tile.stacked`, 72dp) on all thirteen; the theme's shape language stays where
it belongs, in `skinSurface` and the tint. ARCADE's 2×2 of 48dp buttons (104dp), BRUTAL's two 68dp rows (150dp),
GOLD's 2×2 plate (104dp), SAKURA's 72dp chips, OCEAN's 84dp cells and SYNTHWAVE's console all use that block now.

The *choice* of block is no longer made by the theme either: it used to be
`themeSpecFor(skin).paintsItsOwnSurfaces && fontScale < 1.3 && skin !in {ARCADE, BRUTAL, HOLO}`, i.e. GLASS drew
three small chips beside one tall «صدا» card while CLASSIC drew four equal tiles on the very same phone. The
block is chosen by Android's size class from `LocalDexWindow` — COMPACT (< 600dp) gets the single row, MEDIUM and
EXPANDED and the large-text scale get two columns.

### Bento cells fill the hero
On the bento themes the three small cells stacked at their natural height and left a dead strip under the last
one — 156px in the GLASS shot. They carry `weight(1f)` now, so the block's bottom edge meets the hero's.

### One dock band
The dock is the last block of the screen, so its height decides where the home content ends: 54dp on the default
row, 104dp for HOLO's ring, 84dp for ARCADE's pad. HOLO's two side pills were sized by their own text and floated
at two different heights. Every theme's dock is now an 84dp band, and HOLO's ring and pills are drawn to fill it.

### No empty plates
GOLD's ledger pushed its numbers to the row's trailing edge — the *left* edge in this RTL app — with the label in
the middle, so the hero read back and forth; the figure now sits on the leading edge with its label beside it.
OCEAN's 256dp hero plate held ~150dp of content; the text column spreads with `SpaceEvenly` and the sprite sits in
a disc that fills the plate. Its weekly tide card drew seven 4dp stubs when usage access was off, which read as an
empty card; it draws a calm swell now and says why there is no data instead of pretending.

## 2.1.0 (`versionCode 30`)

The "same size, same centre" release. All thirteen themes were measured against each other rather than
looked at one by one, and the differences the screenshots exposed were treated as bugs.

### One size, one axis
Every theme's home column is laid out the same way: `DexSkinPetCard` first, then the theme's blocks, in a
single centred `Column`. Two things still broke the promise. The column was top-aligned, so a theme that
came out ~40dp short of the screen pooled all of that space at the bottom and read as "the layout sits
too high" — `DexFitBox` gained `centerVertically` and now splits the leftover space above and below. And
`DexFitBox` measured its content **once**, on the frame where `DexSkinPetCard`'s `produceState` still
held `null`; the scale it picked was computed from a screen missing a whole card, and the bottom block
was clipped by exactly that much (EMBER's heat log was cut in half above the dock). The card now reads
its three `SharedPreferences` values synchronously for the first frame, so the measured height is the
real height. The fit floor also moved from `0.86` to `0.92`: a theme that needed to shrink past 8% was
carrying a duplicate block, not earning a smaller scale.

### The panels that were empty
EMBER, OCEAN and GOLD used the 272dp hero and filled it with a percentage and a ladder. The sprite, the
spoken line, the level and the meters now live inside the hero, and the duplicate sprite row (and
EMBER's duplicate heat log) is gone. EMBER drops to the 256dp band, which is what its content needs.

### ARCADE's three bars
HP / JOY / XP were drawn with a 44dp `Text` whose size changed per row (`9.sp` for "XP", `12.sp`
otherwise), so the three bars began at three different x. The label is one 46dp column at `11.sp` and
`maxLines = 1`. JOY and XP also stopped being `40 + bond % 60` and `bond * 7 % 100` — plausible-looking
numbers invented from the bond count — and are derived from the same state the rest of the header uses.

## 2.0.0 (`versionCode 29`)

The UI release. Nothing new to configure — every screen was opened, measured and rebuilt.

### One sheet shell instead of five
The settings sheet, studio, pet, see-&-ask, theme picker and clipboard panel each had their own
`AnimatedVisibility`, their own scrim alpha (0.62 / 0.72 / 0.76), their own corner radius (24 / 26dp)
and their own enter offset (`it / 3`). Not one could be thrown away with a drag. `DexSheet` now owns the
shared shell — scrim that closes on tap, spring slide, grabber, drag-down-to-dismiss (96dp, the panel
follows the finger), one radius, one padding, and a **close button pinned to the header** so it can
never scroll away. Sheets keep their own surface colour: the theme picker still paints the theme it is
previewing.

The clipboard panel used to float 80dp above the bottom edge inside a second card — it is a sheet now,
and sits where the thumb already is.

### Press feedback on every control
`Modifier.dexPress` replaces bare `clickable` on tiles, tab buttons, the dock, the studio D-pad and
sheet actions: scale to 0.94 on **press-down** (not on release), a haptic tick, an accent glow while
held. The system ripple was nearly invisible on the dark themes, so a tap looked like nothing happened
until the next screen appeared.

### Motion that means something
- `rememberStagger(index)` — list cards rise 10dp and fade in, 40 ms apart, capped at six. Applied to
  the pet shop.
- `rememberPulse(ticket)` — a value that just changed gives one small pulse.
- `rememberBreath()` — a slow 1.5 % breath for hero areas.
- Studio tabs cross-fade with a 6dp rise (220/160 ms) instead of a jump-cut.
- Home tabs cross-fade with a 6dp rise instead of an instant swap.

All of the above is zeroed by **Reduce Motion**; haptics follow the in-app switch and the phone's
setting. Reduced motion removes the movement, never the information.

### Delivery
The build report was arriving as text only: the APK was concatenated into one `bytes` object before
upload, so a 45 MB upload blew the 120 s timeout and the pipeline quietly fell back to a message. The
upload streams the file now and retries a reset connection; unit tests cover the multipart body, the
declared `Content-Length` and the retry. The APK reaches Telegram again.

### Tidying
One spacing/type/icon/touch scale (`DexMetrics`) at the new call sites, `UI-AUDIT.md` records the
surface-by-surface audit that drove the release. `dexPress` no longer installs a ripple *and* a scale —
one indication only.

## 1.9.2 (`versionCode 28`)

A full debug pass: every tab, every sheet, all thirteen themes, and the paths a user actually walks.

### Dead taps removed (all thirteen themes)
- «ببین» on the themed home opened the **clipboard** panel: the skinned stage received `onOpenSee` and
  never forwarded it into `DexHomeActions`. Wired, and the silent fallback was deleted so it can never
  degrade again.
- The glass dock's mark button was `onClick = {}` — an unlabelled button with no action.
- Island «فرمان» called a window that opens *under* the island, so tapping it looked like nothing
  happened. It enters voice now.
- Island torch tile: the toggle worked, the tile never lit up because its state was hard-coded `false`.
- The remaining `onClick = {}` hits are deliberate: taps inside a sheet that must not fall through to
  the scrim. Each one is commented as such.

### Duplicated navigation and clipped docks
- On the Voice tab the themed screens drew a three-tab switcher **and** a five-button dock plus the
  bottom nav: three navigation surfaces in ~200dp. The tab row is now hidden on Voice and kept on
  Chat/Hub, where it is the only one.
- `DexFitBox` floor raised 0.72 → 0.86 so captions never shrink to ~7sp, and a theme that cannot fit
  even at that floor now falls back to a scroll instead of showing a card cut in half (GLASS and EMBER
  are genuinely taller than a 760dp phone). Verified in the rendered screenshots: all thirteen homes
  end with their own last row, none is clipped.

### Contrast
- The crystal dock group painted white icons on a light chip on light themes (the HOLO mic was
  almost invisible). On light palettes the dock now uses the theme's contrast-checked content colour,
  and every dock button carries a content description.

### Text that was quietly wrong
- `DexSmartRewrite`: the ASCII→Persian comma pass turned `1,000` into `1،000`, and the spacing pass
  could interact with times. Digits are now protected in both directions; regression tests added
  (`rewriteNeverBreaksNumbers`).

### Release channel
- APKs are delivered **only to Telegram** from now on; Google Drive is no longer used for builds and
  every file was removed from it.

## 1.9.1 (`versionCode 27`)

### The empty expanded island (regression from 1.8.2)
- The control row carried `Modifier.weight(1f, fill = false)`. `DexFitBox` measures its content with an
  **unbounded height**, and a weighted child in an unbounded column resolves to zero — so the row was
  measured, laid out and completely invisible. That is the black box with only a header in the report.
  The row wraps its content again; vertical placement is the fit box's job.
- The expanded island no longer reserves an estimated 268/352dp for rows that no longer exist: it is
  measured. Header + moment + controls are counted, media adds 58dp, focus adds 14dp.

### A picture for the state that broke
- `V190ExpandedIslandScreenshotTest` renders the expanded island (idle, timer running, listening) into
  `build/skin-shots/island_expanded.png` on every CI run. State and size unit tests could not have caught
  this: every number was right, the measurement was wrong. Only a picture shows it.

## 1.9.0 (`versionCode 26`)

### The build reports to your phone
- Every signed build now posts itself to Telegram: pass/fail, branch, commit, version, run link, and the
  arm64 APK attached when the Bot API can carry it.
- `tools/telegram_report.py` follows the API's own rules: multipart cap 50 MB (with an explicit message
  instead of an opaque 400 when a file is bigger), 4 096-character text cap, `retry_after` honoured on
  429, and the token never printed or echoed.
- Credentials live in GitHub Secrets (`TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID`), never in the repo.
- The step runs with `always()`, so a failed build is the one that definitely reports.

## 1.8.2 (`versionCode 25`)

### The island stops wasting its own area
- The contextual card is hidden on short screens, but its 6dp spacer was not: the expanded island carried an
  invisible band above the control row and measured taller than it drew. Two visible consequences in one
  report: dead space under the tiles, and a tile row pushed to the very top.
- The control row is centred in the height that is left, and the expanded content is measured and scaled
  with `DexFitBox` (min 0.80) instead of being given an estimated height.

### One design standard
- `DexMetrics`: the only place a size may be written down. A 4dp space grid (2dp hairlines), a 48dp touch
  minimum with a 40dp dense variant for the island only, a 4dp icon ladder, a seven-step type ladder
  (10 → 28sp) with a Persian step (+6 %, because Vazirmatn's x-height is smaller than Latin's), card
  padding/gaps, tile heights, and per-family radii (pixel themes are square, glass is 24dp).
- The pet card, the tab actions and the island fit box all read from it now; the ad-hoc 46/48/74dp and
  9/10/11.5sp values they used before are gone.

## 1.8.1 (`versionCode 24`)

The layout round: the home screen fits, the buttons belong to their theme, and nothing on screen is a
secret or a cut-off line.

### One screen, no scrolling
- `DexFitBox` measures each theme home once and either lays it out naturally or scales the whole block
  down so every row is visible. The shop's last rows (the gift, the coin total) are no longer cut off
  mid-line. Width is capped so a sentence does not run the full width of a panel, and the block is
  centred as in iOS instead of being stretched edge to edge.
- Header and tab rows size themselves from the real width budget: actions shrink 48 → 34 dp before
  anything is pushed off the screen edge, so the settings button is never half outside the phone.

### Buttons follow the theme
- Per-theme tile heights and rhythm (ARCADE 56, BRUTAL 62, MATRIX 46, light themes 56, dark 50; stacked
  tiles 52–80), and per-theme bento card heights. One 74 dp block on all thirteen was why they still
  read as one app with thirteen palettes.

### Text that was wrong, not just tight
- The cyber ticker printed the same sentence twice and both "◢" ends were cut off by a `scaleX = 1.08`
  that pushed the strip past the screen. It is screen-wide, clipped, and shows the speech, or one tagline
  — never a duplicate of the status card below it.
- The pet card's stage/trait chip rendered as floating transparent text («این چیه؟»). It is now a level
  badge (LV.1/2/3) with the stage name under it, and the trait on its own coloured line.
- The free-quota line in Settings broke mid-sentence with the reset clock alone on a line. It is two short
  lines now, with Persian digits on the clock.

### Dead taps and duplicated UI
- The big "Active on screen" status card did nothing. It now grants overlay access when that is the
  missing permission, and otherwise opens Studio.
- The pet sheet's only Close button sat at the bottom of a list taller than the phone. A close control
  stays in the corner regardless of scroll.
- The three stat columns in the pet sheet are equal thirds (a large font pushed the third one off the card).

### Privacy
- The island was reading the *encrypted* notification value and displaying and speaking it
  (`V/J+e+tJj2E6r0qMf+GYjK+…`). All readers now go through a decrypting accessor, and anything that still
  looks like stored ciphertext is dropped before it can be shown (`DexSecretBox.looksLikeSecret`).

### CI
- A `dev` push builds debug-signed again (it never publishes); the release rule that refuses a
  debug-signed official build still holds for `main` and tags.
- The signing step verifies the decoded keystore is a non-empty file instead of trusting an env var.
- The release check compares against `origin/main`, not a local branch.

## 1.8.0 (`versionCode 23`)

The release where the pet becomes a creature, focus becomes real, and the island starts thinking.

### The pet has a life (not just an animation)
- **Stages**: Kitten → Teen → Adult, derived from care points, each stage less needy than the last.
  An adult Purrsi looks after himself, which is exactly the promise the CES-2026 pocket pets made.
- **A trait that came from you**: playful / lazy / gentle / curious, scored from what you actually did
  (petted, played, talked, focused). It changes the lines he says, not just his colours.
- **An economy with no money in it**: petting and focus sessions earn coins; coins buy accessories.
  Three new accessories ship with the shop (star scarf, mint bow, moon collar), drawn from primitives.
- **No punishment for absence.** Coming back after hours earns a small gift and a "I missed you",
  never a penalty. This is the single most successful mechanic in Finch and it is now here.
- **«روزِ پرسی» became a card**: stage, trait, coins, care progress to the next stage, the last seven
  days of real screen time, and one honest sentence. It is the first block on every one of the 13
  themes, and tapping it opens the new pet sheet.

### Focus is real
- Blocking the apps you choose while a 25-minute session runs: the accessibility service sends them
  home and offers a 5-minute break, with a 3-second debounce and hard-coded escape routes (launcher,
  system UI, settings, Purrsi itself are never blocked).
- Weekly screen-time report with an explicit usage-access switch, a block list built from the apps
  that are actually installed, and a screenshot-library retention choice (30/90/365 days).
- A finished focus session pays 4 coins, so the loop closes: focus → coins → the cat.

### See & ask, and a searchable screenshot library
- One tile ("ببین") opens three plain-language questions (what does this say / translate / summarise),
  then shows the answer with a copy action.
- Every looked-at screen is indexed for later search. The search is Persian-aware: Arabic yeh/kaf
  are unified, ZWNJ is treated as a space, and Persian/Arabic digits are folded — so "ميخوام" finds
  "می‌خوام". Nothing is read automatically and nothing leaves the phone.

### Persian that is actually typed correctly
- Instant local rewrite ("tidy"): half-spaces (می‌خوام، کتاب‌ها), Arabic letter forms, `،` and `؟`
  in Persian text only, spacing around Latin punctuation. Idempotent by contract, and it never
  touches digits, because a phone number in a message must survive.

### Feel
- One motion system (`DexMotion`): 110 ms tap, 180 ms flips, 220 ms enter, 160 ms exit, 350 ms commit,
  critically-damped spring by default, and everything collapses to 0 with the system's reduced-motion
  flag while the *state change* stays visible.
- `DexHaptics`: tick / click / confirm / pet / reject / celebrate, built on the platform's
  action-oriented constants with a waveform fallback, and a switch in the pet sheet.

### Island
- A **contextual moment card** in the expanded island, with tested precedence:
  timer > prayer within 15 minutes > low battery > media > charging > focus. It shows the one number
  that matters and, when relevant, a progress bar.

## 1.7.2 (`versionCode 22`)

### Fixed (found by reviewing all 13 rendered themes myself)
- **The day strip sat below the fold in six themes.** It was appended to the end of a scrollable column, so
  Matrix, Sakura, Ember, Ocean, Gold and a few others never showed it. It is now the first block under the
  header in all thirteen.
- **The pet's autonomous behaviour never reached the screen.** The mind picked nap / yawn / hop / groom /
  play / wander, but the atlas only ever received a pose, so the sprite played the same idle loop. The
  engine now takes the act (`specForAct`) and the sprite prefers it whenever Purrsi is otherwise idle.
- Added the five missing idle micro-acts to the atlas (yawn, hop, nap, groom, wander) as windows of
  existing clips, so no new art and no APK growth.

## 1.7.1 (`versionCode 21`)

Reported by the user after 1.7.0: «هیچ تغییری نمی‌بینم». Correct — 1.7.0 shipped three changes that were
real but invisible on the home screen. This release makes them visible, and fixes what hid them:

### Fixed
- **Ambient effects disappeared after 20 s of idle.** `animatedEffects` turns false when the screen is calm,
  and every FX entry point did `if (!enabled) return`, so the whole new graphics layer vanished and the
  themes looked identical to the previous release. They now render a still frame instead of nothing, and
  opening the home screen re-stamps the calm clock (`DexSkinState.keepAwake()`).
- **The FX layer could measure to zero height.** It used `matchParentSize()` on a wrapper that had no
  intrinsic height; the hero box now owns a 262 dp height.
- **The island redesign was not in the app.** `DexIslandActions` existed and was tested but nothing used it;
  the expanded island still drew 17 controls. The bar is now the contextual six-slot row (max three when
  compact).
- **Sakura showed invented history** ("three deep breaths today", "25 min focus yesterday"). It now shows
  today's real numbers and the streak.

### Added (visible)
- `ui/skin/DexSkinDayStrip.kt`: «روزِ پرسی» on every theme's home — a 24-hour sparkline of what actually
  happened today, the streak, and one plain sentence. Focus sessions, voice turns and pets are recorded
  into it.

## 1.7.0 (`versionCode 20`)

### Living companion (research-driven)
- `feature/pet/DexPetMind.kt`: Purrsi now runs a real autonomous state machine (watch, look around, yawn,
  groom, play, nap, wake, wander, hop, perk-up). Idle is where a virtual pet's budget belongs, so this is
  where it went: weighted choices (never the same act twice in a row), night/hunger/charge aware, and it
  is silent while you talk to it. Pure + unit tested (`V170PetMindTest`).
- `ui/skin/DexSkinLife.kt`: a living rig for the sprite — eye contact with the last touch, breathing
  weight, a squash-and-spring on every pet, a contact shadow that tightens when awake and spreads in a
  nap. `graphicsLayer` only: no re-layout, no re-measure.
- A short first-person mumble after a touch, cleared after 2.6 s, so it never fights the transcript.

### Graphics pass
- `ui/skin/DexSkinFx.kt`: a shared Canvas FX kit (dust, aurora, scan line, tick ring, spark burst, sonar,
  VU meter, stars, glow pulse, HUD corners). Pure drawing, zero assets, zero APK growth, off with
  `animatedEffects`.
- EMBER, OCEAN and GOLD stop sharing one glow ring: each now has its own hero art (campfire heat shimmer
  + embers, caustic bands + tide arc + bubbles, engraved plates + guilloche rosette + ledger ticks).

### Dynamic Island
- `ui/DexIslandActions.kt`: the action bar is now contextual — six ordered slots (Mute, Shot, Torch,
  Timer, Music, Reply), at most three while compact, and a slot that cannot do anything is not shown.
  Removed: the layout toggle, the duplicate recorder and the per-preset timer row. Tested in
  `V170IslandActionsTest`.

### New feature
- `feature/pet/DexPetDay.kt`: «روزِ پرسی», a local diary of the day (pets, focus, voice turns, prayer
  reminders) with a streak and one honest sentence summarising it. No upload, no guessing.

## 1.6.1 (`versionCode 19`)

### Fixed
- **Overlay panel toggles were dead.** The floating panel rendered «نشان بده», «حرکت» and «رقص» as
  cards, plus a row of timer slots, but none of them was connected to an action. Each now maps to
  real behaviour, and every default parameter falls back to a control the app already had so a
  future caller cannot ship a dead tap again.
- **One vocabulary for tile labels.** `HomeTile` now owns its Persian and English labels, so the
  overlay and the home cannot drift apart or show different words for the same action.
- Added `tools/check_notification_privacy.py`: fails the build if a secret-shaped value (`apiKey`,
  `token`, `sealed`, a `purrenc1:` string or a long base64 literal) is passed into notification text.
  A notification on the user's phone showed a 32-character base64 blob; this guard stops that class.

## 1.6.0 (`versionCode 18`)

### Changed
- **One skin, one layout.** MATRIX, SYNTHWAVE, SAKURA, EMBER, OCEAN and GOLD all rendered through
  `GenericHome`, so six themes shared a single structure and only changed colour. Each now has its
  own composition in `DexSkinLayouts.kt`: a shell-prompt list, a sun-disc horizon with a console
  strip, a petal ring with round chips, a heat ladder with the cat at the bottom, a tide sheet, and
  an engraved ledger with a 2x2 plate.
- `TileInfo` now carries its own `HomeTile`, so per-tile surfaces can branch without re-deriving it.

## 1.5.1 (`versionCode 17`)

### Added
- **Asymmetric bento home block.** The four equal home tiles became a 1.5x
  hero cell (caption, large value, five progress ticks) plus a column of three
  small cells, drawn through `skinSurface` so each skin keeps its own shape
  language. Skips ARCADE, BRUTAL and HOLO, and falls back to the plain grid
  above fontScale 1.3.
- **Spring entrance on the home spine.** The home column arrives with
  `spring(dampingRatio = 0.75, stiffness = 380)` and is gated on
  `DexSkinState.animatedEffects`, so reduced-motion users get the final state.

### Fixed
- `TileInfo` / `tileInfo` widened to `internal` so the bento block can reuse
  the existing tile labels, icons and actions instead of duplicating them.

## Unreleased

### Fixed
- **CI never built pull requests into `dev`.** `pull_request` matched only
  `main`, and the build job itself was disabled for every `pull_request` event,
  so a PR into `dev` ran only the source guard and could be merged unbuilt.
  PRs are now built and tested (PR builds stay debug-signed and are never
  published).
- **Every push queued two identical 20-minute CI runs.** Added a `concurrency`
  group so a superseded run is cancelled.

### Changed
- `MainActivity.kt` split from 2,955 lines into the activity plus
  `ui/MainToolbar.kt`, `ui/StageHosts.kt`, `ui/VoiceStages.kt` and
  `ui/ChatConsoleStage.kt`. No behaviour change.

## 1.4.1 (`versionCode 16`)

### Added
- Live assistant status is announced accessibly.
- Visible home status and accessible Dynamic Island actions.

### Security
- Stale agent runs can no longer clear newer state.
- Ambiguous legacy routine targets fail closed.
- Confirmation is required before opening phone and SMS links.
- Routine replay requires stable view identity.

## 1.4.0

### Added
- Wave 6: on-device OCR (Tesseract for Persian/Arabic, ML Kit for Latin).
- Wave 7: pet moods and edge-walk routines, each behind its own switch.
- Voice-note timer and "look at my screen" answers on the island.

## 1.3.5 (`versionCode 14`)

See [docs/releases/1.3.5.md](docs/releases/1.3.5.md).

## 1.3.2 (`versionCode 11`)

### Added
- Responsive layout model (`ui/DexResponsive.kt`).
- Three simultaneous live activities on the Dynamic Island.
- Expanded settings: jump chips in a `FlowRow`, sliders, model/voice grid,
  three-column wardrobe.

### Fixed
- Expanded island panel raised from 208dp to 232dp so controls are not clipped.
