# Changelog

What changed in each DateCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/DateCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.14.6 (2027-01-01)

Checked before this release was published, with builds shrunk like the released one, without internet, and without a crash. **On a Samsung Galaxy S9:** updated from 0.14.5 with the app lock on, where a wrong PIN was refused and the right one opened the app; a new PIN, with Back tapped twice while it was being saved; the lock off and on again, with restarts; an event that repeats three times with a reminder of three days, saved, shown, opened after a restart and deleted; a repeat of 1.5 times and reminders of 1.5 and 999999, which were refused in words; 60 events added one after another; eight settings changed, which were kept after a restart; and a panel that fills the screen on its side, the choice of a reminder, in six text sizes on its side and in three upright: opened, an entry tapped, scrolled to its last line and closed with Back. That a calendar which can't be read looked empty was found by reading the code; no release was seen doing it. The repair was tried with a test build in which reading fails on purpose: the agenda, the month, the week, the day, the calendars, an event and a search said so and came back by themselves; a new event wasn't saved twice; a reminder and a snoozed one were still shown; and an export left no empty file. **Not tried:** a calendar that can't be read for another reason than in that test build, calendars of an account, and a real fingerprint.

### Fixed
- **When Android's calendar can't be read, DateCtrl says so.** Before, the agenda, the month, a search and the list of calendars then looked empty, as if there were no events. DateCtrl now tries again by itself, and what was already shown stays.
- **A reminder isn't lost when the calendar can't be read at that moment.** It is tried again a little later, a snoozed one too.
- Saving a new event, or adding a file, can no longer make a second calendar or add events twice because the calendar couldn't be read.
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. DateCtrl has the same kind of panel; a narrow strip above it stays free now.
- **Numbers in a repeat or a reminder of your own stay as you type them.** The point or comma was left out before, so that 1.5 became 15. Only whole numbers can be used: with another number, "OK" can't be pressed.

## v0.14.5 (2026-12-31)

Checked before this release was published, with builds shrunk like the released one that had no network permission, and without a crash. **On a Samsung Galaxy S9:** updated from 0.14.4 with the app lock on, where a wrong PIN was refused, the right one opened the app and the settings were kept; "Forgot PIN?" read to its end in German with the largest text, upright and on its side, and left with "Cancel"; and the app lock turned off and on again, with a restart after each. **On an Android emulator:** "Forgot PIN?" in German, English, Dutch and French with the largest text, upright and on its side, to its last word; a question with a field and the keyboard open: the typed text stayed in sight with normal and with the largest text, upright and on its side, also when the phone was turned, and "Save" saved it; the search under "Agenda" typed with the phone on its side, in English and in German with the largest text; an event added quickly in words, and a repeat of one's own typed, both in their panels on their side and to the last button; the description of an event typed with the keyboard open, upright and on its side; the last days of a month in sight in the calendar for picking a day, on its side; new events made with a place, a description, another time zone, a repeat of one's own and three reminders, read in Android's calendar, and one of them changed to a whole day after a new start; a calendar saved as an .ics file, its event deleted, and the file imported again; all settings changed and still there after a new start; and the settings file saved and read into a new installation. **Not tried:** a calendar account on a server.

### Fixed
- **With large text or the phone on its side, a question uses more of the screen and scrolls as a whole,** so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.
- **With the phone on its side, what you type in the search field under "Agenda" stays in sight.** It stood behind the keyboard. The title makes room for it while the keyboard is open.
- **With the phone on its side, the panel for adding an event quickly and the one for repeating it your own way scroll to their last button.**
- With the phone on its side, a time is typed instead of set on a clock, which didn't fit the screen.
- With the phone on its side, a date in the last weeks of a month can be picked: the calendar scrolls. Those weeks lay under the buttons.
- With large text, the date and the time of an event stand under their name instead of squeezing it.
- The question about settings that can't be read looks like the other questions.
- With large text, titles get more lines instead of ending in dots.
- **While you type in a question, the field stays in sight and the buttons come right after it.** Before, they were behind the keyboard, with large text and with the phone on its side.
- While a list is open at the bottom of the screen, the letters of the status bar follow a change between light and dark.
- **While you type on a page, the field stays above the keyboard.** Before, a field low on the page of an event was behind it, so you typed without seeing it. The panel for a repeat of your own opens to its full height at once, so that its fields stay in sight too.

## v0.14.4 (2026-12-27)

Checked before this release was published, on a Samsung Galaxy S9, with a test copy shrunk like the released one, a made-up calendar, and without a crash of DateCtrl: updating from 0.14.3 with a PIN, with the events still there. The second of two calendars, whole and only a date range: written whole, and the same when Android ended DateCtrl behind its file page and the PIN was asked in between; an event outside the range wasn't in it. A range without events says so. When a made-up storage app refused to be written, DateCtrl said so and left no file behind, and an older calendar or settings file picked there stayed as it was. **Not tried:** a file that breaks off halfway, repeating events, a real fingerprint, and a phone that is really full.

### Fixed
- **A calendar you export is saved also when Android ends DateCtrl behind its file page**, which it does when memory is short. That left an empty file and no message. The calendar you chose stays chosen too.
- An export or settings file that breaks off halfway no longer leaves half a file behind.

## v0.14.3 (2026-12-26)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up calendar, without a crash of DateCtrl. **With a test copy shrunk like the released one:** updating from 0.14.2 with a PIN, with the events still there; a new event, also after a restart; a wrong PIN and then the right one; the PIN page on its side in English, German and Dutch, also with larger text and with the phone turned while typing; "Cancel" and Back while the lock is being turned off and on; and Settings, light and dark, with normal and larger text. **With a test build:** a setting while DateCtrl's folder can't be written, which says so and works again afterwards; and turning on fingerprint unlock with a stand-in for the finger: it stayed off after a wrong PIN, went on after the right PIN and the finger, and opened DateCtrl at the next start. **Not tried:** a real fingerprint, a phone that is really full, and reminders in this version.

### Fixed
- **Turning on fingerprint unlock asks for your app PIN first.** Before, somebody who got hold of the unlocked phone and could add a fingerprint to it could keep a way into DateCtrl.
- A setting that can't be saved, for example on a full phone, says so. The switch only jumped back.
- The PIN page keeps its place when a long message under the dots goes away. While a PIN is being saved the page says so, and Cancel and Back wait for it.

## v0.14.2 (2026-12-26)

Checked before this release was published, on a Samsung Galaxy S9, with a test copy shrunk like the released one and a made-up calendar. By tapping: typing the PIN after updating from 0.14.1, turning the app lock off and on again, "Try again" and "Start over" when the settings can't be read, and "Forgot PIN?" to the end, after which the events were still there and the lock was off. An event being written stayed as it was while another event, a day, another event's form and a calendar file opened over it. Those were opened with test commands, and so were the damaged files. Not seen on a phone: a lock that can't be saved because the phone is full, a lock with both copies damaged, a reminder arriving while the settings can't be read, and restoring a settings file. Those parts were only read or tested automatically.

### Fixed
- **An event you are writing is no longer lost when something else opens.** A reminder, a calendar file or a tap in another app opened its page in place of the form, and what you had typed was gone. Now the form stays under it: close the other page and it's there as you left it. Locking or closing DateCtrl still forgets it.
- **A damaged file can no longer turn the app lock off.** Android reads such a file as empty, and DateCtrl then took it for "no PIN was ever set". The lock now has a second copy. If neither can be read, DateCtrl stays locked and offers the reset with the phone's own screen lock.
- **Turning the app lock off only counts once that's saved.** If it can't be saved, for example on a full phone, the lock stays on with the same PIN and says so. Before, its keys could be gone while the lock was still there, and no PIN would have opened it.
- **Settings that can't be read are no longer taken for the standard ones.** DateCtrl says so, keeps the file, and lets you try again or start over. Until then "Hide in screenshots" and "Hide in recent apps" count as on, and event reminders keep coming.
- When a settings file can't be restored, DateCtrl says so. It said "restored" either way.

## v0.14.1 (2026-12-24)

Checked before this release was published, with test builds on a Samsung Galaxy S9: updating from 0.14.0 with the app lock on, a wrong and the right PIN and a second start, in builds shrunk like the released ones. In a debug build: the page for a lost key, that trying the PIN there doesn't count as a wrong try, and the digits with the phone on its side. The way back in with a fingerprint or by resetting the lock is the same code as in the other apps of the series; it was not tried in this app itself.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. DateCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again; everything in DateCtrl stays. Without a fingerprint, the phone's screen lock lets you reset the lock and keep everything. If the secure storage only didn't answer, it says that instead, and it doesn't count as a wrong try.
- With the phone on its side, the PIN digits are next to the dots instead of below the edge of the screen.

### Security
- New keys are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself at the next unlock with the PIN. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v0.14.0 (2026-12-23)

Checked on a test phone (Galaxy S9, Android 16) with made-up events: the update from 0.13.4, week and day view in dark and light, with large text, in four languages and turned on its side, tapping an hour to open the form for a new event (saving one from there was not tried), and the view being remembered after closing the app. No crash.

### Added
- **Week and Day view.** Switch between Month, Week and Day at the top of the Month tab; DateCtrl remembers your choice. Events that overlap stand side by side, all-day events are on top, and a line marks the current time. Tap an event to open it, or an empty spot to add one at that hour.

### Changed
- **The blur behind the tab bar** is the app's own code now, drawn only when what's behind it changes, instead of a library's. It looks the same.
- Rows with a switch show their icon in the same tile as the other rows.

## v0.13.4 (2026-12-22)

Checked on a spare test phone with made-up events before this release was published.

### Fixed
- **Month:** the previous-day and next-day buttons now end at the same right edge as the cards and the buttons at the top; they used to stick out past it.
- **Turning the phone keeps the page you were on** on wide screens.

### Changed
- **Tapping the tab you are already on goes back to the top** of Month, Agenda and Calendars.
- **The keyboard is asked not to learn** what you type in the app.

### Security
- Releases are now signed with APK Signature Scheme v3 as well as v2, with the same key, so they install over earlier versions as before. Every build also checks the app's permissions against a fixed list, checks its libraries for known vulnerabilities and checks that the app writes nothing to the system log.

## v0.13.3 (2026-12-16)

Checked on a spare test phone with a debug build and a made-up calendar before this release was published: the month view, the agenda, calendars, Back, the app being closed by Android in the background, large text and display size, landscape, light theme and every language.

### Fixed
- **Back tapped twice quickly** (for example on Settings or the profile page) no longer closes the main screen too: it used to leave an empty screen with only the tab bar until you switched tabs.
- **Switch explanations in Settings are never cut short.** With larger text or a longer translation they ended in "…" after three lines; they now show in full.

### Changed
- **Large text and display size:** every tab in the tab bar keeps its full size, and the selected tab shows its name only when it fits whole (otherwise just its icon). Empty and error messages keep clear of the tab bar and scroll when they don't fit.
- **Landscape:** screens keep clear of side navigation buttons and the camera cutout on phones that have them at the side.

## v0.13.2 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.13.1 (2026-12-13)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security
- **Another app can no longer cancel a snoozed reminder.** Opening a reminder notification cancels the snooze waiting for it (so it doesn't pop up again). Until now DateCtrl recognised "opened from a reminder" by a simple on/off flag, and because the calendar screen can be opened by other apps (to show an event), another app that knew an event's id and exact start time could set that flag and quietly cancel your snooze, so the reminder never came back. Now each reminder notification carries a random secret made once on your phone (kept in DateCtrl's private files, never backed up), and a snooze is only cancelled when that secret matches. You won't notice anything: tapping a reminder still cancels its snooze. One exception for the update moment only: a reminder notification that was already showing before you updated still opens the event, but doesn't cancel its snooze, so that snooze still shows once more.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.

## v0.13.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Days with an event whose title says birthday (or verjaardag, jarig, anniversaire, Geburtstag) get a 🎂 in the month view.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.12.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v0.11.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn calendar page on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own indigo, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v0.10.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v0.10.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.10.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** The agenda opens with today inside a glowing ring that fills as the day goes by, with today's number of events under it.
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.9.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "DateCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v0.8.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in DateCtrl's own colour.

## v0.8.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets DateCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "DateCtrl" small and grey instead of the capitalised wordmark.
- **Main buttons are white pills** (black in light mode), like in the other Ctrl apps.

## v0.7.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** DateCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** DateCtrl's accent is now indigo instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint indigo glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.6.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **A snoozed reminder now comes back exactly 10 minutes later.** Before, Android could show it up to about 10 minutes late, because DateCtrl could only set an inexact alarm. DateCtrl now uses an exact alarm for each snooze, which also goes off while the phone is idle. If Android ever refuses exact alarms for DateCtrl, it falls back to the old, inexact timing.
- **A snoozed reminder now survives a phone restart.** 0.6.1 said a snooze kept in the phone's calendar storage would come back after a restart, but the calendar storage actually removes waiting (not yet shown) reminders, snoozes included, every time the phone starts, and only recreates the reminders that belong to events. DateCtrl now keeps its own short list of waiting snoozes (only the event number and times, never the title, place or notes) and, when the phone has started, sets their alarms again and writes them back into the calendar storage. A snooze that came due while the phone was off is shown straight away (unless the event ended more than an hour ago). The same happens when DateCtrl is updated, when it starts, and whenever a calendar reminder comes in, so snoozes also come back after DateCtrl was force-stopped.
- **A snooze is cancelled when it's no longer needed.** Dismissing or swiping away a reminder, opening it, or deleting the event (or that one occurrence) in DateCtrl now also cancels a snooze still waiting for it, so it doesn't pop up later. A snooze for an event deleted in another app isn't shown either. Snoozing the same reminder again replaces the earlier snooze. A snooze is never shown twice, even when the calendar storage's own reminder and DateCtrl's alarm both go off.

### Security

- **Two new permissions, both granted at install without a prompt.** "Exact alarms" (`USE_EXACT_ALARM`), which Android allows calendar and alarm apps to have, so snoozes are on time; and "Run at startup" (`RECEIVE_BOOT_COMPLETED`), so DateCtrl can set snooze alarms again after a restart. At startup DateCtrl only reads its list of waiting snoozes (usually empty) and stops. DateCtrl still has no internet permission.

### Project

- **Tests** for the snooze decisions: exact or inexact alarm, the saved snooze list (format, broken entries, at most 50), what to do after a restart (set again, write back, show now, forget) and when a due snooze is shown (`SnoozePlanTest`, 12 tests, run on a computer with the Kotlin compiler: all pass).

## v0.6.1 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Built and checked by CI only: nothing here has been run on a phone yet.

### Fixed

- **A snoozed reminder is no longer lost when DateCtrl is closed or the phone restarts.** Snooze used to live only in an alarm inside DateCtrl, which Android forgets on a restart. Like the phone's standard calendar app, DateCtrl now writes a snooze into the phone's calendar storage as a new reminder for that event, 10 minutes later (the one you snoozed is marked done). If the phone was off or restarting when the snooze was due, the calendar storage sends it again when it starts, and any other reminder that comes in also brings along a snooze that is due. While DateCtrl can run, its own alarm still shows it. Without permission to change calendars, snooze works as before.
- **Snooze timing is unchanged:** DateCtrl has no permission for exact alarms, so Android may still show a snoozed reminder up to about 10 minutes later than the 10 minutes you asked for. Making it exact would need the "Alarms & reminders" permission, which DateCtrl doesn't ask for.

### Changed

- **Quick add does less work per key press.** The text you type in Quick add is now read with patterns prepared once, instead of building some of them again on every key press. It understands the same things as before.

### Security

- **A shared event doesn't stay in DateCtrl's cache.** Sharing an event writes it as a temporary .ics file (title, place and notes in plain text) that was only removed the next time you shared something, so it could stay for weeks. Left-over shared files are now also removed when DateCtrl starts and when the app lock locks, once they are an hour old or from an earlier run.

## v0.6.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Quick add understands French and German.** Besides English and Dutch, Quick add now reads French and German sentences, for example "dentiste vendredi à 14h30", "réunion lundi de 14h à 16h", "anniversaire le 3 décembre", "marché samedi prochain", "Zahnarzt Freitag um 14 Uhr", "Besprechung Montag von 14 bis 16 Uhr", "Geburtstag 3. März" or "Kino heute Abend". It knows the weekday and month names (full weekday names only, so words like "mar" or "so" aren't mistaken for days), aujourd'hui/heute, ce soir/heute Abend, demain/morgen, après-demain/übermorgen, "dans 3 jours"/"in 3 Tagen", "semaine prochaine"/"nächste Woche", "1er mars", times like 14h, 14h30, 14:30, 14 Uhr and 14:30 Uhr, and ranges with "à" or "bis". As before, everything is read on the phone and you check the result in the editor before saving.
- **Tests** for the French and German quick-add sentences, and a check that English and Dutch read as before (`QuickAddTest`, run on a computer with the Kotlin compiler: all 12 tests pass).

### Changed

- **Quick add help and example in all four languages.** The help text now says Quick add understands English, Dutch, French and German, with examples in your language, and the example in the text field is French or German on a French or German phone (it was English there, because Quick add didn't read those languages yet).

## v0.5.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **DateCtrl in French and German, following the phone's language.** Every screen, message and setting now also comes in French (polite "vous" form) and German (informal "du"), next to English and Dutch. Android's per-app language setting (Settings > Apps > DateCtrl > Language) now offers all four. Translated by Claude and checked by script for missing strings and placeholders; not yet read through by a native speaker or run on a phone. Quick add still understands English and Dutch only: in French and German its help text says so, and its example stays in English so it can be typed as shown.

## v0.4.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Richer repeats.** In the editor, **Repeat → Custom…** builds a repeat of every 1 to 99 days, weeks, months or years, ending never, on a date (the last day it may happen) or after 1 to 999 times. Weekly repeats fall on the weekday the event starts on, monthly ones on its day of the month. Events with such a repeat (also from other apps) now show it in full, like "Every 2 weeks, until 5 Jan 2027", and open in the custom sheet; repeats DateCtrl can't show (several weekdays, "second Tuesday" …) are still kept exactly as they are. An end date is written the way the calendar standard asks: as a date for all-day events, and as the last second of that day in the event's time zone, in UTC, for timed events.
- **More reminder options.** The reminder list now also has 20 and 45 minutes, 1½ and 3 hours, 3 days and 2 weeks before, and **Custom reminder…** sets any number of minutes, hours, days or weeks before, up to 4 weeks. An event still has at most five reminders, as many calendar accounts allow no more.
- **Quick add.** The new lightning button on the Month and Agenda tabs opens **Quick add**: type an event the way you'd say it, in English or Dutch ("dentist friday 14:00", "lunch with Anna tomorrow 12:30-13:30", "tandarts vrijdag om 14u", "verjaardag 3 dec", "review in 3 days", "vergadering maandag van 14u tot 16u"). It shows what it understood as you type; **Continue** opens the editor filled in, so nothing is saved until you check it and tap save. A sentence without a time becomes an all-day event; one without a day goes on today (tomorrow for a time already past), or on the day picked in the month view. Dates are read day first (3/12 is 3 December). The sentence is read on the phone only; DateCtrl still has no internet permission.
- **Search across all time.** Searching in Agenda now looks through every event in your visible calendars, past and future, by title, place or description, instead of only the months shown. Results are grouped as Coming up (soonest first), Repeating events and Past (newest first); tap one to open it.
- **Time zone picker.** A timed event now has a **Time zone** row: pick any time zone by city or region. The start and end times are shown and picked in the event's own time zone, and when that differs from the phone's, the row shows the same times on this phone. Changing the time zone keeps the times on the clock (14:00 stays 14:00, now in the other zone). Events from other apps in another time zone are now shown in the editor in their own zone too.
- **Overlap warning.** While you edit a timed event, a warning lists the other events at the same time (up to three, with their times). All-day events, events you declined and the event itself don't count. It's only a warning: you can still save.

- **Settings export and import.** **Settings → Export and import** saves the first day of the week, week numbers, the default length and reminder for new events, reminder notifications and Hide in screenshots / Hide in recent apps as a JSON file in a place you pick, and reads such a file back after saying what it replaces. It never holds events (those go in .ics files), the default calendar (calendar ids only mean something on one phone), the app lock, its PIN or **Lock again**; importing can only turn the two Hide switches on, and values out of range are skipped.

- **DateCtrl in Dutch.** When your phone is set to Dutch, DateCtrl shows everything in Dutch (informal "je"), including reminder notifications and their channel; in any other language it stays English. There is no language setting in the app: it follows the phone. Day and month names already followed the phone's language and still do.

### Project

- **Tests** for the quick-add reader (English and Dutch days, dates, times and ranges) and for reading and writing custom repeats (`QuickAddTest`, `RepeatRuleTest`) and for applying a settings file (`SettingsBackupTest`), run on a computer with the Kotlin compiler.

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 378 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.
## v0.3.2 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Changed

- **Newer build tools and libraries; nothing changes in how DateCtrl looks or works.** DateCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: AndroidX Activity 1.10.1 → 1.13.0, Core 1.16.0 → 1.18.0, Lifecycle 2.9.1 → 2.10.0, Navigation 2.9.1 → 2.9.8, DataStore 1.1.7 → 1.3.0, kotlinx.serialization 1.9.0 → 1.13.0 and kotlinx.coroutines 1.10.2 → 1.11.0. No library was added, and the app is still Google-free and offline (CI checks both).
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions DateCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. DateCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

## v0.3.1 (2026-11-20)

A maintenance release: **the app itself is unchanged** from 0.3.0. Nothing looks or works differently, and you don't need to do anything.

### Security

- **First release made by the new build-and-sign pipeline.** DateCtrl's releases are now built by a job that has no access to the signing key, and signed afterwards by a separate job that runs none of the build's code and checks the result against the published certificate fingerprint (see "Project updates" below and SECURITY.md). This release exists to prove that pipeline end to end: it is signed with the same key as every earlier release, so it installs as a normal update over 0.3.0.

## Project updates (2026-11-20)

Nothing in the app changed.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause, reproduced here with a temporary diagnostic workflow (added and removed again the same day): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven, which a full build with the portal blocked confirmed. Dependency verification itself is unchanged and as strict as before.

## v0.3.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The Agenda home-screen widget is gone.** The Ctrl apps no longer have home-screen widgets. After the update an Agenda widget on your home screen stops working and can be removed from the home screen; your events are not touched. Everything that only existed for the widget went with it: its background refresh job on the calendar storage, the refresh after midnight and on a change of clock or time zone, and the widget refresh every time DateCtrl came to the front.

### Fixed

- **"Today" no longer goes stale after midnight.** If DateCtrl stayed open past midnight, the Agenda kept starting at yesterday and the month view kept marking yesterday as today until the screen was rebuilt. Both now follow the date: they move on just after midnight, when you come back to the app, and after a change of clock or time zone.

### Changed

- **Opens with your settings already in place.** DateCtrl now waits a few milliseconds (half a second at most) for your saved settings before it draws its first screen, so the month view no longer shows for a moment with the default first day of the week or without week numbers and then changes.

### Privacy

- **"Hide in screenshots" is on from the very first frame.** The app's window now starts hidden from screenshots and screen recordings, and that is lifted only once your saved settings say the switch is off. Before, the protection was switched on a few frames after the app opened.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v0.2.0 (2026-11-13)

Import and export .ics calendar files, and an agenda widget for your home screen.

### New

- **Import .ics files.** Calendars > Import events picks an .ics file, and other apps can open or share .ics files with DateCtrl (for example an invitation from your mail app or a file in your file manager). DateCtrl first shows what's in the file: how many events, their titles and times, and which ones are already in your calendar. Pick the calendar they go into, then tap Import. Times keep their own time zone (also in files from Outlook and other apps that name zones their own way), all-day events stay all-day, repeating events keep their repeat and skipped dates, changed occurrences of a repeating event are kept, and the file's display and sound alarms become reminders.
- **No duplicates.** An event that's already in the calendar you import into (the same event, starting at the same time) is skipped, so importing the same file twice adds nothing. Importing only adds events: nothing in your calendars is changed or deleted.
- **Safe with any file.** Files up to 8 MB and 5,000 events are read; anything bigger is refused or cut off with a note, and nothing in a file is ever fetched from the internet (DateCtrl still has no internet permission). Links from other apps are only opened when that app could read the file itself.
- **Export .ics files.** Calendars > Export events saves a whole calendar, or only the events in a date range, as an .ics file wherever you choose. Repeating events, skipped dates, changed occurrences, reminders and time zones go into the file, in the standard format other calendar apps (and DateCtrl) import.
- **Share an event.** The new share button on an event sends it as an .ics file to the app you pick, for example to mail it to someone. The file is only readable by that app, only for that share.
- **Agenda widget.** A resizable home-screen widget with today's and the next six days' events from the calendars you show, in the Ctrl look (dark and light). Tap an event to open it in DateCtrl, the date to open today, or + to add an event. It updates by itself when your events change (also after a sync) and just after midnight. With the app lock on, it only shows "Locked".

## v0.1.6 (2026-11-12)

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters DateCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.

## v0.1.5 (2026-11-05)

DateCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so DateCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v0.1.4 (2026-11-05)

Confirmations are readable by accessibility apps again.

### Fixed

- "Can't be undone" confirmations (such as deleting an event or a calendar) can be read again by apps that use accessibility, such as automation apps. 0.1.3 hid them from those apps; now only the lock screen, the PIN screens and "Forgot PIN?" are hidden from them. Other apps' floating windows are still kept off these confirmations, and screen readers such as TalkBack keep working everywhere.

## v0.1.3 (2026-11-05)

A security update for the app lock and for requests from other apps. Nothing changes in how you use DateCtrl.

### Security

- **No floating windows over the app lock.** While the lock screen, a PIN screen (turning the lock on or off, changing the PIN), "Forgot PIN?" or a delete or reset confirmation is showing, other apps' floating windows (chat heads, bubbles, overlays) are hidden on top of DateCtrl (Android 12 and newer), so no app can draw over the PIN pad or trick you into tapping a button. They come back as soon as that screen closes, and everywhere else in the app they keep working. This uses a new permission, "Hide other apps' floating windows", which Android grants at install without asking.
- **Lock and PIN screens are hidden from apps that misuse accessibility.** On Android 14 and newer, the same screens are marked sensitive, so only real accessibility tools such as screen readers (TalkBack) can read them, not other apps that use the accessibility API to watch the screen.
- **Stricter requests from other apps.** On Android 16 and newer, other apps can only open DateCtrl in the ways it offers (the launcher, opening an event or a day, "Add to calendar" and "Edit event"). A request aimed directly at a part of DateCtrl that doesn't accept it is now refused by Android.

### Project

- **Check a download:** the release notes now list the APK's SHA-256 checksum, and the APK has a signed build provenance attestation: `gh attestation verify DateCtrl-v0.1.3.apk -R VoidedKN0X/DateCtrl` proves it was built by this repo's build workflow from the tagged commit. The signing certificate fingerprint in the README still applies.
- **Checked dependencies:** the build now checks every library and Gradle plugin it downloads against the SHA-256 checksums in `gradle/verification-metadata.xml`, and stops if one doesn't match.
- README: the new permission is in the permissions table, with a "Check a download" note and how dependency verification works.

## Project updates (2026-11-05)

### Project

- **Release checks:** from the next release, the release notes list the APK's SHA-256 checksum, and every release APK gets a signed build provenance attestation, so anyone can check with `gh attestation verify` that it was built by this repo's workflow from the tagged commit.
- **Workflow security:** a new zizmor check scans the GitHub Actions workflows on every change to them, and every workflow now starts with no permissions, giving each job only what it needs.
- **Code scanning:** CodeQL scans the code every week and on every app change; results go to the repo's Security tab.
- **Dependency checksums:** a new manual workflow writes the SHA-256 checksums of every library and Gradle plugin the build downloads, ready for the build to check them in the next release.

## v0.1.2 (2026-11-05)

A small security update for the app lock. Events, calendars and settings are unchanged.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on the lock screen and turn DateCtrl's app lock off without knowing the PIN. Now the reset first asks for your phone's own PIN, pattern, password or fingerprint. If you cancel or it fails, nothing is reset. If your phone has no screen lock at all, the reset works as before.

## v0.1.1 (2026-11-05)

A small security update. Events, calendars, settings and the app lock are unchanged.

### Security

- **Reminders can't be set off early by another app.** Android's "a reminder is due" message can be sent by any app, and DateCtrl trusted the time in it. Another app could have used a time far in the future to make DateCtrl show every upcoming reminder at once and mark them as shown, so they wouldn't have come at the right time. DateCtrl now only looks for reminders that are due now (or within the next minute), whatever time the message names.

### Privacy

- **No debug logging in release builds.** Debug, verbose and info messages from the libraries DateCtrl uses are now stripped from the app, so nothing can end up in the phone's system log. DateCtrl's own code already logged nothing.

### Project

- The build now also checks that the Gradle wrapper is an official Gradle release before building.
- `.gitignore` also covers `google-services.json`, so it can't be committed by accident.
- README: every permission in the app is listed with its Android name and what it's for, including the "dynamic receiver" permission AndroidX adds, and the Ctrl series list now has all 28 apps.

## v0.1.0 (2026-11-05)

The first release of DateCtrl: a private, offline calendar app in the Ctrl series, made to replace your phone's calendar app on any Android 13+ phone.

### New

- **Month view** with a coloured dot per event under each day, swipe between months, a Today button, and the chosen day's events below with previous and next day buttons.
- **Agenda** with every upcoming event day by day, search by title or place, three months ahead and 12 more months at a tap.
- **Add and edit events:** title, all day or start and end time, repeat every day, week, month or year (other repeats made in other apps are kept), calendar, place, description and up to five reminders. Leaving with unsaved changes asks first.
- **Repeating events:** change or delete only one occurrence or the whole series.
- **Event details** with time, calendar, repeat, place (opens in your maps app), description, reminders and guests with their replies; events in calendars you can't change are shown read-only.
- **Reminders** as notifications with Snooze (10 minutes) and Dismiss, private on the lock screen. They can be turned off in Settings if another calendar app shows them.
- **Calendars tab:** show or hide each calendar, grouped by account; add calendars on this phone and rename, recolour or delete them. Saving an event when there is no calendar yet makes one on this phone.
- **Works with other apps:** "Add to calendar" (with title, time, place and repeat filled in) returns to the app that asked; event links and "open this day" open DateCtrl.
- **Settings:** first day of the week, week numbers, the calendar, length and reminder for new events, and reminders on or off.
- **App lock** with its own PIN (at least 6 digits) and optional fingerprint unlock, **Hide in screenshots** and **Hide in recent apps**, both off by default.
- **Ctrl / Signal look** in dark and light, following your phone's theme, with layouts for phones, tablets and foldables.
