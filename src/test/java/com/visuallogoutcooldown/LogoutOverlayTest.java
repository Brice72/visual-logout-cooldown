package com.visuallogoutcooldown;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import net.runelite.client.ui.FontManager;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LogoutOverlayTest
{
    @Test
    public void pvpFilterIsOptionalAndRecognizesBothZoneFlags()
    {
        assertTrue(!new LogoutConfig() {}.pvpOnly());
        assertTrue(!LogoutOverlay.inPvpZone(0, 0));
        assertTrue(LogoutOverlay.inPvpZone(1, 0));
        assertTrue(LogoutOverlay.inPvpZone(0, 1));
        assertTrue(LogoutOverlay.inPvpZone(1, 1));
    }

    @Test
    public void openingLogoutMidwayShowsOnlyTheRemainingTicks()
    {
        LogoutOverlay overlay = new LogoutOverlay(null, new LogoutConfig() {}, null);
        overlay.restart(100);
        assertEquals(8, overlay.remaining(108));
        assertEquals(5, overlay.remaining(111));
        assertEquals(0, overlay.remaining(116));
    }

    @Test
    public void newHitRestartsTheFullDelay()
    {
        LogoutOverlay overlay = new LogoutOverlay(null, new LogoutConfig() {}, null);
        assertEquals(0, overlay.remaining(100));
        overlay.restart(100);
        assertEquals(16, overlay.remaining(100));
        assertEquals(1, overlay.remaining(115));
        overlay.restart(115);
        assertEquals(16, overlay.remaining(115));
        assertEquals(0, overlay.remaining(131));
        overlay.restart(140);
        overlay.clear();
        assertEquals(0, overlay.remaining(141));
    }

    @Test
    public void tabBarStaysOnTheLeftEdgeAndShrinksDownward()
    {
        assertTrue(!new LogoutConfig() {}.tabBar());
        Rectangle tab = new Rectangle(5, 4, 33, 36);
        for (int ticks = 0; ticks <= 16; ticks++)
        {
            BufferedImage image = new BufferedImage(44, 44, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            LogoutOverlay.paintTabBar(g, tab, ticks, java.awt.Color.RED);
            g.dispose();
            for (int y = 0; y < 44; y++)
            {
                for (int x = 0; x < 44; x++)
                {
                    boolean filled = (x == 6 || x == 7) && y >= 38 - 2 * ticks && y < 38;
                    assertEquals(filled, image.getRGB(x, y) != 0);
                }
            }
        }
    }

    private static final Rectangle PANEL = new Rectangle(40, 10, 190, 260);

    @Test
    public void standardAndRatingScreensKeepTheNativeButtonClear()
    {
        verify(new Rectangle(63, 70, 144, 36), 260, false);
        verify(new Rectangle(63, 128, 144, 36), 260, false);
        verify(new Rectangle(40, 54, 190, 202), 232, false);
    }

    @Test
    public void switcherLeavesTheDoorAndFavouritesClear()
    {
        Rectangle door = new Rectangle(207, 239, 21, 30);
        verify(door, 260, true);
        verify(door, 232, true);
        verify(new Rectangle(40, 209, 190, 61), 232, true);
    }

    private static void verify(Rectangle button, int width, boolean switcher)
    {
        int slot = LogoutOverlay.slotX(button, PANEL, width, switcher);
        assertTrue(slot >= 0 && slot + 18 <= width);
        BufferedImage mark = new BufferedImage(12, 12, BufferedImage.TYPE_INT_ARGB);
        mark.setRGB(6, 6, 0xff00ff00);
        BufferedImage image = new BufferedImage(width, 280, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try
        {
            g.setFont(FontManager.getRunescapeSmallFont());
            g.setBackground(new java.awt.Color(0, true));
            for (int mask = 0; mask < 16; mask++)
            {
                LogoutConfig config = settings(mask);
                for (int ticks = 0; ticks <= 16; ticks++)
                {
                    g.clearRect(0, 0, width, 280);
                    LogoutOverlay.paint(g, button, PANEL, width, switcher, ticks, config, mark);
                    int expected = ticks == 0 ? mask & 8 : mask & 7;
                    assertEquals("ticks=" + ticks + " mask=" + mask, expected,
                        visibleParts(image, button, switcher, slot, config));
                }
            }
        }
        finally
        {
            g.dispose();
        }
    }

    private static LogoutConfig settings(int mask)
    {
        return new LogoutConfig()
        {
            public boolean ticks() { return (mask & 1) != 0; }
            public boolean seconds() { return (mask & 2) != 0; }
            public boolean bar() { return (mask & 4) != 0; }
            public boolean checkmark() { return (mask & 8) != 0; }
        };
    }

    private static int visibleParts(BufferedImage image, Rectangle button, boolean switcher,
        int slot, LogoutConfig config)
    {
        int parts = 0;
        int center = button.y + button.height / 2;
        for (int y = 0; y < image.getHeight(); y++)
        {
            for (int x = 0; x < image.getWidth(); x++)
            {
                int pixel = image.getRGB(x, y);
                if (pixel == 0)
                {
                    continue;
                }
                if (switcher)
                {
                    assertTrue(!PANEL.contains(x, y));
                }
                if (y == (switcher ? center + 12 : button.y + button.height - 5)
                    || y == (switcher ? center + 13 : button.y + button.height - 4))
                {
                    parts |= 4;
                    continue;
                }
                assertTrue(x >= slot && x < slot + 18);
                assertTrue(!button.contains(x, y));
                if (pixel == 0xff00ff00)
                {
                    parts |= 8;
                }
                else if (config.seconds() && (!config.ticks() || y >= center))
                {
                    parts |= 2;
                }
                else
                {
                    parts |= 1;
                }
            }
        }
        return parts;
    }
}
