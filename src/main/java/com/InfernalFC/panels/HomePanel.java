package com.InfernalFC.panels;

import com.InfernalFC.InfernalFCConfig;
import com.InfernalFC.helpers.DataManager;
import com.InfernalFC.models.EventData;
import com.InfernalFC.models.PointsData;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ScheduledExecutorService;
import javax.inject.Inject;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.LinkBrowser;

/**
 * Home tab: links and a hello at the top, upcoming events in the middle (scrollable),
 * compact hiscore leaders at the bottom. Sized to the plugin panel width, no fixed height.
 */
@Slf4j
public class HomePanel extends JPanel {
    private static final int WIDTH = 225;
    private static final int EVENTS_MAX_HEIGHT = 240;

    private final DataManager dataManager;
    private final ScheduledExecutorService executor;
    private final String accent;

    private final JPanel eventsList = new JPanel();
    private final JPanel scoresPanel = new JPanel();
    private final JScrollPane eventsScroll;

    @Inject
    HomePanel(InfernalFCConfig config, DataManager dataManager, ScheduledExecutorService executor) {
        this.executor = executor;
        this.dataManager = dataManager;
        this.accent = toHex(ColorScheme.BRAND_ORANGE);

        setBackground(ColorScheme.DARK_GRAY_COLOR);
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        // Top: buttons and hello
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 0));
        buttons.setOpaque(false);
        buttons.add(createLinkButton("Website", "https://www.infernal-osrs.com"));
        buttons.add(createLinkButton("Discord", "https://discord.gg/infernal"));
        top.add(buttons);
        JLabel hello = new JLabel("Welcome to Infernal");
        hello.setFont(FontManager.getRunescapeSmallFont());
        hello.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        hello.setBorder(BorderFactory.createEmptyBorder(6, 2, 0, 0));
        hello.setAlignmentX(0f);
        buttons.setAlignmentX(0f);
        top.add(hello);
        add(top, BorderLayout.NORTH);

        // Middle: events
        eventsList.setLayout(new BoxLayout(eventsList, BoxLayout.Y_AXIS));
        eventsList.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        eventsList.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        eventsScroll = new JScrollPane(eventsList,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        eventsScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ColorScheme.DARK_GRAY_COLOR), "Events",
                0, 0, FontManager.getRunescapeSmallFont(), ColorScheme.BRAND_ORANGE));
        eventsScroll.setOpaque(false);
        eventsScroll.getViewport().setBackground(ColorScheme.DARKER_GRAY_COLOR);
        eventsScroll.getVerticalScrollBar().setUnitIncrement(12);
        add(eventsScroll, BorderLayout.CENTER);

        // Bottom: hiscores
        scoresPanel.setLayout(new BoxLayout(scoresPanel, BoxLayout.Y_AXIS));
        scoresPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
        scoresPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(ColorScheme.DARK_GRAY_COLOR), "Hiscores",
                        0, 0, FontManager.getRunescapeSmallFont(), ColorScheme.BRAND_ORANGE),
                BorderFactory.createEmptyBorder(2, 6, 4, 6)));
        add(scoresPanel, BorderLayout.SOUTH);
    }

    public void Load() {
        executor.execute(() -> {
            PointsData overall = dataManager.GetOverallPoints();
            PointsData kc = dataManager.GetKcPoints();
            PointsData pets = dataManager.GetPetPoints();
            EventData[] events = dataManager.GetEvents();
            SwingUtilities.invokeLater(() -> showData(overall, kc, pets, events));
        });
    }

    /** Fills the panel. Must run on the EDT. */
    void showData(PointsData overall, PointsData kc, PointsData pets, EventData[] events) {
        eventsList.removeAll();
        if (events.length == 0) {
            eventsList.add(textLabel("No upcoming events", ColorScheme.LIGHT_GRAY_COLOR));
        }
        SimpleDateFormat df = new SimpleDateFormat("EEE MMM d", Locale.ENGLISH);
        for (EventData event : events) {
            JLabel row = new JLabel("<html><body style='width:" + (WIDTH - 50) + "px'><font color='" + accent + "'>"
                    + df.format(event.getDate()) + "</font> " + escape(event.getName()) + "</body></html>");
            row.setFont(FontManager.getRunescapeSmallFont());
            row.setForeground(Color.WHITE);
            row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
            eventsList.add(row);
        }

        scoresPanel.removeAll();
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        scoresPanel.add(scoreRow("Points", overall.getMember().getUsername(), nf.format((long) overall.getSum())));
        scoresPanel.add(scoreRow("KC", kc.getMember().getUsername(), nf.format((long) kc.getSum())));
        scoresPanel.add(scoreRow("Pets", pets.getMember().getUsername(), String.valueOf(pets.getCount())));

        eventsScroll.setPreferredSize(new Dimension(WIDTH, Math.min(EVENTS_MAX_HEIGHT,
                eventsList.getPreferredSize().height + 24)));
        revalidate();
        repaint();
    }

    private JLabel scoreRow(String label, String name, String value) {
        JLabel row = new JLabel("<html><body style='width:" + (WIDTH - 40) + "px'><font color='" + accent + "'>"
                + label + ":</font> " + escape(name) + " " + escape(value) + "</body></html>");
        row.setFont(FontManager.getRunescapeSmallFont());
        row.setForeground(Color.WHITE);
        row.setBorder(BorderFactory.createEmptyBorder(1, 0, 1, 0));
        return row;
    }

    private JLabel textLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(FontManager.getRunescapeSmallFont());
        label.setForeground(color);
        return label;
    }

    private JButton createLinkButton(String name, String url) {
        final JButton button = new JButton(name);
        button.setFont(FontManager.getRunescapeSmallFont());
        button.setFocusable(false);
        button.setBackground(ColorScheme.DARK_GRAY_COLOR);
        button.setForeground(Color.WHITE);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ColorScheme.DARK_GRAY_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ColorScheme.DARK_GRAY_COLOR);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    LinkBrowser.browse(url);
                }
            }
        });
        return button;
    }

    private static String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
