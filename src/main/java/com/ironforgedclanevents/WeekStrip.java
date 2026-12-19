package com.ironforgedclanevents;

import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The next seven days across the top of the Events tab: weekday, date and one dot per event in its
 * type colour. Clicking a day shows only that day in the list; clicking it again shows everything. A month grid would not fit the 225 px sidebar.
 */
final class WeekStrip extends JComponent
{
    static final int DAYS = 7;
    private static final int HEIGHT = 44;
    private static final int MAX_DOTS = 4;
    private static final Color TODAY = new Color(232, 140, 36);

    private final Consumer<LocalDate> onDayClicked;
    private LocalDate first = LocalDate.now();
    private List<List<Color>> dots = new ArrayList<>();
    private LocalDate selected;

    WeekStrip(Consumer<LocalDate> onDayClicked)
    {
        this.onDayClicked = onDayClicked;
        setOpaque(false);
        setPreferredSize(new Dimension(1, HEIGHT));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Click a day to show only that day");
        addMouseListener(new MouseAdapter()
        {
            @Override
            public void mousePressed(MouseEvent e)
            {
                // Press, not click: a click is dropped when the mouse moves between press and
                // release, which happens constantly when clicking quickly between days.
                if (!javax.swing.SwingUtilities.isLeftMouseButton(e))
                {
                    return;
                }
                int day = e.getX() * DAYS / Math.max(1, getWidth());
                onDayClicked.accept(first.plusDays(Math.max(0, Math.min(DAYS - 1, day))));
            }
        });
    }

    /** EDT. Outline {@code day} now, before the list rebuild catches up. */
    void select(LocalDate day)
    {
        selected = day;
        repaint();
    }

    /** EDT. Dot colours per day from {@code first} (one inner list per day), and the picked day or null. */
    void setDays(LocalDate first, List<List<Color>> dots, LocalDate selected)
    {
        this.first = first;
        this.dots = dots;
        this.selected = selected;
        repaint();
    }

    /** One list of event colours per day, {@link #DAYS} days from {@code first} (local dates). */
    static List<List<Color>> dotsByDay(List<ClanEvent> events, LocalDate first)
    {
        List<List<Color>> out = new ArrayList<>();
        for (int i = 0; i < DAYS; i++)
        {
            out.add(new ArrayList<>());
        }
        for (ClanEvent e : events)
        {
            // Week-long spotlights would sit on every day and say nothing.
            if (e.getLocalDate() == null || e.isWeeklySpotlight())
            {
                continue;
            }
            long index = e.getLocalDate().toEpochDay() - first.toEpochDay();
            if (index >= 0 && index < DAYS)
            {
                out.get((int) index).add(EventCategory.of(e.getName()).color);
            }
        }
        return out;
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        try
        {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cell = getWidth() / DAYS;
            g2.setFont(FontManager.getRunescapeSmallFont());
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < DAYS; i++)
            {
                LocalDate day = first.plusDays(i);
                int x = i * cell;
                boolean today = day.equals(LocalDate.now());
                g2.setColor(today ? ColorScheme.DARKER_GRAY_HOVER_COLOR : ColorScheme.DARKER_GRAY_COLOR);
                g2.fillRect(x + 1, 0, cell - 2, HEIGHT - 2);
                if (day.equals(selected))
                {
                    g2.setColor(TODAY);
                    g2.drawRect(x + 1, 0, cell - 3, HEIGHT - 3);
                }

                String name = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).substring(0, 2);
                String date = String.valueOf(day.getDayOfMonth());
                g2.setColor(today ? TODAY : ColorScheme.LIGHT_GRAY_COLOR);
                g2.drawString(name, x + (cell - fm.stringWidth(name)) / 2, 12);
                g2.drawString(date, x + (cell - fm.stringWidth(date)) / 2, 24);

                List<Color> colors = i < dots.size() ? dots.get(i) : new ArrayList<>();
                int shown = Math.min(MAX_DOTS, colors.size());
                int dotsWidth = shown * 5 - 1;
                for (int d = 0; d < shown; d++)
                {
                    g2.setColor(colors.get(d));
                    g2.fillOval(x + (cell - dotsWidth) / 2 + d * 5, 31, 4, 4);
                }
            }
        }
        finally
        {
            g2.dispose();
        }
    }
}
