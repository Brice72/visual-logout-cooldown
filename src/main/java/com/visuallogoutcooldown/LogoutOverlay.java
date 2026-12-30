package com.visuallogoutcooldown;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class LogoutOverlay extends Overlay
{
    // The client does not expose the server logout deadline.
    private static final int DURATION = 16;
    private static final int LABEL_WIDTH = 76;
    private static final Color INK = new Color(255, 219, 146);
    private static final String[] TICKS = new String[DURATION + 1];
    private static final String[] SECONDS = new String[DURATION + 1];

    static
    {
        for (int i = 1; i <= DURATION; i++)
        {
            int tenths = i * 6;
            TICKS[i] = i + "t";
            SECONDS[i] = tenths / 10 + "." + tenths % 10 + "s";
        }
    }

    private final Client client;
    private final LogoutConfig config;
    private int endTick;

    @Inject
    LogoutOverlay(Client client, LogoutConfig config)
    {
        this.client = client;
        this.config = config;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.MANUAL);
        drawAfterInterface(InterfaceID.LOGOUT);
    }

    void restart(int tick)
    {
        endTick = tick + DURATION;
    }

    void clear()
    {
        endTick = 0;
    }

    int remaining(int tick)
    {
        int left = endTick - tick;
        return left > 0 && left <= DURATION ? left : 0;
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        int ticks = remaining(client.getTickCount());
        if (ticks == 0)
        {
            return null;
        }

        Widget button = client.getWidget(InterfaceID.Logout.LOGOUT);
        if (button == null || button.isHidden())
        {
            return null;
        }

        graphics.setFont(FontManager.getRunescapeSmallFont());
        paint(graphics, button.getBounds(), ticks, config);
        return null;
    }

    static void paint(Graphics2D g, Rectangle box, int ticks, LogoutConfig config)
    {
        if (box.width < 24 || box.height < 16 || ticks <= 0)
        {
            return;
        }
        int left = box.x + 5;
        int width = box.width - 10;
        if (config.bar())
        {
            g.setColor(config.color());
            g.fillRect(left, box.y + box.height - 6, width * ticks / DURATION, 2);
        }

        boolean showTicks = config.ticks();
        boolean showSeconds = config.seconds();
        if (!showTicks && !showSeconds)
        {
            return;
        }

        // Hide counters that would overlap the native label.
        FontMetrics font = g.getFontMetrics();
        int space = (width - LABEL_WIDTH) / 2;
        int y = box.y + (box.height + font.getAscent() - font.getDescent()) / 2;
        if (showTicks)
        {
            counter(g, TICKS[ticks], left + 2, y, space, false);
        }
        if (showSeconds)
        {
            counter(g, SECONDS[ticks], left + width - 3, y, space, true);
        }
    }

    private static void counter(Graphics2D g, String text, int x, int y, int space, boolean right)
    {
        int size = g.getFontMetrics().stringWidth(text);
        if (size + 4 > space)
        {
            return;
        }
        int start = right ? x - size : x;
        g.setColor(Color.BLACK);
        g.drawString(text, start + 1, y + 1);
        g.setColor(INK);
        g.drawString(text, start, y);
    }
}
