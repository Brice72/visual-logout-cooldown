package com.visuallogoutcooldown;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class LogoutOverlay extends Overlay
{
    // The client does not expose the server logout deadline.
    private static final int DURATION = 16;
    private static final int SLOT = 18;
    private static final int GAP = 2;
    private static final Color INK = new Color(255, 219, 146);
    private static final String[] TICKS = new String[DURATION + 1];
    private static final String[] SECONDS = new String[DURATION + 1];

    static
    {
        for (int i = 1; i <= DURATION; i++)
        {
            int tenths = i * 6;
            TICKS[i] = Integer.toString(i);
            SECONDS[i] = tenths / 10 + "." + tenths % 10;
        }
    }

    private final Client client;
    private final LogoutConfig config;
    private final SpriteManager sprites;
    private BufferedImage check;
    private int endTick;

    @Inject
    LogoutOverlay(Client client, LogoutConfig config, SpriteManager sprites)
    {
        this.client = client;
        this.config = config;
        this.sprites = sprites;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.MANUAL);
        drawAfterInterface(InterfaceID.LOGOUT);
        drawAfterInterface(InterfaceID.WORLDSWITCHER);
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
        if (ticks == 0 && !config.checkmark())
        {
            return null;
        }

        Widget button = client.getWidget(InterfaceID.Logout.LOGOUT);
        boolean switcher = button == null || button.isHidden();
        if (switcher)
        {
            button = client.getWidget(InterfaceID.Worldswitcher.LOGOUT);
        }
        Widget panel = client.getWidget(switcher
            ? InterfaceID.Worldswitcher.UNIVERSE : InterfaceID.Logout.UNIVERSE);
        if (button == null || button.isHidden() || button.getOpacity() == 255 || panel == null)
        {
            return null;
        }

        if (ticks == 0 && check == null)
        {
            check = sprites.getSprite(SpriteID.TICK, 0);
        }
        graphics.setFont(FontManager.getRunescapeSmallFont());
        paint(graphics, button.getBounds(), panel.getBounds(), client.getCanvasWidth(),
            switcher, ticks, config, check);
        return null;
    }

    // The switcher has favorite worlds immediately to the left of its door icon.
    static int slotX(Rectangle button, Rectangle panel, int canvasWidth, boolean switcher)
    {
        int left = button.x - GAP - SLOT;
        if (!switcher && left >= panel.x)
        {
            return left;
        }
        int right = panel.x + panel.width + GAP;
        return right + SLOT <= canvasWidth ? right : panel.x - GAP - SLOT;
    }

    static void paint(Graphics2D g, Rectangle button, Rectangle panel, int canvasWidth,
        boolean switcher, int ticks, LogoutConfig config, BufferedImage check)
    {
        if (button.isEmpty() || panel.isEmpty() || !panel.intersects(button))
        {
            return;
        }

        int x = slotX(button, panel, canvasWidth, switcher);
        int center = button.y + button.height / 2;
        if (x < 0 || x + SLOT > canvasWidth)
        {
            return;
        }

        if (ticks == 0)
        {
            if (config.checkmark() && check != null)
            {
                int size = Math.min(14, Math.min(check.getWidth(), check.getHeight()));
                g.drawImage(check, x + (SLOT - size) / 2, center - size / 2, size, size, null);
            }
            return;
        }

        if (config.bar())
        {
            boolean compact = switcher || button.width < 80;
            int width = compact ? SLOT : button.width - 10;
            int start = compact ? x : button.x + 5;
            int y = compact ? center + 12 : button.y + button.height - 5;
            g.setColor(config.color());
            g.fillRect(start, y, Math.max(1, width * ticks / DURATION), 2);
        }

        boolean showTicks = config.ticks();
        boolean showSeconds = config.seconds();
        boolean both = showTicks && showSeconds;
        if (showTicks)
        {
            counter(g, TICKS[ticks], x, center - (both ? 6 : 0));
        }
        if (showSeconds)
        {
            counter(g, SECONDS[ticks], x, center + (both ? 5 : 0));
        }
    }

    private static void counter(Graphics2D g, String text, int x, int center)
    {
        FontMetrics font = g.getFontMetrics();
        int width = font.stringWidth(text);
        if (width >= SLOT)
        {
            return;
        }
        int start = x + (SLOT - width) / 2;
        int baseline = center + (font.getAscent() - font.getDescent()) / 2;
        g.setColor(Color.BLACK);
        g.drawString(text, start + 1, baseline + 1);
        g.setColor(INK);
        g.drawString(text, start, baseline);
    }
}
