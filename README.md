# Create-BTA

Rotational power for [Better than Adventure](https://www.betterthanadventure.net/) 8.0.1: shafts, cogwheels and the machines they drive.

The kinetic simulation is ported from [Create](https://github.com/Creators-of-Create/Create) (MIT). All textures and models are original, none of Create's assets are included. Create-BTA is not affiliated with or endorsed by the Create team.

## Blocks

| Block | |
|---|---|
| Shaft | Passes rotation along its axis |
| Cogwheel, Large Cogwheel | Mesh side by side, diagonally at a ratio of 1:2, or as two large ones at a right angle |
| Gearbox | Takes rotation around a corner |
| Clutch, Gearshift | Disconnect or reverse while powered by redstone |
| Hand Crank | 32 RPM for as long as you keep turning |
| Water Wheel | 8 RPM for every side with fluid flowing past it |
| Creative Motor | Click to change the speed, sneak-click to reverse |
| Millstone | Grinds items dropped or placed into it, driven from below |
| Mechanical Drill | Breaks the block in front of it |
| Mechanical Fan | Pushes entities, or pulls them when turning backwards |

Every network has a stress capacity provided by its generators. Once the machines need more than that everything stops. Use the Rotation Gauge on any part to see the speed and stress of its network.

## Building

Needs JDK 17 and 21.

- `./gradlew build` puts the jar into `build/libs`
- `./gradlew runClient` starts the game
- `./gradlew runKineticTest` runs the tests inside of a real server
- `./gradlew runShowcase` builds a demo contraption and saves pictures of it to `build/run-showcase`

[HalpLibe](https://github.com/Turnip-Labs/bta-halplibe) 6.2.0 or newer is required.
