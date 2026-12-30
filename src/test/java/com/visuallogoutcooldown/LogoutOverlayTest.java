package com.visuallogoutcooldown;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LogoutOverlayTest
{
    @Test
    public void openingLogoutMidwayShowsOnlyTheRemainingTicks()
    {
        LogoutOverlay overlay = new LogoutOverlay(null, new LogoutConfig() {});
        overlay.restart(100);
        assertEquals(8, overlay.remaining(108));
        assertEquals(5, overlay.remaining(111));
        assertEquals(0, overlay.remaining(116));
    }

    @Test
    public void newHitRestartsTheFullDelay()
    {
        LogoutOverlay overlay = new LogoutOverlay(null, new LogoutConfig() {});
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
    public void countersAndBarAreIndependent()
    {
        for (int mask = 0; mask < 8; mask++)
        {
            LogoutConfig config = settings(mask);
            for (int ticks = 0; ticks <= 16; ticks++)
            {
                assertEquals(ticks == 0 ? 0 : mask, visibleParts(config, ticks, 174));
            }
        }
    }

    @Test
    public void narrowButtonsKeepTheLabelClear()
    {
        assertEquals(4, visibleParts(settings(7), 16, 90));
    }

    private static LogoutConfig settings(int mask)
    {
        return new LogoutConfig()
        {
            public boolean ticks() { return (mask & 1) != 0; }
            public boolean seconds() { return (mask & 2) != 0; }
            public boolean bar() { return (mask & 4) != 0; }
        };
    }

    private static int visibleParts(LogoutConfig config, int ticks, int width)
    {
        Rectangle button = new Rectangle(10, 10, width, 36);
        BufferedImage image = new BufferedImage(width + 20, 56, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try
        {
            LogoutOverlay.paint(graphics, button, ticks, config);
        }
        finally
        {
            graphics.dispose();
        }

        int parts = 0;
        for (int y = 0; y < image.getHeight(); y++)
        {
            for (int x = 0; x < image.getWidth(); x++)
            {
                if (image.getRGB(x, y) == 0)
                {
                    continue;
                }
                assertTrue(button.contains(x, y));
                if (y >= 40)
                {
                    parts |= 4;
                }
                else
                {
                    assertTrue(Math.abs(x - button.getCenterX()) >= 38);
                    parts |= x < button.getCenterX() ? 1 : 2;
                }
            }
        }
        return parts;
    }
}
