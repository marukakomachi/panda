package jp.maruka.komachi.game.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import jp.maruka.komachi.db.data.LocationInfo;
import jp.maruka.komachi.db.data.PlayerInfo;

public class SetMatchInfoTest {

    private SetMatchInfo info;

    private static PlayerInfo makePlayer(long id, String name, int plusWin) {
        PlayerInfo p = new PlayerInfo();
        p.setId(id);
        p.setName(name);
        p.setPlusWin(plusWin);
        return p;
    }

    @Before
    public void setUp() {
        info = new SetMatchInfo(5);
        info.setGameKind("9-Ball");
        info.setPlayerInfo_A(makePlayer(1L, "Alice", 0));
        info.setPlayerInfo_B(makePlayer(2L, "Bob", 0));
        LocationInfo loc = new LocationInfo();
        loc.setId(1L);
        loc.setName("Shop1");
        info.setLocationInfo(loc);
        info.setStartDate("2026/12/13 09:00");
        info.setEndDate("2026/12/13 09:30");
    }

    @Test
    public void rackCountsWinFlagsAndUndo() {
        info.undo(); // No-op when empty
        assertEquals(Integer.valueOf(0), info.getSetCount_A());

        info.setCountToA();
        info.setCountToB();
        info.setCountToA();

        assertTrue(info.gameGotA(0));
        assertTrue(info.gameGotB(1));
        assertTrue(info.gameGotA(2));
        assertFalse(info.gameGotB(0));
        assertEquals(Integer.valueOf(2), info.getSetCount_A());
        assertEquals(Integer.valueOf(1), info.getSetCount_B());
        assertFalse(info.isGameSet());

        info.undo();
        assertFalse(info.gameGotA(2));
        assertEquals(Integer.valueOf(1), info.getSetCount_A());
    }

    @Test
    public void plusWinHandicapTriggersWinEarlyAndFormatsMessage() {
        info.getPlayerInfo_A().setPlusWin(2);
        info.setCountToA();
        info.setCountToA();
        info.setCountToB();
        assertFalse(info.winsA());

        info.setCountToA();
        assertTrue(info.winsA());
        assertFalse(info.winsB());
        assertTrue(info.isGameSet());

        String msg = info.toMessageText();
        assertTrue(msg.contains("9-Ball"));
        assertTrue(msg.contains("Race to 5"));
        assertTrue(msg.contains("Alice W(+2)-1 Bob"));
        assertTrue(msg.contains("at Shop1"));
    }
}
