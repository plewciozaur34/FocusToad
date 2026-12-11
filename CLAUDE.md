# FocusToad

Personal Android app that blocks chosen apps by NFC tag, schedule or daily limit. Toad-themed. For one user, not for the Play Store.

## Docs

- `docs/how-it-works.md`: the agreed design. Read it before building a feature.
- `docs/roadmap.md`: milestones and progress. Work in this order.
- `docs/decisions.md`: why things were chosen.
- `ISSUES.md`: bugs, chores and open questions.

## Tech

- Kotlin and Jetpack Compose, single `app` module
- Package `com.plewciozaur34.focustoad`
- `minSdk` 36, `targetSdk` 37
- Dependency versions live in `gradle/libs.versions.toml`

## Commands (PowerShell)

```powershell
.\gradlew.bat assembleDebug          # build
.\gradlew.bat testDebugUnitTest      # unit tests
.\gradlew.bat installDebug           # install on a connected phone
```

NFC and app blocking need to be checked on a real phone.

## Code rules

- Colors, fonts and shapes are defined only in `ui/theme/`. Screens never hardcode them.
- Screens use FocusToad's shared buttons, cards and tabs, so the look can later be changed to a pixel-game style in one place.
- Dynamic color stays off.
- All user-facing text goes in `strings.xml`, in English.
- The logic that decides whether an app is blocked lives in one place, separate from Android and UI code, and has unit tests.

## After each change

- Tick items in `docs/roadmap.md` once I have tested them and said they work.
- Update `docs/how-it-works.md` if behavior changed, and add to `docs/decisions.md` if a choice was made.
- Add user-visible changes to `CHANGELOG.md`.
- Record new problems in `ISSUES.md`; move fixed ones to Done.

## Working with me

- Ask clarifying questions when the design is unclear, instead of guessing.
- Never do anything on my physical phone, even when it is connected: no `installDebug`, no `adb` commands (not even reading logs or settings). Tell me what to do instead, for example "switch on notifications".

### Working through the roadmap

You write the code; I test it and ask questions about it. For each item:

1. Take the next unticked item in `docs/roadmap.md`, or the one I name. Only one item at a time.
2. Write the code, then build it and run the unit tests.
3. Tell me what you changed, in which files, and how to test it: the steps to follow and what I should see. If there is nothing to see on the phone yet, say how else I can check it.
4. Stop and wait. Answer my questions about the code, and fix what doesn't work.
5. When I say it works, run the `reviewer` subagent (`.claude/agents/reviewer.md`, uses Sonnet) on the uncommitted changes.
6. Fix the issues it finds, then build and run the unit tests again. Tell me what it found and what you fixed. If a fix changes how the app behaves, ask me to test it again. If you think a finding is wrong, tell me why instead of fixing it.
7. Tick the item. Don't start the next item until I ask.

I make commits myself. Never commit, and don't ask or offer to commit.

Run the `reviewer` subagent whenever I ask for a review, and before I commit if I tell you I'm about to.
