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

Nothing open.

## Done

### #1: Decide which `.idea` files belong in git
- **Type:** task
- **Found:** 2026-12-10
- **Details:** Android Studio changed `.idea/gradle.xml` and `.idea/misc.xml` and created new files in `.idea/` that git does not track. Each should be committed or added to `.gitignore`.
- **Fixed:** 2026-12-10. Shared project settings are committed; `deploymentTargetSelector.xml` is ignored.
