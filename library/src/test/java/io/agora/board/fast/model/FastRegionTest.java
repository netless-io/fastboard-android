package io.agora.board.fast.model;

import static org.junit.Assert.assertEquals;

import com.google.gson.JsonParser;
import com.herewhite.sdk.domain.Region;
import org.junit.Test;

public class FastRegionTest {
    @Test public void euUsesEuropeanRegionForRoomAndReplay() {
        FastRoomOptions room = new FastRoomOptions("app", "uuid", "token", "uid", FastRegion.EU);
        assertEquals(Region.eu, room.getRoomParams().getRegion());
        assertEquals("eu", JsonParser.parseString(room.getRoomParams().toString())
                .getAsJsonObject().get("region").getAsString());

        FastReplayOptions replay = new FastReplayOptions("app", "uuid", "token");
        replay.setFastRegion(FastRegion.EU);
        assertEquals(Region.eu, replay.getPlayerConfiguration().getRegion());
        assertEquals("eu", JsonParser.parseString(replay.getPlayerConfiguration().toString())
                .getAsJsonObject().get("region").getAsString());
    }

    @SuppressWarnings("deprecation")
    @Test public void legacyLondonRegionRemainsAvailable() {
        assertEquals(4, FastRegion.GB_LON.ordinal());
        FastRoomOptions room = new FastRoomOptions("app", "uuid", "token", "uid", FastRegion.GB_LON);
        assertEquals(Region.gb_lon, room.getRoomParams().getRegion());
        assertEquals("gb-lon", JsonParser.parseString(room.getRoomParams().toString())
                .getAsJsonObject().get("region").getAsString());
    }
}
