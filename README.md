# Pick it up!

If a mob threw it at you, it's yours now.

A Fabric mod for Minecraft 26.4.1.

## What it does

**Pick it up off the ground.** Walk over arrows shot by skeletons, strays, pillagers and any other mob, or tridents thrown by drowned, and they go into your inventory. Arrows with an effect become the matching vanilla tipped arrow, so they stack.

**Or catch it in the air.** Press <kbd>R</kbd> with an empty hand just before something hits you. You have less than half a second, and have to be looking towards it.

| Thrown at you | You get |
| --- | --- |
| Arrow | Arrow, tipped arrow or spectral arrow |
| Drowned's trident | Trident |
| Ghast or blaze fireball | Fire charge, and burnt fingers unless you have Fire Resistance |
| Witch's potion | The potion |
| Breeze's wind charge | Wind charge |
| Snow golem's snowball, frostbite's ice ball | Snowball, ice ball |

Projectiles from other mods work if they are based on arrows or on an item. Things you couldn't hold, such as wither skulls and shulker bullets, can't be caught.

**Without breaking tridents.** A drowned only has one trident. Take it, and it's gone from the drowned's hand. It has also been used: 25 to 75% of its durability is missing.

There are five advancements to find.

## Installing

Needs [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api). On a server, picking things up works for every player, even without the mod. Catching needs the mod on the player's side as well.

## Settings

Every part is a game rule, all `true` by default. Change them with `/gamerule` or on the Create World screen.

| Game rule | |
| --- | --- |
| `pickitup:pick_up_arrows` | Arrows can be picked up |
| `pickitup:pick_up_tridents` | Tridents can be picked up |
| `pickitup:worn_tridents` | Tridents have lost durability |
| `pickitup:disarm_throwers` | Taking a trident disarms the mob |
| `pickitup:catch_projectiles` | Projectiles can be caught |

Data packs can exclude projectiles with the entity type tags `pickitup:cannot_pick_up` and `pickitup:cannot_catch`.

## Building

Needs Java 25. `./gradlew build` builds the mod into `build/libs` and runs the server game tests. `./gradlew runClientGameTest` runs the client test.

## Releasing

1. Set `version` in `gradle.properties` and add a section for it to `CHANGELOG.md`.
2. Run the *Release* workflow from the Actions tab, or push a matching tag such as `v1.1.0`.

It builds the mod, creates the tag and GitHub release, and publishes to each site that is set up under *Settings > Secrets and variables > Actions*:

| Site | Secret | Variable |
| --- | --- | --- |
| Modrinth | `MODRINTH_TOKEN` | `MODRINTH_PROJECT_ID` |
| CurseForge | `CURSEFORGE_TOKEN` | `CURSEFORGE_PROJECT_ID` |

## License

[MIT](LICENSE)
