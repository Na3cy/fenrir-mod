# fenrir-mod

An original Fabric mod that adds a progression layer to the [fenrir-pack](https://github.com/Na3cy/fenrir-pack) modpack: a Mechanism window, levels and stats, ranks F to S, timed Rifts, a daily quest and Shades. Working codename; the public name is not final.

Status: empty skeleton. It loads and logs one line, nothing more yet.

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

## License

[MIT](LICENSE).
