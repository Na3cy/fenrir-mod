# fenrir-mod

An original Fabric mod that adds a progression layer to the [fenrir-pack](https://github.com/Na3cy/fenrir-pack) modpack: a Mechanism window, levels and stats, ranks F to S, timed Rifts, a daily quest and Shades. Working codename; the public name is not final.

Status: early progression prototype. Player level, XP and stat allocation are implemented on the server. The Mechanism screen is implemented; in-game verification is pending.

## Versions

| Part | Version |
| --- | --- |
| Minecraft | 1.21.10 |
| Fabric Loader | 0.19.5 |
| Fabric API | 0.138.4+1.21.10 |
| Java | 21 |

All versions are pinned in `gradle.properties`.

## Build

You need a Java 21 JDK. From the repo folder:

```
./gradlew build
```

On Windows, run `gradlew.bat build` instead. The mod jar ends up in `build/libs/`.

To start a test game or test server with the mod loaded, run `./gradlew runClient` or `./gradlew runServer`.

## Progression prototype

- Press K (rebindable in Controls) to open the Mechanism screen and request stat allocation. Both the client and server need the same mod build.
- `/fenrir stats` displays your level, XP, unspent points and five stats.
- `/fenrir allocate might` spends a point on attack damage. Replace `might` with `agility`, `perception`, `intellect` or `vitality` to spend on the other stats.
- Operators can use `/fenrir grantxp <player> <amount>` to test leveling. Hostile mob kills award progression XP.
- Default balance is in `src/main/resources/fenrir-defaults.properties`. Override individual settings in `config/fenrir.properties` on the server and restart.

The initial bonuses are attack damage, movement speed, entity interaction range, luck and maximum health, respectively. All values and mappings are provisional until gameplay testing. Player data is stored in a persistent Fabric attachment and copied on death.

## Acknowledgements

Development has been assisted by Anthropic's Claude and OpenAI's ChatGPT.

## License

[MIT](LICENSE).
