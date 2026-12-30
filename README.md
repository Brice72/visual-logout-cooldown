# Visual Logout Cooldown

Shows a combat countdown beside Logout on the rating screen and in the World
Switcher. The small door icon and the favorite world buttons stay unobstructed.

The timer estimates 16 game ticks (9.6 seconds) from the last hit or block.
A green check replaces the counter when the estimate reaches zero. The server
decides when you can log out.

Toggle ticks, seconds, the progress bar and the check independently. When both
counters are enabled, ticks appear above seconds. The bar color and opacity
are configurable.
## Build

Run `gradle clean build` with JDK 11 and Gradle 8.14.3.
The tests run without launching RuneLite. The plugin JAR is written to `build/libs/`.

## Development

Run `gradle run` to launch RuneLite in developer mode with the plugin loaded.
Settings, cache and sessions use a separate `.dev-home/` directory.
The client connects to live services. The unit tests require no game account.
