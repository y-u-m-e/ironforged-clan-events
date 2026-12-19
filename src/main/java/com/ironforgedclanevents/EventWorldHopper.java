package com.ironforgedclanevents;

import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.WorldService;
import net.runelite.client.util.WorldUtil;
import net.runelite.http.api.worlds.World;
import net.runelite.http.api.worlds.WorldResult;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * "Hop to W525" from an event: the world named in its location or description, hopped the way
 * RuneLite's World Hopper does it (open the world switcher, then hop on the next tick). Only ever
 * runs when the player presses the button.
 */
@Singleton
class EventWorldHopper
{
    /** "W525", "w 484", "World 330": three-digit OSRS worlds. */
    private static final Pattern WORLD = Pattern.compile("(?i)\\b(?:w|world)\\s?(\\d{3})\\b");
    private static final int MAX_SWITCHER_ATTEMPTS = 3;

    private final Client client;
    private final ClientThread clientThread;
    private final WorldService worldService;

    /** Client thread only. */
    private net.runelite.api.World target;
    private int attempts;

    @Inject
    EventWorldHopper(Client client, ClientThread clientThread, WorldService worldService)
    {
        this.client = client;
        this.clientThread = clientThread;
        this.worldService = worldService;
    }

    /** The world an event names, location first, or 0 when it names none. */
    static int worldOf(ClanEvent event)
    {
        int w = firstWorld(event.getLocation());
        return w != 0 ? w : firstWorld(event.getDescription());
    }

    private static int firstWorld(String text)
    {
        if (text == null)
        {
            return 0;
        }
        Matcher m = WORLD.matcher(text);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    /** From the EDT: queue a hop to {@code worldId}. Unknown worlds and the current one are ignored. */
    void hopTo(int worldId)
    {
        clientThread.invoke(() ->
        {
            WorldResult worlds = worldService.getWorlds();
            World world = worlds == null ? null : worlds.findWorld(worldId);
            if (world == null || client.getWorld() == worldId)
            {
                return;
            }
            net.runelite.api.World rsWorld = client.createWorld();
            rsWorld.setActivity(world.getActivity());
            rsWorld.setAddress(world.getAddress());
            rsWorld.setId(world.getId());
            rsWorld.setPlayerCount(world.getPlayers());
            rsWorld.setLocation(world.getRegion().getId());
            rsWorld.setTypes(WorldUtil.toWorldTypes(world.getTypes()));
            if (client.getGameState() == GameState.LOGIN_SCREEN)
            {
                client.changeWorld(rsWorld);
                return;
            }
            target = rsWorld;
            attempts = 0;
        });
    }

    /** Client thread, every tick: open the switcher, then hop once it is showing. */
    void onGameTick()
    {
        if (target == null)
        {
            return;
        }
        if (client.getWidget(InterfaceID.Worldswitcher.BUTTONS) == null)
        {
            client.openWorldHopper();
            if (++attempts >= MAX_SWITCHER_ATTEMPTS)
            {
                target = null;
            }
        }
        else
        {
            client.hopToWorld(target);
            target = null;
        }
    }

    /** The game refuses to hop mid-action ("Please finish what you're doing..."): drop the request. */
    void onChatMessage(ChatMessage event)
    {
        if (event.getType() == ChatMessageType.GAMEMESSAGE
            && event.getMessage().startsWith("Please finish what you're doing before using the World Switcher"))
        {
            target = null;
        }
    }
}
