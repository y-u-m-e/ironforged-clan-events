package com.ironforgedclanevents;

import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** When "I'm interested" reminders fire, and how interest is stored. */
public class EventRemindersTest
{
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 20, 18, 0);

    private static ClanEvent event(String name, LocalDateTime start)
    {
        ClanEvent e = new ClanEvent();
        e.setName(name);
        e.setDateTime(start);
        e.setEndDateTime(start.plusHours(1));
        return e;
    }

    private static Set<String> setOf(String key)
    {
        return new HashSet<>(Collections.singletonList(key));
    }

    @Test
    public void startReminderFiresOnceInsideItsWindow()
    {
        ClanEvent raid = event("Raids", START);
        List<ClanEvent> events = Collections.singletonList(raid);
        Set<String> interested = setOf(EventReminders.key(raid));
        Set<String> fired = new HashSet<>();

        assertTrue(EventReminders.due(events, interested, 10, -1, START.minusMinutes(11), fired).isEmpty());
        assertEquals(Collections.singletonList("Raids starts in 10 min"),
            EventReminders.due(events, interested, 10, -1, START.minusMinutes(10), fired));
        assertTrue(EventReminders.due(events, interested, 10, -1, START.minusMinutes(9), fired).isEmpty());
    }

    @Test
    public void staleRemindersAreDroppedAndUninterestedEventsIgnored()
    {
        ClanEvent raid = event("Raids", START);
        List<ClanEvent> events = Collections.singletonList(raid);
        Set<String> fired = new HashSet<>();

        // Client opened 5 minutes after the 10-minute mark: too late to be useful.
        assertTrue(EventReminders.due(events, setOf(EventReminders.key(raid)), 10, -1,
            START.minusMinutes(5), fired).isEmpty());
        assertTrue(EventReminders.due(events, new HashSet<>(), 0, 0, START, fired).isEmpty());
    }

    @Test
    public void endReminderAndZeroOffsets()
    {
        ClanEvent raid = event("Raids", START);
        List<ClanEvent> events = Collections.singletonList(raid);
        Set<String> interested = setOf(EventReminders.key(raid));
        Set<String> fired = new HashSet<>();

        assertEquals(Collections.singletonList("Raids is starting now"),
            EventReminders.due(events, interested, 0, 5, START, fired));
        assertEquals(Collections.singletonList("Raids ends in 5 min"),
            EventReminders.due(events, interested, 0, 5, START.plusMinutes(55), fired));
    }

    @Test
    public void toggleAddsRemovesAndPrunesEndedEvents()
    {
        LocalDateTime now = LocalDateTime.now(java.time.ZoneId.of("UTC"));
        ClanEvent soon = event("Soon", now.plusHours(2));
        ClanEvent ended = event("Ended", now.minusHours(5));
        List<ClanEvent> listed = Arrays.asList(soon, ended);
        String stale = EventReminders.key(ended);

        String on = EventReminders.toggle(stale, soon, listed);
        assertEquals(EventReminders.key(soon), on);
        assertEquals("", EventReminders.toggle(on, soon, listed));
    }
}
