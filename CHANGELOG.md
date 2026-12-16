# Changelog

What changed in each version of FocusToad.

## Unreleased

- Added design documentation and roadmap.
- Added the toad theme with day and night colors.
- Added the three tabs: NFC, Schedule and Daily limit. They are empty for now. The NFC tab has a temporary button to switch between day and night.
- Added a "Choose apps" button on the NFC tab that opens a list of the apps on the phone.
- You can tick the apps your NFC tag should block. The choice is saved and shown on the NFC tab. Nothing is blocked yet.
- Added an accessibility service that notices which app you open. Turn it on in the phone's accessibility settings.
- Opening a ticked app now shows a blocked screen: a full-screen placeholder picture with a random message, the reason and a button to go home. Day and night each have their own messages. The screen has a temporary button to switch between day and night.
- Added a "Turn on" / "Turn off" button on the NFC tab. Ticked apps are only blocked while NFC blocking is on. It starts off, and the choice is saved. The button is temporary: once NFC tags work, the tag will turn blocking off.
- Added a "Register tag" button on the NFC tab. Hold an NFC tag to the phone and FocusToad writes a secret code onto it (replacing what it held) and remembers it. A registered tag can only be replaced while NFC blocking is off. Tapping the tag does not do anything yet.
- Tapping your registered NFC tag now turns NFC blocking on or off, also when FocusToad is closed (the phone must be unlocked). A short message says what happened. A tag with an old or copied FocusToad code shows "not your tag"; other tags are ignored.
- Removed the in-app "Turn off" button. The "Turn on" button stays; while blocking is on, the NFC tab says to tap your tag to turn it off.
- The app icon is now the wizard toad, with a matching one-colour version for themed icons.
- Added a walkthrough that opens on the first launch and helps you turn on the accessibility service, usage access, notifications and NFC. Anything skipped or turned off later shows in a card on the NFC tab.
- While NFC blocking is on, you can add apps to block but not remove them.
- Added a settings screen behind a gear icon on each tab, with the night start and end times and the emergency break length. They are saved but do nothing yet. The break length is locked while NFC blocking is on. The lost-tag reset button is not available yet.
- The app and the blocked screen now switch between day and night at the times set in settings, and the app screens have placeholder background pictures. The temporary day/night buttons are gone.
- New colors, taken from the app icon, for both day and night. The placeholder pictures match them.
- The blocked screen now shows the toad from the app icon on a plain sage background by day and a dark plum one at night.
- Added an emergency break: once a day you can pause all blocks for the length set in settings, from the NFC tab. You can end it early. When it ends, an open blocked app is covered again.
- Added the lost-tag reset in settings: ask for it and NFC blocking turns off 24 hours later. Tapping your tag or pressing cancel stops it.
- Added schedule periods on the Schedule tab: each has weekdays, a start and end time, apps, an optional name and an on/off switch. You can edit and delete them. They do not block anything yet.
- Schedule periods now block their apps, also overnight. An open app is covered when a period starts. While a period is blocking you can only add apps to it, the emergency break works on it, and the break length is locked. A blocked screen left open closes when the period ends.
- A notification now warns you 5 minutes before a schedule period starts blocking.
- Added daily limits on the Daily limit tab: each has apps that share the time, weekdays, a time a day (5 minutes to 12 hours), an optional name and an on/off switch. You can edit and delete them. They do not count or block anything yet.
- Each daily limit now shows the time used today, for example "Used today: 18 min of 30 min". It does not block anything yet.
- Daily limits now block: once a limit's time has run out, its apps are blocked until midnight, also if one is open at that moment. The blocked screen names every rule that blocks an app. A run-out limit can only be made stricter, can be paused with the emergency break, and locks the break length.
- A notification warns you when 5 minutes or less are left of a daily limit while one of its apps is open, naming the limit and the apps that will be blocked until midnight.
- New pixel-game look: a pixel font, buttons with square stepped corners that sink when pressed, outlined cards, square switches, and pixel tabs where the selected one is gold and stands higher. The app screens now have a plain sage (day) or dark plum (night) background, like the blocked screen. A running schedule period shows a gold "Blocking now" badge, and each daily limit has a bar that fills up as the time is used. On the blocked screen, every line of text and the "Go to home screen" button are centered in the card.
