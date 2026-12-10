# Decisions

Why things are the way they are. Add new entries at the bottom.

## 2026-12-10: Initial design

| Decision | Reason |
|---|---|
| Personal use only, no Play Store | No need to meet Play Store rules for accessibility services. |
| Android 16 or newer | It is what the target phone runs, and the project already requires it. |
| Block using an Accessibility Service | Reacts as soon as an app opens. Polling usage statistics is slower and uses more battery; Device Owner mode is too complex to set up. |
| Each schedule has its own apps | Different times of day need different blocks. |
| Daily limits cover one app or a group | Most flexible; a single app is just a group of one. |
| The NFC tag does not lift schedules or limits | Otherwise a tap would skip them. |
| Active blocks can only be made stricter | Stops editing your way out of a block. |
| One emergency break a day, for all blocks | A way out when really needed, without being easy to abuse. |
| Lost tag: reset after 24 hours | Recovery without needing a spare tag, slow enough not to be a shortcut. |
| One built-in picture on the blocked screen, with a day and a night version | Same picture for every block type keeps the drawing work small. |
| No protection against uninstalling in version 1 | Keeps the first version simple. |
| Toad theme: green, brown and purple | Matches the app's name. |
| Day and night follow times set in the app | Independent of the phone's dark mode setting. |
| Random message on the blocked screen | More fun than the same line every time. |
| Styling kept in one place, with shared components | A cozy pixel-game look can be added later without rewriting screens. |
| Issues tracked in `ISSUES.md`, not GitHub Issues | Everything stays in the repository. |
