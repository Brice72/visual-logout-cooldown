package com.visuallogoutcooldown;

import java.nio.file.Files;
import java.nio.file.Path;
import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public final class DevClient
{
    public static void main(String[] args) throws Exception
    {
        Path home = Path.of(".dev-home").toAbsolutePath().normalize();
        Files.createDirectories(home);
        System.setProperty("user.home", home.toString());
        ExternalPluginManager.loadBuiltin(VisualLogoutCooldownPlugin.class);
        RuneLite.main(new String[] {"--developer-mode", "--disable-telemetry"});
    }
}
