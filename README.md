# Compose Deep Dives

[![Build](https://github.com/tugbaa/compose-deep-dives/actions/workflows/build.yml/badge.svg)](https://github.com/tugbaa/compose-deep-dives/actions/workflows/build.yml)

**The Compose mechanisms Android developers use every day but rarely see.**

Companion code for the *Compose Deep Dives* article series (Turkish: *Compose'un Derinlikleri*) on [Medium](https://medium.com/@tugbacevizci). Each article has its own module with small, focused samples you can run and break.

## Series

| # | Topic | Article | Code |
|---|-------|---------|------|
| 01 | Writing custom modifiers with Modifier.Node | [EN](https://medium.com/@tugbacevizci/compose-deep-dives-1-writing-custom-modifiers-with-modifier-node-1f4ebfcf5502) · [TR](https://medium.com/@tugbacevizci/composeun-derinlikleri-1-modifier-node-ile-custom-modifier-yazmak-b16a1ac67fc1) | [`samples/modifier-node`](samples/modifier-node) |
| 02 | Input system: touch, focus and keyboard | [TR](https://medium.com/@tugbacevizci/composeun-derinlikleri-2-dokunma-focus-ve-klavye-888e60b9b1dc) | [`samples/input-system`](samples/input-system) |
| 03 | Layout Engine: measure and placement | [EN](https://medium.com/@tugbacevizci/compose-deep-dives-3-the-layout-engine-measure-and-placement-5d4cab2b690c) · [TR](https://medium.com/@tugbacevizci/composeun-derinlikleri-3-layout-motoru-measure-ve-placement-90ea60752457) | [`samples/layout-engine`](samples/layout-engine) |
| 04 | Recomposition: when does Compose run? | Coming soon | – |
| 05 | Snapshot System: how Compose sees state changes | Coming soon | – |
| 06 | Stability and Skipping | Coming soon | – |
| 07 | Performance: tracing and real measurement | Coming soon | – |

## Running the samples

Open the project in Android Studio and run the `app` configuration. The app is a simple catalog: pick an article, see its samples.

Every sample is also a plain `@Composable` with a `@Preview`, so you can explore it without a device.

## Project structure

```
app/                     Sample catalog (launcher)
samples/modifier-node/   01 · Modifier.Node
samples/input-system/    02 · Input System
samples/layout-engine/   03 · Layout Engine
```

## Author

Tuğba Cevizci · [Medium](https://medium.com/@tugbacevizci) · [LinkedIn](https://www.linkedin.com/in/tugbacevizci) · [X](https://x.com/tugbacevizcii)

## License

[Apache License 2.0](LICENSE)
