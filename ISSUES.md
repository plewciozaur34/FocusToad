# Issues

Bugs, problems and open questions. Planned features live in the [roadmap](docs/roadmap.md).

## How to use this file

- Add a new issue under **Open** with the next number.
- Type is `bug`, `task` or `question`.
- When it is fixed, move it to **Done** and add the date and what fixed it.
- Mention the number in the commit message, for example `Fix #2: blocked screen flickers`.

Template:

```
### #N: Short title
- **Type:** bug
- **Found:** YYYY-MM-DD
- **Details:** What happens, and what should happen instead.
```

## Open

### #2: Revisit the theme colors
- **Type:** task
- **Found:** 2026-12-10
- **Details:** The app uses the "Wizard toad" colors, taken from the app icon, for now. They are not final and should be looked at again. The colors are in `ui/theme/Color.kt`.
- **Tried so far:** Three themes, each with day and night colors, switchable on the theme preview screen, then the colors of the icon. The values below are the day colors; only the theme in use is in the code.

| Theme | Main | Second | Highlight | Background | Feel | Status |
|---|---|---|---|---|---|---|
| Moss | leaf green `#3F6B2A` | brown `#7A5535` | purple `#7B3FA0` | cream `#F6F3E4` | earthy, warm | removed |
| Lily pond | teal `#006A60` | fresh green `#4C662B` | pink `#9A3D84` | pale mint `#EFF8F5` | cool, fresh | removed |
| Swamp witch | purple `#6B3E8E` | olive `#5E6300` | orange-brown `#8B5000` | pale lilac `#F8F2F7` | bold, magical | removed |
| Wizard toad | hat purple `#6B3E75` | toad olive `#676633` | brown `#4C3E24`, with gold `#FBB954` | pale sage `#F3F4E9` | matches the icon | in use |

Night colors of the removed themes (main, second, highlight, background):
- Moss: `#A7D28D`, `#EDBD96`, `#E0B6FF`, `#14160F`
- Lily pond: `#82D5C8`, `#B1D18A`, `#FFACE3`, `#0C1716`
- Swamp witch: `#DCB8FF`, `#C7CE61`, `#FFB870`, `#16111A`

Mixing themes is also an option, for example Moss with the pink highlight from Lily pond.

### #4: Revisit the blocked screen messages
- **Type:** task
- **Found:** 2026-12-11
- **Details:** The day and night messages on the blocked screen are placeholders. Look at both lists again and add your own. They are the two `blocked_messages_day` and `blocked_messages_night` lists in `strings.xml`.

### #5: The result of registering a tag can be lost
- **Type:** bug
- **Found:** 2026-12-11
- **Details:** If the app is rotated or leaves the screen while a tag is being written, the tag may still be written and saved, but the "Tag registered." or error message is never shown. The NFC tab does show that a tag is registered. A small ViewModel would fix it.

### #6: Registering the same tag again can break it
- **Type:** bug
- **Found:** 2026-12-11
- **Details:** If writing fails halfway while registering the tag that is already registered, the tag can be left blank or half-written, and the saved code no longer matches. Fix: when it happens, tell the user to register the tag again. Only possible while NFC blocking is off.

### #7: The tag's serial number may not stay the same
- **Type:** question
- **Found:** 2026-12-11
- **Details:** Registering saves the tag's serial number, and tapping must match it. Some tags and phone modes report a random number on each tap, and those would never match. NTAG215 is fine. Test the tap-to-toggle step with any other tag you want to use.

### #9: A light flash when opening FocusToad at night
- **Type:** bug
- **Found:** 2026-12-13
- **Details:** Android draws a light start screen before FocusToad knows whether it is night, so at night the app and possibly the blocked screen may flash light for a moment. They should stay dark. Not yet seen on the phone.

### #10: The wrong app may be blocked when a break ends
- **Type:** question
- **Found:** 2026-12-13
- **Details:** When a break runs out or a schedule period starts, FocusToad blocks the app it last saw opening. If the phone does not report going home by gesture, or switching apps from recents, the blocked screen could appear over the home screen, or an open blocked app could stay uncovered. Test both on the phone. If either fails, confirm the current app with usage access at that moment.

### #13: An app can be counted too long after the phone dies
- **Type:** bug
- **Found:** 2026-12-15
- **Details:** Time used today counts an app from when it opens until it closes or the screen goes off. If the phone switches off without telling Android (for example an empty battery) while an app is open, the app may keep counting until the next screen-off, so a limit could run out early. Not seen on the phone. Fix if it happens: stop counting every app at a boot event.

### #14: The look before the pixel style
- **Type:** task
- **Found:** 2026-12-16
- **Details:** Kept so the earlier, rounded Material look can be brought back. The whole code of that look is in commit `bdadf5e`: the files in `ui/theme/` and `ui/components/`, and `ui/components/ToadScaffold.kt` for the background pictures. The colors in `ui/theme/Color.kt` were not changed by the pixel style; only new ones were added.
- **Shapes** (`Shape.kt`): soft round corners. Small `8.dp`, medium `14.dp` (buttons, chips, text fields), large `20.dp` (cards, dialogs).
- **Text** (`Type.kt`): the phone's default font. Material's standard sizes, with only `bodyLarge` set: 16 sp, line height 24 sp, letter spacing 0.5 sp.
- **Buttons:** Material `Button` for main actions (`primary` purple), `FilledTonalButton` for others (`secondaryContainer`), with medium corners. Icon buttons were plain Material `IconButton`s with no box.
- **Cards:** Material `Card`, large corners, default color `surfaceContainerHighest`, 16 dp padding.
- **Tabs:** Material `NavigationBar`. The selected tab had a gold (`tertiaryContainer`) pill behind its icon, with `onTertiaryContainer` icon color.
- **Switches:** Material `Switch`.
- **Screen background:** the pictures `background_day.png` and `background_night.png` from `res/drawable-nodpi`, filling the screen behind a see-through `Scaffold`. Both files are still in `res/drawable-nodpi`, unused, so they can be put back.
- **Schedule and limits:** "Blocking now" was plain text, and the time used today was text only, with no bar.

### #15: An open app is not covered when its limit runs out, after the screen was off
- **Type:** bug
- **Found:** 2026-12-16
- **Details:** Discord was left open with a 5-minute limit. The screen went off for a moment and back on, and Discord stayed uncovered past its limit. It was only blocked once it was left and opened again, by then at 9 of 5 minutes. Without the screen going off, an app open when its limit runs out is covered as it should be.
- **Tried so far:** The limit check follows the app the accessibility service last noticed, which may be out of date after the screen was off. A fix that took the open apps from the usage events, and checked again when the screen came on or the phone was unlocked, still failed with the screen going off. It was undone, and the cause is still unknown. Next step: log what the phone reports (usage events, noticed apps, screen-on and unlock signals) during a failing test, and read it in Logcat.

## Done

### #1: Decide which `.idea` files belong in git
- **Type:** task
- **Found:** 2026-12-10
- **Details:** Android Studio changed `.idea/gradle.xml` and `.idea/misc.xml` and created new files in `.idea/` that git does not track. Each should be committed or added to `.gitignore`.
- **Fixed:** 2026-12-10. Shared project settings are committed; `deploymentTargetSelector.xml` is ignored.

### #3: Ask for notification permission
- **Type:** task
- **Found:** 2026-12-11
- **Details:** `POST_NOTIFICATIONS` is declared in `AndroidManifest.xml`, but the app never asks for it at run time, so Android keeps notifications off. It must be requested before the 5-minute warnings (milestones 5 and 6) can show.
- **Fixed:** 2026-12-13. The permission walkthrough asks for it, and the NFC tab shows a card while notifications are off.

### #8: What if night starts and ends at the same time?
- **Type:** question
- **Found:** 2026-12-13
- **Details:** The settings screen allows the same start and end time. Decide what it means (no night, or always night) when building the day/night switching.
- **Fixed:** 2026-12-13. It is always day.

### #11: A hand-set date may skip the lost-tag wait while offline
- **Type:** question
- **Found:** 2026-12-13
- **Details:** Request a reset, then in airplane mode set the date a day ahead, turn automatic date and time back on and restart. With no network, the phone may keep the hand-set date, and FocusToad would trust it and turn blocking off. Not tried on the phone. Closing it would need the time from a network source.
- **Closed:** 2026-12-13. Won't fix: changing the clock to get out of a block is not a concern.

### #12: Daily limits are not locked by the store yet
- **Type:** task
- **Found:** 2026-12-15
- **Details:** `LimitStore` is created in `MainActivity` without a `locked` check, so it never refuses a looser edit, and `MainScreen` gets no `lockedLimitIds`. Nothing can run out until usage is counted. When "Block when the limit runs out" is built, pass both, so a limit that has run out can only be made stricter, also when it runs out while its edit screen is open.
- **Fixed:** 2026-12-15. The store reads the used time before each change and only allows stricter edits to a run-out limit; the app screens work out which limits have run out from the used time.
