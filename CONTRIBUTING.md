# Contributing

Thanks for helping with the mod. This repo holds the mod's code only. The modpack lives in [fenrir-pack](https://github.com/Na3cy/fenrir-pack).

## Setup

1. Install a Java 21 JDK (for example Temurin 21).
2. Clone the repo and open the folder in IntelliJ IDEA (Community is fine). It imports the Gradle project on its own.
3. Run `./gradlew build` once (on Windows: `gradlew.bat build`).

## How to propose a change

1. For anything bigger than a typo, open an issue first so we can agree on it.
2. Make a branch from `main`, for example `add-stat-attachment`.
3. Keep each pull request to one small change.
4. Fill in the pull request template, including how you tested it.

## Code rules

- Game logic runs on the server. The client only shows things (screens, HUD).
- Keep the entry point thin: it only registers things. Each system gets its own package.
- Pure logic (math, odds) lives in plain classes with unit tests that run without Minecraft.
- Tunable numbers go in config files or datapacks, never hard-coded.
- Use what Minecraft, Fabric API or an installed pack mod already offers before writing your own.
- Catch specific exceptions with a clear message for each failure. No raw types or unchecked casts.
- Pin every dependency to an exact version in `gradle.properties`.
- Original names and assets only.

## Checks

CI runs exactly this command on every pull request, on Java 21. Run it locally before you push:

```
./gradlew build
```

On Windows, run `gradlew.bat build`. It compiles with every compiler warning treated as an error and runs the unit tests.

To try the mod in a game, run `./gradlew runClient` or `./gradlew runServer`. Both use the `run/` folder, which is never committed.

## Privacy

This repo is public and git history is permanent. Never commit real names, email addresses, server addresses or IPs, world saves, logs, screenshots or anything from the `run/` folder. Test data uses made-up player names and UUIDs. Commit under your GitHub username and your GitHub noreply email:

```
git config user.name "YOUR-GITHUB-USERNAME"
git config user.email "ID+YOUR-GITHUB-USERNAME@users.noreply.github.com"
```

You can find your noreply address on GitHub under Settings, Emails.

## Code of conduct

Everyone taking part agrees to the [Code of Conduct](CODE_OF_CONDUCT.md).
