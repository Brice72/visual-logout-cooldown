# Visual Logout Cooldown

A RuneLite plugin that draws a thin bar and a tick count inside the logout button.
Seconds are optional. Each indicator can be toggled independently. The bar color
and opacity are configurable.

The countdown estimates 16 game ticks (9.6 seconds) from the last hit or block
on your character. It disappears at zero. The server decides when you can log out.

## Build

Run `gradle clean build` with JDK 11 and Gradle 8.14.3.
The tests run without launching RuneLite. The plugin JAR is written to `build/libs/`.

## Development

Run `gradle run` to launch RuneLite in developer mode with the plugin loaded.
Settings, cache and sessions use a separate `.dev-home/` directory.
The client connects to live services. The unit tests require no game account.
