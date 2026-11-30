package com.InfernalFC.panels;

import com.InfernalFC.InfernalFCConfig;
import com.InfernalFC.models.EventData;
import com.InfernalFC.models.PointsData;
import com.google.gson.Gson;
import java.awt.Color;
import net.runelite.client.ui.ColorScheme;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Calendar;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import org.junit.Assert;
import org.junit.Test;

/** Builds the Home panel with sample data and paints it to a PNG (set env PREVIEW_OUT=path). */
public class HomePanelPreview
{
	private static EventData event(int month, int day, String name)
	{
		EventData e = new EventData();
		Calendar c = Calendar.getInstance();
		c.clear();
		c.set(2026, month, day);
		e.setDate(c.getTime());
		e.setName(name);
		return e;
	}

	@Test
	public void rendersHomePanel() throws Exception
	{
		System.setProperty("java.awt.headless", "true");
		Gson gson = new Gson();
		PointsData overall = gson.fromJson("{\"sum\":67533,\"member\":{\"username\":\"Afk Jasper\"}}", PointsData.class);
		PointsData kc = gson.fromJson("{\"sum\":48210,\"member\":{\"username\":\"Xray\"}}", PointsData.class);
		PointsData pets = gson.fromJson("{\"count\":\"41\",\"member\":{\"username\":\"Slay Amani\"}}", PointsData.class);
		EventData[] events = {
			event(Calendar.DECEMBER, 5, "Bingo night: Corrupted Gauntlet race"),
			event(Calendar.DECEMBER, 12, "Mass raids"),
			event(Calendar.DECEMBER, 19, "Christmas clan party at Falador"),
			event(Calendar.DECEMBER, 26, "PvM learner session"),
		};
		BufferedImage[] out = new BufferedImage[1];
		SwingUtilities.invokeAndWait(() ->
		{
			HomePanel panel = new HomePanel(new InfernalFCConfig() {}, null, null);
			panel.showData(overall, kc, pets, events);
			panel.setBackground(ColorScheme.DARK_GRAY_COLOR);
			panel.setSize(new Dimension(225, panel.getPreferredSize().height));
			panel.doLayout();
			layoutAll(panel);
			BufferedImage img = new BufferedImage(225, panel.getHeight(), BufferedImage.TYPE_INT_RGB);
			Graphics2D g = img.createGraphics();
			g.setColor(ColorScheme.DARKER_GRAY_COLOR);
			g.fillRect(0, 0, 225, panel.getHeight());
			panel.printAll(g);
			g.dispose();
			out[0] = img;
		});
		String path = System.getenv("PREVIEW_OUT");
		if (path != null)
		{
			ImageIO.write(out[0], "png", new File(path));
		}
		Assert.assertTrue(out[0].getHeight() > 100);
	}

	private static void layoutAll(java.awt.Container c)
	{
		c.doLayout();
		for (java.awt.Component k : c.getComponents())
		{
			if (k instanceof java.awt.Container)
			{
				layoutAll((java.awt.Container) k);
			}
		}
	}
}
