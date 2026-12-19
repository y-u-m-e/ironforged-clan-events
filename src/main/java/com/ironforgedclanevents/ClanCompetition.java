package com.ironforgedclanevents;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import net.runelite.client.util.Text;

/**
 * One running (or just finished) Boss/Skill of the Day/Week competition from {@code GET /plugins/competitions}: the
 * clan's WOM competition with everyone ranked by gain. Gson fills the fields.
 */
@Data
public class ClanCompetition
{
    private static final String WOM_PAGE = "https://wiseoldman.net/competitions/";

    private int id;
    private String title;
    private String metric;
    private String startsAt;
    private String endsAt;
    /** True for the last finished competition of its kind (final standings). */
    private boolean ended;
    private List<Standing> standings = new ArrayList<>();

    @Data
    public static class Standing
    {
        private String rsn;
        private long gained;
    }

    /** Wrapper for the route's JSON body. */
    @Data
    static class Payload
    {
        private boolean disabled;
        private List<ClanCompetition> competitions = new ArrayList<>();
    }

    String womUrl()
    {
        return WOM_PAGE + id;
    }

    /** Players who gained anything, in rank order (the route sorts by gain). */
    List<Standing> placed()
    {
        List<Standing> out = new ArrayList<>();
        if (standings != null)
        {
            for (Standing s : standings)
            {
                if (s != null && s.getRsn() != null && s.getGained() > 0)
                {
                    out.add(s);
                }
            }
        }
        return out;
    }

    /** 1-based rank of {@code playerName} among placed players, or 0 when unplaced or unknown. */
    int rankOf(String playerName)
    {
        if (playerName == null || playerName.isEmpty())
        {
            return 0;
        }
        String me = Text.standardize(playerName);
        List<Standing> placed = placed();
        for (int i = 0; i < placed.size(); i++)
        {
            if (me.equals(Text.standardize(placed.get(i).getRsn())))
            {
                return i + 1;
            }
        }
        return 0;
    }

    /** UTC end, or null when the API sent none or an unreadable one. */
    LocalDateTime endUtc()
    {
        try
        {
            return endsAt == null ? null : LocalDateTime.ofInstant(Instant.parse(endsAt), ZoneOffset.UTC);
        }
        catch (RuntimeException e)
        {
            return null;
        }
    }
}
