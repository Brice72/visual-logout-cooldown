package com.visuallogoutcooldown;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("visuallogoutcooldown")
public interface LogoutConfig extends Config
{
    Color DEFAULT_TINT = new Color(235, 76, 42, 145);

    @ConfigItem(position = 0, keyName = "bar", name = "Cooldown bar",
        description = "Show a thin progress bar during combat")
    default boolean bar() { return true; }

    @ConfigItem(position = 1, keyName = "ticks", name = "Ticks",
        description = "Show remaining game ticks beside Logout")
    default boolean ticks() { return true; }

    @ConfigItem(position = 2, keyName = "seconds", name = "Seconds",
        description = "Show estimated seconds beside Logout")
    default boolean seconds() { return false; }

    @Alpha
    @ConfigItem(position = 3, keyName = "color", name = "Bar tint",
        description = "Choose the color and opacity of the strip")
    default Color color() { return DEFAULT_TINT; }

    @ConfigItem(position = 4, keyName = "checkmark", name = "Ready checkmark",
        description = "Show a green check when the estimated combat timer is clear")
    default boolean checkmark() { return true; }

    @ConfigItem(position = 5, keyName = "tabBar", name = "Logout tab bar",
        description = "Show a vertical cooldown bar on the left edge of the Logout tab")
    default boolean tabBar() { return false; }

    @ConfigItem(position = 6, keyName = "pvpOnly", name = "Display in PvP Zones only",
        description = "Hide all indicators outside the Wilderness and other PvP areas")
    default boolean pvpOnly() { return false; }
}
