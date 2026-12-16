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

## 2026-12-10: How roadmap work is done

| Decision | Reason |
|---|---|
| Claude writes one roadmap item at a time, then waits while it is tested | Small steps are easier to test and to ask questions about. |
| The workflow is written in `CLAUDE.md`, not made into a skill | It should apply in every session without being asked for. `CLAUDE.md` is always loaded; a skill is loaded only when needed, and these few steps don't justify one. |
| A Sonnet `reviewer` subagent checks changes before they are committed | A fresh pair of eyes catches problems that testing on the phone can miss. |

## 2026-12-10: Android Studio files in git

| Decision | Reason |
|---|---|
| Shared project settings in `.idea/` are committed | They keep the build setup, code style and inspections the same after a fresh clone. |
| `.idea/deploymentTargetSelector.xml` is ignored | It records which phone or emulator was last picked, so it changes often and only matters on one computer. |

## 2026-12-10: Tabs at the bottom

| Decision | Reason |
|---|---|
| The three tabs are in a bar at the bottom of the screen | Easy to reach with a thumb. |

## 2026-12-10: Swamp witch colors, for now

| Decision | Reason |
|---|---|
| Use the "Swamp witch" colors (purple, olive, orange-brown) instead of mostly green and brown | Picked after trying three themes on the preview screen. To be revisited (issue #2). |

## 2026-12-10: App list

| Decision | Reason |
|---|---|
| Apps are chosen on a separate full screen, not on the tab itself | The list is long, and schedules and daily limits can reuse the screen. |
| Only apps with an app drawer icon are listed | Those are the ones that can be opened. It also avoids asking for permission to see every installed package. |

## 2026-12-10: Saving the chosen apps

| Decision | Reason |
|---|---|
| Each tick is saved straight away, with no Save button | One step less, and nothing gets lost by going back. |
| Stored with Android's SharedPreferences | A short list of package names doesn't need a database or an extra library. |

## 2026-12-11: DataStore instead of SharedPreferences

| Decision | Reason |
|---|---|
| The chosen apps are stored with Jetpack DataStore, replacing SharedPreferences | My choice. DataStore is Android's newer replacement: it reads and writes in the background and reports changes as they happen. |
| A choice saved earlier is moved over automatically | Nothing has to be ticked again after updating. |

## 2026-12-11: Detecting the open app

| Decision | Reason |
|---|---|
| The accessibility service only hears about new windows and cannot read the screen | Knowing which app opened is all that blocking needs. |
| Only full app screens count, not the keyboard or the notification shade | They appear on top of an app without leaving it. |

## 2026-12-11: Blocked screen

| Decision | Reason |
|---|---|
| The blocked screen is a separate Android screen (activity) opened on top of the blocked app | Simpler than drawing a floating window over other apps, and needs no extra permission. |
| Back goes to the home screen | Going back would only return to the blocked app. |
| Until the on/off button exists, NFC blocking is always on | So the blocked screen can be tested. Unticking an app unblocks it. |

## 2026-12-11: Recognizing the NFC tag

| Decision | Reason |
|---|---|
| A random code is written onto the tag, and the tag's serial number is saved too; both must match | My choice. The code makes the tag specific to FocusToad. Also checking the serial number means the code copied onto another tag does not work. |
| The code is written to the tag first, then saved on the phone | If writing fails on a different tag, the previous tag keeps working. Registering the same tag again and failing halfway can leave it unusable (issue #6). |
| A registered tag can only be replaced while NFC blocking is off | Otherwise registering another tag would be a way out of a block. The first tag can be registered at any time. |
| Tags are read in reader mode, while FocusToad is in front | Needs no extra setup and stops other apps opening when the tag is tapped. Tapping with the app closed comes with the tap-to-toggle step. |
| The code is written as an NFC "external type" record, `com.plewciozaur34.focustoad:tag` | Made for app-specific data, so the later tap-when-closed step can ask Android to open FocusToad for exactly this record. |

## 2026-12-11: Blocked screen layout and messages

| Decision | Reason |
|---|---|
| The blocked screen is one full-screen picture, with the text in a card on top | The picture can be drawn as a whole scene. The card keeps the text readable on any picture. |
| Day and night have separate lists of messages | Night messages can talk about bedtime. |

## 2026-12-11: Tapping the tag

| Decision | Reason |
|---|---|
| A tap is handled by a small see-through screen (`TagTapActivity`) that Android opens for the tag's FocusToad record | Works when the app is closed, and needs no background service. It switches blocking, shows a short message and closes. |
| Tapping the registered tag switches blocking both ways, on and off | The in-app "Turn off" button goes away in the next step, so the tag must be able to do both. |
| The in-app button only turns blocking on; when it is on, the tab shows "Tap your tag to turn it off." | Only the tag can turn blocking off, so it cannot be undone from the app. The button stays for turning on, as in the design. |
| A tag that is not the registered one only shows "This is not your FocusToad tag." | So you can tell the tap was read but did not count. |
| The tap does nothing if the phone is locked | Android only opens apps for tags when the phone is unlocked, so this is a limit of the phone and not a choice. |
| After registering, FocusToad keeps reading tags until the tag is moved away (at most 15 seconds; 3 seconds if the tag lists no technology to ask, and blank tags are handled too) | Otherwise the tag still held to the phone counted as a tap and switched blocking on straight after registering. |

## 2026-12-13: Permission walkthrough

| Decision | Reason |
|---|---|
| Full screens on the first launch, then a card on the NFC tab for anything missing | My choice. The walkthrough doesn't get in the way again, but a permission turned off later is still noticed. |
| It asks for all four now, including usage access and notifications, which nothing uses yet | My choice. Everything is granted once. |
| Every step can be skipped | My choice. The app stays usable if something can't be granted, and for testing. |
| Only steps that are still missing are shown | There is nothing to do on the others. |

## 2026-12-13: After a phone restart

| Decision | Reason |
|---|---|
| Nothing of our own runs at startup; FocusToad relies on Android restarting the accessibility service | Android already does this, and the on/off state, chosen apps and tag are saved on the phone. Tested on the phone. |

## 2026-12-13: Only stricter edits during a block

| Decision | Reason |
|---|---|
| While NFC blocking is on, the checkboxes of ticked apps are greyed out in the app list, with a line saying why | It is clear before tapping that they cannot be removed. |
| An app ticked during a block cannot be unticked until the block ends | It is blocked from that moment, so removing it would loosen the block. |
| The store also refuses to remove an app while blocking is on | It checks together with the write, so a tag tapped while the list is open counts straight away. |

## 2026-12-13: Settings screen

| Decision | Reason |
|---|---|
| It shows all three settings now, with the lost-tag reset button greyed out until that item is built | My choice. The whole screen is there from the start. |
| Night is 21:00 to 07:00 until changed | My choice. |
| The emergency break is picked from 5, 10, 15 or 30 minutes, 10 at first | My choice. |
| The break length is locked while NFC blocking is on, on the screen and when saving | A block's settings can only be made stricter. |
| The night times can be changed during a block | They only change how things look. |

## 2026-12-13: Day and night switching

| Decision | Reason |
|---|---|
| Night starting and ending at the same time means it is always day | My choice (issue #8). It is what the times say: a night of no length. |
| Open screens check the clock each new minute, and when they come back | Simple, and needs no alarm or background work. |

## 2026-12-13: Colors from the icon

| Decision | Reason |
|---|---|
| The app uses the icon's colors, replacing "Swamp witch" | My choice. The old values are kept in issue #2. |
| The placeholder pictures are redrawn in the same colors | So they don't clash until the real ones are drawn. |

## 2026-12-13: Emergency break

| Decision | Reason |
|---|---|
| It is started on the NFC tab, not on the blocked screen | My choice. Opening FocusToad on purpose makes it less of an impulse. |
| It asks to confirm before starting | My choice. There is only one a day. |
| It can be ended early, and still counts as used | My choice. Ending it only makes things stricter. |
| The button is only shown while a block is active | So the day's break cannot be wasted when nothing is blocked. |
| Edits stay locked during the break | The block is paused, not off. Otherwise a break would be a way to remove apps for good. |
| It is timed by the time since the phone started, not by the clock | Otherwise setting the clock back would replay the break as often as you like. |
| Restarting the phone ends a running break | My choice. That timer starts over on a restart, and going by the clock again would reopen the loophole. |
| The service checks every second while a break runs | So a blocked app that is open is covered when the break ends, also after the phone has slept. |

## 2026-12-13: Lost-tag reset

| Decision | Reason |
|---|---|
| The wait is timed by the phone's running timer; after a restart also by the clock, but only if date and time were automatic when requested and still are | My choice. Setting the date forward does not skip the wait, and time with the phone off still counts. |
| It is requested in settings, with a confirmation, and only while NFC blocking is on | There is nothing to reset otherwise. |
| The time left is shown in settings and on the NFC tab | So a waiting reset is not forgotten. |
| The registered tag is kept | A found tag still works, and a new one can be registered while blocking is off. |

## 2026-12-13: Changing the clock

| Decision | Reason |
|---|---|
| Ways to get out of a block by changing the phone's clock or date are no longer guarded against or tracked as problems | My choice. I won't do that. Guards already built stay. |

## 2026-12-13: Schedule periods

| Decision | Reason |
|---|---|
| A period's name is optional | My choice. Without one it is listed by its days. |
| Each period has an on/off switch | My choice. Useful for a week off, without deleting it. |
| Starting and ending at the same time cannot be saved | My choice. It could mean nothing or a whole day. |
| While a period is blocking, only apps can be added to it | My choice. Simple and without loopholes. Built with the blocking step. |
| An edited period is kept only when Save is pressed | A half-made period should not start blocking. |
| Periods are stored with DataStore, one value for each field | No extra library or database is needed for a few periods. |

## 2026-12-13: Blocking during periods

| Decision | Reason |
|---|---|
| When the tag and a period both block an app, the blocked screen names both | My choice. Showing only one would promise that the app unblocks too early. |
| A blocking period also locks the break length and offers the emergency break | They are meant for any active block, not only NFC. |
| While a period blocks, its name is locked too | Follows "only apps can be added to it". |
| The store keeps only added apps when saving a blocking period | It checks together with the write, so a period that started while its editor was open counts. |
| The service checks every second while any period is switched on | A period then covers an open app as soon as it starts. |

## 2026-12-13: Warning before a period

| Decision | Reason |
|---|---|
| The accessibility service shows it, without an alarm, so a sleeping phone shows it when woken | My choice. Simpler, and needs no new permission. |
| No warning for apps that are blocked anyway | My choice. A warning is only useful when something is about to change. |
| No warning for a start covered by an emergency break | Nothing is blocked at that time. |

## 2026-12-15: Daily limits

| Decision | Reason |
|---|---|
| The time a day is set with hours and minutes, in 5-minute steps, from 5 minutes to 12 hours | My choice. Flexible, and the steps keep it quick to set. |
| Each limit has its own weekdays | My choice. Weekends can have a different limit, or none. |
| An optional name and an on/off switch, edited on its own screen with Save, like periods | My choice. Works the same way as the schedule. |
| A limit without a name is listed by its apps | The apps say more about a limit than its days do. |
| A limit is locked only once its time has run out today | My choice. Before then, nothing is being blocked. |
| While locked, apps and days can be added and the time lowered | Each of these only makes the limit stricter. |
| The time is set with minus and plus buttons, not a clock | A clock picks a time of day, not a length of time. |
| Limits are stored with DataStore, one value for each field, like periods | Same reason as periods. |

## 2026-12-15: Time used today

| Decision | Reason |
|---|---|
| Time is counted from the phone's usage events since midnight, not its daily totals | The totals do not split exactly at midnight, and the events also show an app that is open right now. |
| An app counts from when one of its screens comes to the front until the last one leaves, or the screen goes off | That is the time you are actually using it. |
| Events from the day before are read too | So an app already open at midnight counts from midnight. |
| On a day the limit doesn't apply it shows "Not limited today" | My choice. |
| A limit that is off shows no time | My choice. It limits nothing. |
| Without usage access each card says to allow it; the button stays on the NFC tab | My choice. |

## 2026-12-15: Blocking when a limit runs out

| Decision | Reason |
|---|---|
| A run-out limit counts as an active block: it offers the emergency break and locks the break length | Same as for periods: they are meant for any active block. |
| The blocked screen names every rule that blocks the app, not only two | Follows the choice to name both NFC and schedule. |
| For a limit it says the app unblocks "at midnight", and joins it with periods that follow on | The used time starts over at midnight. |
| While a limited app is open, the service reads the used time again just before it would run out, and at least once a minute | Reading every second would be wasteful, and a single long wait misses time the phone slept. |
| Usage is only read while an app with a limit today is open | Other apps never need it. |
| The store reads the used time just before each change, to know which limits are locked | A limit can run out while its edit screen is open. |
| The app screens now read the used time each minute on every tab, not only on the Daily limit tab | The NFC tab and settings need to know whether a limit has run out. |

## 2026-12-15: Warning before a limit runs out

| Decision | Reason |
|---|---|
| It warns while one of the limit's apps is open and 5 minutes or less are left, once per limit per day | My choice. The time only runs down while its apps are used. |
| The title names the limit, or its apps, and the minutes left | My choice. |
| It stays after leaving the app, until the limit runs out, is raised, switched off or deleted, or midnight | My choice. A reminder of the time left. |
| It also warns during an emergency break | My choice. Time used during a break still counts. |
| The minutes in the title are not updated while it is shown | Updating would bring back a warning you swiped away. |
| Which limits were warned about is kept in memory only | If the accessibility service restarts, a limit may warn a second time that day. Rare, and harmless. A warning left from before the restart is still taken away once it no longer applies. |

## 2026-12-16: Pixel look design

| Decision | Reason |
|---|---|
| Pixel buttons, cards, tabs and switches are drawn in code, not with image files | They follow the day and night colors by themselves and fit any size. Needs no new library. |
| The pixel font is a file bundled with the app, not downloaded | Works offline and needs no new library. |
| "Blocking now" becomes a gold badge, and daily limits get a usage bar | My choice, after seeing the mockups. |

## 2026-12-16: Building the pixel look

| Decision | Reason |
|---|---|
| The app screens have one plain color behind them, the blocked screen's background, instead of a picture | My choice. Calmer behind the pixel boxes, and one picture less to draw. |
| The tab and settings icons are kept as they are | My choice. |
| The earlier look is written down in issue #14 | So it can be brought back. |
| The font file is named `pixelify_sans.ttf` | Android only accepts lowercase letters, digits and `_` in resource file names. |
| The cards stay `surfaceContainer`, slightly lighter than Material's default | It matches the mockups and stands out on the sage background. |
| Checkboxes, chips, text fields and dialogs stay Material, with the stepped corners and pixel font from the theme | They were not part of the mockups. Only buttons, cards, tabs and switches were redrawn. |

## 2026-12-16: Trying Geist Pixel

| Decision | Reason |
|---|---|
| Try Geist Pixel as the app font instead of Pixelify Sans | My choice, to compare the two. |
| Pixelify Sans stays in the app, one line away in `Type.kt` | So it is easy to switch back. |
| Geist Pixel's single weight is used for every weight, with its default square pixels | It has no bold. Letting Android make one would smear the pixels. |
| The font file is named `geist_pixel.ttf` | Android only accepts lowercase letters, digits and `_` in resource file names. |

## 2026-12-16: Trying VT323

| Decision | Reason |
|---|---|
| Try VT323 as the app font instead of Geist Pixel | My choice, to compare them. |
| Geist Pixel and Pixelify Sans stay in the app, one line away in `Type.kt` | So it is easy to switch back. |
| VT323's single weight is used for every weight | It has no bold, same as Geist Pixel. |
| The font file is renamed from `VT323-Regular.ttf` to `vt323.ttf` | Android only accepts lowercase letters, digits and `_` in resource file names. |
| VT323 text is drawn 1.3 times bigger than Material's standard sizes, with Material's line heights kept unless a line would be shorter than the text (only the biggest styles) | Its capitals are 0.56 of the font size against Geist Pixel's 0.72, so text looked small. At 1.3 times it matches Geist Pixel in letter size and line height. |
