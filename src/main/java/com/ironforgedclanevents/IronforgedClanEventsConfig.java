package com.ironforgedclanevents;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;

import java.awt.Color;

/**
 * Plugin settings. Every option that contacts the API sits in the Iron Forged API section.
 */
@ConfigGroup(IronforgedClanEventsConfig.CONFIG_GROUP)
public interface IronforgedClanEventsConfig extends Config
{
    String CONFIG_GROUP = "ironforgedclanevents";

    @ConfigSection(
        name = "Iron Forged API",
        description = "Everything that contacts api.ironforged.gg. All off by default",
        position = 0
    )
    String apiSection = "apiSection";

    @ConfigSection(
        name = "Panel",
        description = "Configure panel settings",
        position = 1
    )
    String panelSection = "panelSection";

    @ConfigSection(
        name = "Overlays",
        description = "Boxes drawn on the game screen",
        position = 2
    )
    String overlaySection = "overlaySection";

    @ConfigSection(
        name = "Teams",
        description = "Colored team badges in chat and the friends and clan lists",
        position = 3
    )
    String teamsSection = "teamsSection";

    @ConfigSection(
        name = "Reminders",
        description = "Notifications for events you mark I'm interested (open an event in the panel)",
        position = 4
    )
    String remindersSection = "remindersSection";

    // ========== Iron Forged API ==========

    @ConfigItem(
        keyName = "enableEventsFeed",
        name = "Load clan events",
        description = "Fetch the Iron Forged events calendar from api.ironforged.gg over the internet",
        warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
        section = apiSection,
        position = 0
    )
    default boolean enableEventsFeed()
    {
        return false;
    }

    @ConfigItem(
        keyName = "refreshInterval",
        name = "Refresh Interval (min)",
        description = "How often to refresh event data (in minutes)",
        section = apiSection,
        position = 1
    )
    @Range(min = 5, max = 60)
    default int refreshInterval()
    {
        return 15;
    }

    @ConfigItem(
        keyName = "enableTeamRosterSync",
        name = "Sync team roster",
        description = "Fetch team names, colors and members from api.ironforged.gg. Needs the Seasonal Event ID. Overwrites local edits in the Seasonal tab when it runs",
        warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
        section = apiSection,
        position = 2
    )
    default boolean enableTeamRosterSync()
    {
        return false;
    }

    @ConfigItem(
        keyName = "seasonalEventId",
        name = "Seasonal Event ID",
        description = "The event id staff announce for this season. Team roster sync only returns teams for the current id",
        section = apiSection,
        position = 3
    )
    default String seasonalEventId()
    {
        return "";
    }

    @ConfigItem(
        keyName = "seasonalCatalogRefreshInterval",
        name = "Roster refresh (min)",
        description = "How often to re-fetch the team roster",
        section = apiSection,
        position = 4
    )
    @Range(min = 15, max = 60)
    default int seasonalCatalogRefreshInterval()
    {
        return 15;
    }

    // ========== Overlays ==========

    @ConfigItem(
        keyName = "showSeasonalEventPassphrase",
        name = "Show event passphrase",
        description = "Draw the Seasonal Event Passphrase you enter below on the game screen (drag to reposition)",
        section = overlaySection,
        position = 4
    )
    default boolean showSeasonalEventPassphrase()
    {
        return false;
    }

    @ConfigItem(
        keyName = "seasonalEventPassphrase",
        name = "Seasonal Event Passphrase",
        description = "The passphrase staff announce for this season, shown on the passphrase overlay",
        section = overlaySection,
        position = 5
    )
    default String seasonalEventPassphrase()
    {
        return "";
    }

    @ConfigItem(
        keyName = "showSeasonalEventDateTime",
        name = "Show Date & Time",
        description = "Show the current local date and time beside the Seasonal Event Passphrase",
        section = overlaySection,
        position = 6
    )
    default boolean showSeasonalEventDateTime()
    {
        return false;
    }

    @ConfigItem(
        keyName = "seasonalEventPassphraseColor",
        name = "Passphrase Color",
        description = "Color of the Seasonal Event Passphrase text",
        section = overlaySection,
        position = 7
    )
    default Color seasonalEventPassphraseColor()
    {
        return new Color(232, 140, 36);
    }

    @ConfigItem(
        keyName = "seasonalEventDateTimeColor",
        name = "Date & Time Color",
        description = "Color of the date and time text",
        section = overlaySection,
        position = 8
    )
    default Color seasonalEventDateTimeColor()
    {
        return Color.WHITE;
    }

    // ========== Panel Settings ==========

    @ConfigItem(
        keyName = "showSidebarButton",
        name = "Show sidebar button",
        description = "Show the Ironforged icon in RuneLite's sidebar to open the side panel",
        section = panelSection,
        position = 0
    )
    default boolean showSidebarButton()
    {
        return true;
    }

    @ConfigItem(
        keyName = "showOverlay",
        name = "Show next event overlay",
        description = "Display the next event (and the live one) on the game screen. Needs Load clan events; drag to reposition",
        section = overlaySection,
        position = 0
    )
    default boolean showOverlay()
    {
        return true;
    }

    enum NextEventStyle
    {
        COMPACT("Compact"),
        VERBOSE("Verbose");

        private final String label;

        NextEventStyle(String label)
        {
            this.label = label;
        }

        @Override
        public String toString()
        {
            return label;
        }
    }

    @ConfigItem(
        keyName = "nextEventStyle",
        name = "Next event style",
        description = "Compact: one line per event. Verbose: title, name and countdown on separate lines",
        section = overlaySection,
        position = 1
    )
    default NextEventStyle nextEventStyle()
    {
        return NextEventStyle.VERBOSE;
    }

    @ConfigItem(
        keyName = "nextEventShowSpotlights",
        name = "Show boss/skill of the day/week",
        description = "Include Boss/Skill of the Day or Week (BOTD, BOTW, SOTW) and any event longer than a day on the next event overlay. Off keeps them out of the live slot",
        section = overlaySection,
        position = 2
    )
    default boolean nextEventShowSpotlights()
    {
        return true;
    }

    @ConfigItem(
        keyName = "nextEventShowInInstances",
        name = "Show in instances",
        description = "Show the next event overlay inside instances (raids, most bosses, your house). Turn off to hide it there",
        section = overlaySection,
        position = 3
    )
    default boolean nextEventShowInInstances()
    {
        return true;
    }

    @ConfigItem(
        keyName = "maxEventsShown",
        name = "Max Events Shown",
        description = "Maximum number of events to show in the panel (scroll for more)",
        section = panelSection,
        position = 1
    )
    @Range(min = 1, max = 50)
    default int maxEventsInPanel()
    {
        return 10;
    }

    @ConfigItem(
        keyName = "showPastEvents",
        name = "Show Past Events",
        description = "Include events that have already passed",
        section = panelSection,
        position = 2
    )
    default boolean showPastEvents()
    {
        return false;
    }

    @ConfigItem(
        keyName = "use24HourClock",
        name = "24-hour clock",
        description = "Show times as 18:00 instead of 6:00 PM, in the panel and the passphrase overlay's date and time",
        section = panelSection,
        position = 3
    )
    default boolean use24HourClock()
    {
        return false;
    }

    @ConfigItem(
        keyName = "showPastCompetitions",
        name = "Show past competitions",
        description = "List the last finished Boss/Skill of the Day/Week with final standings under the running ones",
        section = panelSection,
        position = 4
    )
    default boolean showPastCompetitions()
    {
        return true;
    }

    // ========== Teams ==========

    @ConfigItem(
        keyName = "enableTeamIcons",
        name = "Enable team icons",
        description = "Show colored team badges for rostered players (edit rosters in the Seasonal side-panel tab)",
        section = teamsSection,
        position = 0
    )
    default boolean enableTeamIcons()
    {
        return true;
    }

    @ConfigItem(
        keyName = "teamCount",
        name = "Number of teams",
        description = "How many teams to show in the Seasonal tab (1–10). Prefer editing from the Seasonal tab.",
        section = teamsSection,
        position = 1,
        hidden = true
    )
    @Range(min = 1, max = 10)
    default int teamCount()
    {
        return 2;
    }

    @ConfigItem(
        keyName = "friendsListTeamIcons",
        name = "Friends list icons",
        description = "Show team icons next to names on the friends list",
        section = teamsSection,
        position = 2
    )
    default boolean friendsListTeamIcons()
    {
        return true;
    }

    @ConfigItem(
        keyName = "clanListTeamIcons",
        name = "Clan member list icons",
        description = "Show team icons next to names in the clan and guest clan member lists",
        section = teamsSection,
        position = 3
    )
    default boolean clanListTeamIcons()
    {
        return true;
    }

    @ConfigItem(
        keyName = "broadcastTeamIcons",
        name = "Broadcast icons",
        description = "Also show team icons on collection log and drop broadcasts in clan chat",
        section = teamsSection,
        position = 4
    )
    default boolean broadcastTeamIcons()
    {
        return true;
    }

    // ========== Reminders ==========

    @ConfigItem(
        keyName = "reminderNotification",
        name = "Notification",
        description = "How to notify you about events you marked I'm interested",
        section = remindersSection,
        position = 0
    )
    default Notification reminderNotification()
    {
        return Notification.ON;
    }

    @ConfigItem(
        keyName = "remindBeforeStart",
        name = "Minutes before start",
        description = "Remind this many minutes before an interested event starts. 0 = when it starts, -1 = off",
        section = remindersSection,
        position = 1
    )
    @Range(min = -1, max = 120)
    default int remindBeforeStart()
    {
        return 10;
    }

    @ConfigItem(
        keyName = "remindBeforeEnd",
        name = "Minutes before end",
        description = "Remind this many minutes before an interested event ends. 0 = when it ends, -1 = off",
        section = remindersSection,
        position = 2
    )
    @Range(min = -1, max = 120)
    default int remindBeforeEnd()
    {
        return -1;
    }
}
