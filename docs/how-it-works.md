# How FocusToad works

This describes the agreed design. Not all of it is built yet; see the [roadmap](roadmap.md) for progress.

FocusToad is a personal app that blocks chosen apps. It is in English and targets Android 16 or newer.

## Screens

The app has three tabs in a bar at the bottom, plus a settings screen behind a gear icon.

### Tab 1: NFC

- Shows whether NFC blocking is **on** or **off**.
- Shows the apps it blocks.
- **Turn on:** tap the NFC tag, or press the button in the app.
- **Turn off:** tap the NFC tag.
- Tapping works when FocusToad is closed, as long as the phone is unlocked. A short message says whether blocking is now on or off, or that the tag is not yours.
- **Choose apps:** a button that opens the app list.
- **Register tag:** a button that asks you to hold a tag to the back of the phone. FocusToad writes a random secret code onto the tag (replacing whatever it held) and saves the code and the tag's serial number on the phone. Only a tag with both the saved code and the saved serial number counts as your tag, so a copy of the code on another tag does not work.
- **Replacing the tag:** the first tag can be registered at any time. Registering a different tag is only possible while NFC blocking is off, so a block cannot be escaped with another tag.

### App list

A full screen listing every app that has an icon in the phone's app drawer, except FocusToad, sorted by name. Tapping an app ticks or unticks it. The choice is saved straight away.

While NFC blocking is on, you can tick more apps, but the ticked ones cannot be unticked: their checkboxes are greyed out.

### Tab 2: Schedule

- A list of time periods, in the order they were added, with a button to add one.
- Each period has its own weekdays, start time, end time and apps, and a name if you give it one.
- A period can run overnight, for example 23:00–07:00. Its weekdays are the days it starts on.
- It cannot start and end at the same time. It also needs at least one day and one app.
- Each period has an on/off switch. A period that is off blocks nothing.
- A period is added, changed or deleted on its own screen. Changes are kept when you press Save; going back throws them away. Deleting asks first.
- A period blocks from its start time up to its end time. A blocked app that is already open when it starts is covered.
- While a period is blocking, you can only add apps to it. Its name, days and times are locked, and it cannot be switched off or deleted. The list says "Blocking now". This also holds during an emergency break.

Example: "Work", Monday to Friday, 9:00–17:00, blocks Instagram and YouTube.

### Tab 3: Daily limit

- A list of limits, in the order they were added, with a button to add one.
- Each limit covers one app, or a group of apps that share the time.
- Each limit has its own weekdays, time a day and apps, and a name if you give it one. Without a name it is listed by its apps. On other days its apps are not limited.
- The time a day is set in hours and minutes, in 5-minute steps, from 5 minutes up to 12 hours.
- It needs at least one day and one app. All days are chosen for a new limit.
- Each limit has an on/off switch. A limit that is off limits nothing.
- A limit is added, changed or deleted on its own screen. Changes are kept when you press Save; going back throws them away. Deleting asks first.
- Once a limit's time has run out for the day, it can only be made stricter until midnight: you can add apps and days and lower the time, but not change its name, raise the time, remove apps or days, switch it off or delete it.
- Each limit shows the time used today, for example "Used today: 18 min of 30 min". The apps of a group add up. An app counts while it is on screen, and stops when you leave it or the screen goes off. The count is read again each minute while FocusToad is open.
- On a day the limit doesn't apply, it says "Not limited today" instead. A limit that is off shows no time. Without usage access, it says to allow it.
- Used time resets at midnight.
- Once a limit's time has run out, its apps are blocked until midnight. An app that is open when it runs out is covered straight away. With several limits for one app, the first to run out blocks it.
- A limit that has run out counts as an active block: the emergency break can pause it, and the break length cannot be changed.
- Without usage access, time cannot be counted, so limits block nothing.

### Settings

- When night starts and ends. 21:00 and 07:00 until you change them; picked on a clock.
- Length of the emergency break: 5, 10, 15 or 30 minutes, 10 until you change it. It cannot be changed while a block is active.
- Lost-tag reset.

Changes are saved straight away.

### Blocked screen

Opening a blocked app shows a full screen with:

- a full-screen PNG picture built into the app, with a day version and a night version (the same pictures for every type of block), with the text written on top,
- a message picked at random from a short list, with one list for day and one for night, for example "Ribbit. Back to work.",
- why the app is blocked (NFC, schedule or daily limit). If more than one blocks it, it names them all,
- when it unblocks. A daily limit blocks until midnight. Periods and a run-out limit that overlap or follow straight on from each other count as one. If they leave no gap for over a week, it says the app stays blocked,
- a button to go to the home screen.

If the screen is still open when the period ends, or at midnight for a limit, it closes. If something else still blocks the app, it changes to name only that.

### Permission walkthrough

- Opens by itself the first time FocusToad is started, with one full screen for each thing that is not yet allowed or switched on: accessibility service, usage access, notifications and NFC.
- Each step says why it is needed and has a button that asks for it or opens the right settings page. Every step can be skipped.
- If something is skipped or turned off later, a card at the top of the NFC tab lists it, with a button that opens that step again.

## Theme

The theme is a wizard toad, with colors taken from the app icon: the purple of its hat, the olive of its skin, brown and gold, on sage by day and dark plum by night. The colors may still change (issue #2 in [ISSUES.md](../ISSUES.md)).

- **Day** is light and **night** is dark. You set when night starts and ends in settings; the phone's dark mode is ignored. Night may run over midnight. If it starts and ends at the same time, it is always day. An open screen changes within a minute of the set time.
- Each has its own background color behind the app screens: the same plain color as the blocked screen's background (sage by day, dark plum at night). Buttons and other colors change along with it.

### Pictures needed

| Picture | Used for |
|---|---|
| Day blocked screen | Blocked screen during the day |
| Night blocked screen | Blocked screen at night |

Placeholders are used until the real ones are ready.

### Changing the look later

The pixel-game look is built so it can be changed again in one place:

- Colors, fonts and corner shapes are defined only in the theme files (`ui/theme/`). Screens never set their own.
- Buttons, cards and tabs are FocusToad's own components, used by every screen, so restyling one changes it everywhere.
- The blocked-screen pictures are separate files that can be replaced without touching code.
- All text, including the random messages, lives in `strings.xml`.
- Android's automatic wallpaper-based colors (dynamic color) are turned off, so the toad colors always show.

#### The pixel look

- **Pixel unit:** everything is drawn on a grid of about 3 dp, rounded to whole screen pixels so edges stay sharp.
- **Corners:** square steps instead of curves, used for buttons, cards, tabs, dialogs and text fields.
- **Buttons:** a dark outline, a light line along the top and a darker shadow along the bottom. Pressed, a button sinks down and loses its shadow. The main button is purple, the others olive. A greyed-out button is flat, with no highlight or shadow.
- **Tabs:** separate pixel boxes in the bottom bar. The selected tab is gold and sticks up higher than the others.
- **Switches:** a square track with a square knob. A switch that cannot be changed during a block is darker.
- **Text:** a pixel font, bundled with the app, for all text. VT323 is being tried, 1.3 times bigger than Material's standard sizes so it looks as big as the fonts before; Geist Pixel and Pixelify Sans, tried before, are kept in the app to switch back to.
- **"Blocking now":** shown as a small gold badge on a schedule period, instead of plain text.
- **Usage bar:** under "Used today" on a daily limit, a bar of 10 blocks fills up as the time is used.
- **Icons:** the tab and settings icons stay as they are.
- **Screen background:** one plain color, the same as the blocked screen's background.

## Blocking rules

1. An app is blocked if **any** rule blocks it: NFC, a schedule or a daily limit.
2. The NFC tag only controls NFC blocking. It does not lift schedules or limits.
3. While a block is active, its settings can only be made stricter. You can add apps, but you cannot remove apps, raise a limit or delete a schedule. The emergency break length also cannot be changed.

## Emergency break

- Pauses **all** blocks for the length set in settings.
- Can be used once a day. It becomes available again at midnight.
- Started with a button on the NFC tab, after a confirmation. The button is only there while a block is active.
- While it runs, the NFC tab shows when it ends, with a button to end it early. An early end still uses up the day's break.
- When it ends, a blocked app that is open is covered by the blocked screen.
- It only pauses blocking: blocks stay on, so their settings still can only be made stricter.
- Its length is timed by the phone's running timer, so changing the clock does not stretch or replay it. Restarting the phone ends it, and it counts as used.
- Which day it is comes from the phone's clock, so setting the date forward gives a new break.

## Lost tag

- Requesting a reset turns NFC blocking off 24 hours later. It is requested in settings, after a confirmation, and only while NFC blocking is on.
- While it waits, settings and the NFC tab show the time left.
- You can cancel the request in settings. Tapping the tag cancels it automatically.
- The 24 hours are timed by the phone's running timer, so changing the clock does not skip them. After a restart the clock is used too, so that time with the phone off counts, but only if the phone set its date and time automatically when the reset was requested and still does. Without that, the wait counts from the restart.
- The registered tag stays registered. Once blocking is off, a new one can be registered.

## Warnings

A notification appears 5 minutes before a daily limit runs out or a scheduled block starts.

For a period:

- It names the start time and the apps that are about to be blocked. Tapping it opens FocusToad. It goes away when the block starts, or if the accessibility service is switched off.
- A period saved or switched on less than 5 minutes before its start warns straight away.
- Periods starting at the same time share one notification.
- Apps that would be blocked anyway, by the NFC tag or by a period running up to the start, are left out. If none are left, there is no warning.
- There is no warning for a start that an emergency break covers.
- If the phone is asleep 5 minutes before, the warning appears when you wake it, as long as the period has not started.
- It needs the accessibility service and notifications switched on.

For a daily limit:

- Its time only runs down while one of its apps is open, so it warns while one of them is open and 5 minutes or less are left. Opening one with less than 5 minutes left, or lowering the time below that, warns straight away.
- The title gives the limit's name, or its apps if it has none, and the minutes left at that moment, for example "Social: 5 min left today". The text names the apps that will be blocked until midnight. Tapping it opens FocusToad.
- Each limit warns once a day. The warning stays after you leave the app, until you swipe it away, the limit runs out, its time is raised above 5 minutes left, it is switched off or deleted, or midnight.
- It also warns during an emergency break, because used time still counts.
- It needs the accessibility service, usage access and notifications switched on.

## Under the hood

```
NFC tap ──────┐
Schedule ─────┼─► Rules: blocked now? ◄── Accessibility Service (app opened)
Daily limit ──┘            │
                           └─► yes: show the blocked screen
```

| Part | What it does |
|---|---|
| NFC handling | Reads the tag, checks it is the registered one, switches NFC blocking. Works when FocusToad is closed, as long as the phone is unlocked. |
| Rules | One place that answers "is this app blocked right now?" from the NFC state, schedules, limits and emergency break. |
| Accessibility Service | Notices which app is in the foreground and shows the blocked screen. While an app with a limit is open, it reads the time used again just before the limit would run out (at least each minute), and covers the app once it has. |
| Usage tracking | Reads how long each app was used today, using Android's usage statistics. |
| Storage | Keeps settings and state on the phone, so they survive a restart. |
| UI | Kotlin and Jetpack Compose. |

## Permissions

| Permission | Why |
|---|---|
| Accessibility service | To know which app is open |
| Usage access | To count time for daily limits |
| NFC | To read the tag |
| Notifications | For the 5-minute warnings |

## Limitations

Version 1 does not stop you from turning off the accessibility service or uninstalling FocusToad.
