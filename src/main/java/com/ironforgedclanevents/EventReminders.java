package com.ironforgedclanevents;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Events the player marked "I'm interested" and the reminders for them. Interest is stored in
 * config as one event key per line; nothing leaves the client.
 */
final class EventReminders
{
    /** Hidden config key holding the interested event keys. */
    static final String CONFIG_KEY = "interestedEvents";

    /** How long after its moment a reminder may still fire, so a late tick is not lost but a stale one is dropped. */
    private static final Duration GRACE = Duration.ofMinutes(2);

    private EventReminders()
    {
    }

    /** Stable identity for an event: name plus UTC start, both as the API sent them. */
    static String key(ClanEvent event)
    {
        return event.getName() + "|" + event.getDateTime();
    }

    static Set<String> parse(String raw)
    {
        Set<String> out = new LinkedHashSet<>();
        if (raw != null)
        {
            for (String line : raw.split("\n"))
            {
                if (!line.trim().isEmpty())
                {
                    out.add(line.trim());
                }
            }
        }
        return out;
    }

    /**
     * Toggles {@code event} in {@code raw}, dropping keys of events that are over or no longer listed.
     */
    static String toggle(String raw, ClanEvent event, List<ClanEvent> listed)
    {
        Set<String> live = new LinkedHashSet<>();
        for (ClanEvent e : listed)
        {
            if (!e.isPast())
            {
                live.add(key(e));
            }
        }
        Set<String> keys = parse(raw);
        keys.retainAll(live);
        String k = key(event);
        if (!keys.remove(k))
        {
            keys.add(k);
        }
        return String.join("\n", keys);
    }

    /**
     * Reminder messages due at {@code nowUtc}. Each event and edge fires once: its id is added to
     * {@code fired}. A negative offset turns that edge off.
     */
    static List<String> due(List<ClanEvent> events, Set<String> interested, int minutesBeforeStart,
        int minutesBeforeEnd, LocalDateTime nowUtc, Set<String> fired)
    {
        List<String> out = new ArrayList<>();
        for (ClanEvent e : events)
        {
            String k = key(e);
            if (e.getDateTime() == null || !interested.contains(k))
            {
                continue;
            }
            String name = e.getName() == null || e.getName().isEmpty() ? "Clan event" : e.getName();
            if (minutesBeforeStart >= 0 && fire(e.getDateTime(), minutesBeforeStart, nowUtc, fired, k + "|start"))
            {
                out.add(minutesBeforeStart == 0 ? name + " is starting now"
                    : name + " starts in " + minutesBeforeStart + " min");
            }
            LocalDateTime end = e.getEffectiveEndDateTime();
            if (minutesBeforeEnd >= 0 && end != null && fire(end, minutesBeforeEnd, nowUtc, fired, k + "|end"))
            {
                out.add(minutesBeforeEnd == 0 ? name + " has ended"
                    : name + " ends in " + minutesBeforeEnd + " min");
            }
        }
        return out;
    }

    private static boolean fire(LocalDateTime moment, int minutesBefore, LocalDateTime now, Set<String> fired, String id)
    {
        LocalDateTime at = moment.minusMinutes(minutesBefore);
        return !now.isBefore(at) && now.isBefore(at.plus(GRACE)) && fired.add(id);
    }
}
