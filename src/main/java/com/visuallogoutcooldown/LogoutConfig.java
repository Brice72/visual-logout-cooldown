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
        description = "Draw a thin shrinking strip inside the lower edge")
    default boolean bar() { return true; }

    @ConfigItem(position = 1, keyName = "ticks", name = "Ticks",
        description = "Show remaining game ticks on the left")
    default boolean ticks() { return true; }

    @ConfigItem(position = 2, keyName = "seconds", name = "Seconds",
        description = "Show estimated seconds on the right")
    default boolean seconds() { return false; }

    @Alpha
    @ConfigItem(position = 3, keyName = "color", name = "Bar tint",
        description = "Choose the color and opacity of the strip")
    default Color color() { return DEFAULT_TINT; }
}
