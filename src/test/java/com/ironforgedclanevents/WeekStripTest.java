package com.ironforgedclanevents;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.awt.Color;

import static org.junit.Assert.assertEquals;

/** Which day each event's dot lands on in the seven-day strip. */
public class WeekStripTest
{
    private static ClanEvent at(String name, LocalDate localDay)
    {
        // Noon local, stored as UTC like the API.
        LocalDateTime utc = localDay.atTime(12, 0).atZone(ZoneId.systemDefault())
            .withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        ClanEvent e = new ClanEvent();
        e.setName(name);
        e.setDateTime(utc);
        e.setEndDateTime(utc.plusHours(1));
        return e;
    }

    @Test
    public void oneDotPerEventOnItsDaySkippingWeeklySpotlightsAndOtherWeeks()
    {
        LocalDate first = LocalDate.of(2026, 12, 18);
        List<List<Color>> dots = WeekStrip.dotsByDay(Arrays.asList(
            at("Barrows", first),
            at("Raids", first),
            at("Karambwan Fishing", first.plusDays(2)),
            at("SOTW - Woodcutting", first.plusDays(2)),
            at("Too late", first.plusDays(7)),
            at("Yesterday", first.minusDays(1))), first);

        assertEquals(7, dots.size());
        assertEquals(2, dots.get(0).size());
        assertEquals(EventCategory.SKILLING.color, dots.get(2).get(0));
        assertEquals(1, dots.get(2).size());
        assertEquals(0, dots.get(6).size());
    }
}
