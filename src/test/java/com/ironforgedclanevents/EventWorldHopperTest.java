package com.ironforgedclanevents;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Which world an event names, from the way staff write it today. */
public class EventWorldHopperTest
{
    private static ClanEvent event(String location, String description)
    {
        ClanEvent e = new ClanEvent();
        e.setLocation(location);
        e.setDescription(description);
        return e;
    }

    @Test
    public void readsTheWorldFromLocationThenDescription()
    {
        assertEquals(525, EventWorldHopper.worldOf(event("W525", "Come raid some crypts! W525")));
        assertEquals(484, EventWorldHopper.worldOf(event("W484 - Ruins of Mokhaiotl", "")));
        assertEquals(484, EventWorldHopper.worldOf(event("GOTR", "We will meet up W484 :)")));
        assertEquals(330, EventWorldHopper.worldOf(event(null, "Meet on world 330")));
    }

    @Test
    public void noWorldWhenNoneIsNamed()
    {
        assertEquals(0, EventWorldHopper.worldOf(event("Botd", null)));
        assertEquals(0, EventWorldHopper.worldOf(event("Bingo", "https://discord.com/channels/1079974470187491349/1083")));
        assertEquals(0, EventWorldHopper.worldOf(event("W2", "Week 52")));
    }
}
