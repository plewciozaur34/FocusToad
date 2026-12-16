# Roadmap

Work on one item at a time, and tick it off once it has been tested (see "Working through the roadmap" in [CLAUDE.md](../CLAUDE.md)). Each milestone is done when it works on the phone and the docs are up to date.

## 0. Setup
- [x] Write design docs
- [x] Set up issue tracking in [ISSUES.md](../ISSUES.md)
- [x] Decide which `.idea` files belong in git (issue #1)

## 1. Choose apps
- [x] Toad theme colors (day and night) and shared buttons, cards and tabs
- [x] Three-tab layout
- [x] List installed apps
- [x] Pick apps for NFC blocking and save the choice

## 2. Blocking
- [x] Accessibility service that detects the open app
- [x] Blocked screen with placeholder picture and random message
- [x] On/off button on the NFC tab (turning off is temporary, for testing)

## 3. NFC
- [x] Register a tag
- [x] Tap to turn blocking on and off, also when the app is closed
- [x] Remove the in-app "off" button

## 4. Reliability
- [x] Walkthrough for granting permissions
- [x] Blocking survives a phone restart
- [x] Only allow stricter edits while a block is active
- [x] Settings screen
- [x] Day/night switching at times set in settings, with placeholder backgrounds
- [x] Emergency break, once a day
- [x] Lost-tag reset after 24 hours

## 5. Schedules
- [x] Create, edit and delete time periods with weekdays and apps
- [x] Block during periods, including overnight ones
- [x] Warning 5 minutes before a period starts

## 6. Daily limits
- [x] Create limits for one app or a group
- [x] Show time used today
- [x] Block when the limit runs out, even if the app is open
- [x] Warning 5 minutes before the limit runs out

## 7. Polish
- [x] Cozy pixel-game look (pixel font, pixel-art buttons)
- [ ] Add the real blocked-screen pictures (day and night). The app screens have a plain color instead of a picture; the unused `background_day.png` and `background_night.png` stay in `res/drawable-nodpi` only to switch back (issue #14).

## Later ideas
- Protection against disabling or uninstalling the app during a block
