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
- **Details:** The app uses the "Swamp witch" colors for now. They are not final and should be looked at again. The colors are in `ui/theme/Color.kt`.
- **Tried so far:** Three themes, each with day and night colors, switchable on the theme preview screen. The values below are the day colors; the other two themes were removed from the code.

| Theme | Main | Second | Highlight | Background | Feel | Status |
|---|---|---|---|---|---|---|
| Moss | leaf green `#3F6B2A` | brown `#7A5535` | purple `#7B3FA0` | cream `#F6F3E4` | earthy, warm | removed |
| Lily pond | teal `#006A60` | fresh green `#4C662B` | pink `#9A3D84` | pale mint `#EFF8F5` | cool, fresh | removed |
| Swamp witch | purple `#6B3E8E` | olive `#5E6300` | orange-brown `#8B5000` | pale lilac `#F8F2F7` | bold, magical | in use |

Night colors of the removed themes (main, second, highlight, background):
- Moss: `#A7D28D`, `#EDBD96`, `#E0B6FF`, `#14160F`
- Lily pond: `#82D5C8`, `#B1D18A`, `#FFACE3`, `#0C1716`

Mixing themes is also an option, for example Moss with the pink highlight from Lily pond.

## Done

### #1: Decide which `.idea` files belong in git
- **Type:** task
- **Found:** 2026-12-10
- **Details:** Android Studio changed `.idea/gradle.xml` and `.idea/misc.xml` and created new files in `.idea/` that git does not track. Each should be committed or added to `.gitignore`.
- **Fixed:** 2026-12-10. Shared project settings are committed; `deploymentTargetSelector.xml` is ignored.
