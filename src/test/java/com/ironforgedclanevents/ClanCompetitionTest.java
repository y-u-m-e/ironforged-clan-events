package com.ironforgedclanevents;

import com.google.gson.Gson;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Parsing GET /plugins/competitions and finding the player's place. */
public class ClanCompetitionTest
{
    private static final String BODY = "{\"competitions\":[{\"id\":169835,\"title\":\"BOTD TzKal-Zuk\","
        + "\"metric\":\"tzkal_zuk\",\"ended\":true,\"startsAt\":\"2026-12-18T01:00:00.000Z\",\"endsAt\":\"2026-12-19T01:00:00.000Z\","
        + "\"standings\":[{\"rsn\":\"Lt Potato\",\"gained\":2},{\"rsn\":\"Iron Me\",\"gained\":1},"
        + "{\"rsn\":\"Slow Rex\",\"gained\":0}]}],\"cache\":\"live\"}";

    @Test
    public void parsesAndRanksOnlyPlayersWhoGained()
    {
        ClanCompetition.Payload payload = new Gson().fromJson(BODY, ClanCompetition.Payload.class);
        ClanCompetition c = payload.getCompetitions().get(0);

        assertEquals("https://wiseoldman.net/competitions/169835", c.womUrl());
        assertEquals(2, c.placed().size());
        assertEquals(2, c.rankOf("iron me"));
        assertEquals(0, c.rankOf("Slow Rex"));
        assertEquals(0, c.rankOf(null));
        assertNotNull(c.endUtc());
        assertTrue(c.isEnded());
    }

    @Test
    public void disabledPayloadHasNoCompetitions()
    {
        ClanCompetition.Payload payload = new Gson().fromJson("{\"disabled\":true}", ClanCompetition.Payload.class);
        assertTrue(payload.isDisabled());
        assertTrue(payload.getCompetitions().isEmpty());
    }
}
