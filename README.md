# Slime Shot (Fabric, Minecraft 1.21.1)

- Craft the **Slime Blaster** (3 slime balls top row, slime/iron/slime middle, iron below: SSS / SIS / _I_), or grab it from the Tools creative tab.
- Hold it and **right-click 5 times**. Both arms pump forward and up each time, then one straight white line of slime shoots out for about a second.
- The line is white, see-through and glossy. Where it hits, small slime droplets fly off (no particles).
- Mobs and players it hits are slowed.
- Slime leaves a white see-through puddle on the ground for about 5 seconds; standing in it slows you.

## Build the jar
1. Install JDK 21.
2. In this folder run `gradle build` (or open it in IntelliJ, set the Gradle JVM to 21, run the `build` task).
3. The mod file is `build/libs/slime-shot-1.0.0.jar` (not the `-sources` one).

## Upload to Modrinth
New project -> Mod -> upload the jar, set Loader = Fabric, Game version = 1.21.1, add dependency Fabric API.
