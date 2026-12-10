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

- Tick finished items in `docs/roadmap.md`.
- Update `docs/how-it-works.md` if behavior changed, and add to `docs/decisions.md` if a choice was made.
- Add user-visible changes to `CHANGELOG.md`.
- Record new problems in `ISSUES.md`; move fixed ones to Done.

## Working with me

- Ask clarifying questions when the design is unclear, instead of guessing.
