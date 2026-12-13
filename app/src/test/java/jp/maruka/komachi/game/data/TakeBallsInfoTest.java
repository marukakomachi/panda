package jp.maruka.komachi.game.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import jp.maruka.komachi.db.data.LocationInfo;
import jp.maruka.komachi.db.data.PlayerInfo;

public class TakeBallsInfoTest {

    private TakeBallsInfo info;

    private static PlayerInfo makePlayer(long id, String name, int plusWin) {
        PlayerInfo p = new PlayerInfo();
        p.setId(id);
        p.setName(name);
        p.setPlusWin(plusWin);
        return p;
    }

    @Before
    public void setUp() {
        info = new TakeBallsInfo(2);
        info.setGameKind("1-Pocket");
        info.setPlayerInfo_A(makePlayer(1L, "Alice", 0));
        info.setPlayerInfo_B(makePlayer(2L, "Bob", 0));
        LocationInfo loc = new LocationInfo();
        loc.setId(1L);
        loc.setName("Shop1");
        info.setLocationInfo(loc);
    }

    @Test
    public void ballsAndFoulsAdvanceSetsAndGameGotReturnsStatus() {
        info.setBallToA();
        info.setBallToA();
        info.setFoulToA();
        assertEquals(Integer.valueOf(1), info.getBallCount_A());

        // Complete rack 0 for A (7 more balls -> total 8)
        for (int i = 0; i < 7; i++) {
            info.setBallToA();
        }
        assertTrue(info.gameGotA(0));
        assertFalse(info.gameGotB(0));
        assertEquals(Integer.valueOf(1), info.getSetCount_A());
        assertEquals(Integer.valueOf(0), info.getBallCount_A());

        // Complete rack 1 for B (8 balls)
        for (int i = 0; i < 8; i++) {
            info.setBallToB();
        }
        assertTrue(info.gameGotB(1));
        assertEquals(Integer.valueOf(1), info.getSetCount_B());
        assertFalse(info.isGameSet());
    }

    @Test
    public void undoWorksMidRackAcrossCompletedRackAndWithRaceToOne() {
        info.undo(); // Safe no-op when empty
        assertEquals(Integer.valueOf(0), info.getBallCount_A());

        // Mid-rack undo
        info.setBallToA();
        info.setBallToB();
        assertEquals(Integer.valueOf(1), info.getBallCount_B());
        info.undo();
        assertEquals(Integer.valueOf(0), info.getBallCount_B());

        // Complete rack 0 for A and undo 8th ball
        for (int i = 0; i < 7; i++) {
            info.setBallToA();
        }
        assertEquals(Integer.valueOf(1), info.getSetCount_A());
        info.undo();
        assertEquals(Integer.valueOf(0), info.getSetCount_A());
        assertEquals(Integer.valueOf(7), info.getBallCount_A());

        // Race to 1 edge case: win match, undo winning ball without ArrayIndexOutOfBounds
        TakeBallsInfo singleRack = new TakeBallsInfo(1);
        singleRack.setPlayerInfo_A(makePlayer(1L, "Alice", 0));
        singleRack.setPlayerInfo_B(makePlayer(2L, "Bob", 0));
        for (int i = 0; i < 8; i++) {
            singleRack.setBallToA();
        }
        assertTrue(singleRack.winsA());
        assertTrue(singleRack.isGameSet());
        singleRack.undo();
        assertFalse(singleRack.winsA());
        assertEquals(Integer.valueOf(7), singleRack.getBallCount_A());
    }

    @Test
    public void plusWinHandicapEndsGameCorrectly() {
        info.getPlayerInfo_B().setPlusWin(1);
        for (int i = 0; i < 8; i++) {
            info.setBallToB();
        }
        assertTrue(info.winsB());
        assertFalse(info.winsA());
        assertTrue(info.isGameSet());
    }
}
