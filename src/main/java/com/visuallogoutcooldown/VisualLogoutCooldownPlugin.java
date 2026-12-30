package com.visuallogoutcooldown;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
    name = "Visual Logout Cooldown",
    description = "Shows the estimated combat cooldown on the logout button"
)
public final class VisualLogoutCooldownPlugin extends Plugin
{
    @Inject private Client client;
    @Inject private OverlayManager overlays;
    @Inject private LogoutOverlay overlay;

    @Provides
    LogoutConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(LogoutConfig.class);
    }

    @Override
    protected void startUp()
    {
        overlays.add(overlay);
    }

    @Override
    protected void shutDown()
    {
        overlays.remove(overlay);
        overlay.clear();
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        switch (event.getGameState())
        {
            case LOGIN_SCREEN:
            case HOPPING:
            case CONNECTION_LOST:
                overlay.clear();
                break;
            default:
                break;
        }
    }

    @Subscribe
    public void onHitsplatApplied(HitsplatApplied event)
    {
        if (event.getActor() != client.getLocalPlayer())
        {
            return;
        }

        Hitsplat hit = event.getHitsplat();
        if (hit.isMine() || hit.isOthers())
        {
            overlay.restart(client.getTickCount());
        }
    }
}
