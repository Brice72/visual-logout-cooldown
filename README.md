# Visual Logout Cooldown

Shows the estimated combat logout delay beside the Logout button, including
in the World Switcher. A hit or block on your character starts a 16-tick timer
(9.6 seconds). A green check means the estimate has expired. The server
decides when you can log out.

| Logout | World Switcher |
|:---:|:---:|
| ![15 ticks remaining beside Logout](docs/logout.png) | ![9 ticks remaining beside the door icon](docs/world-switcher.png) |

![Green check beside Logout after the timer expires](docs/ready.png)

## Settings

- Show ticks, seconds or both. Ticks appear above seconds.
- Set the color and opacity of the progress bar or turn it off.
- Turn off **Ready checkmark** to hide the check when the timer expires.
- Enable **Logout tab bar** to see the timer on the left edge of the door tab
  while another panel is open. This option is off by default.
- **Display in PvP Zones only** hides all indicators outside the Wilderness
  and other PvP areas. It is off by default. Leaving a PvP area does not
  reset the timer.

## Development

Use JDK 11 and Gradle 8.14.3.

- `gradle clean build` runs the unit tests and writes the JAR to `build/libs/`.
- `gradle run` launches RuneLite in developer mode with a separate profile in
  `.dev-home/`. This starts a live client.
