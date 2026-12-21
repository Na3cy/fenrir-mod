# fenrir-mod

An original Fabric mod that adds a progression layer to the [fenrir-pack](https://github.com/Na3cy/fenrir-pack) modpack: a Mechanism window, levels and stats, ranks F to S, timed Rifts, a daily quest and Shades. Working codename; the public name is not final.

Status: early progression prototype. The P2 gameplay gate passed: player level, XP, stat allocation and the Mechanism screen were verified in-game.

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

The initial bonuses are attack damage, movement speed, entity interaction range, luck and maximum health, respectively. Player data is stored in a persistent Fabric attachment and copied on death.

P2 playtesting verified leveling (100 XP resulted in level 2 and three points), Might allocation (attack damage increased from 1.0 to 1.25), progression persistence through reconnect and controlled death/respawn, and 10 XP from a hostile mob kill. The other four stat modifiers have not been independently measured in-game; initial balance remains provisional.

Levels and unspent points are capped at the existing storage limit (2,147,483,647). Excess points and XP earned at the level cap are discarded rather than overflowing.

## Acknowledgements

Development has been assisted by Anthropic's Claude and OpenAI's ChatGPT.

## License

[MIT](LICENSE).
