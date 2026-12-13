package jp.maruka.komachi.game.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import jp.maruka.komachi.db.data.PlayerInfo;

public class CaromInfoTest {

    private CaromInfo info;

    private static PlayerInfo makePlayer(long id, String name, int goalPoint) {
        PlayerInfo p = new PlayerInfo();
        p.setId(id);
        p.setName(name);
        p.setGoalPoint(goalPoint);
        p.setPlusWin(0);
        return p;
    }

    @Before
    public void setUp() {
        info = new CaromInfo(3);
        info.setPlayerInfo_A(makePlayer(1L, "Alice", 5));
        info.setPlayerInfo_B(makePlayer(2L, "Bob", 5));
    }

    @Test
    public void scoringAverageHighRunAndUndoAcrossTurns() {
        assertTrue(info.isTurn_A());
        assertEquals(0, info.getInning(CaromInfo.INDEX_A));
        assertEquals(-1, info.getInning(CaromInfo.INDEX_B));
        assertEquals("-", info.getAverage(CaromInfo.INDEX_B));

        // Inning 0 A: 2 points
        info.setBall();
        info.setBall();
        assertEquals("2", info.getInningPoint(CaromInfo.INDEX_A, 0));

        // Inning 0 B: 1 point
        info.shiftPlayer();
        assertFalse(info.isTurn_A());
        info.setBall();

        // Inning 1 A: 0 points -> 2 / 2 = 1.000
        info.shiftPlayer();
        assertEquals("1.000", info.getAverage(CaromInfo.INDEX_A));
        assertEquals("1.000", info.getAverage(CaromInfo.INDEX_B));

        // Undo from A's 0-point inning 1 moves back to B's inning 0
        info.undo();
        assertFalse(info.isTurn_A());
        assertEquals(0, info.getInningNo().intValue());

        // Return to inning 2 with 0 points in inning 1 and 2 for A -> 2 / 3 = 0.667 (HALF_UP)
        info.shiftPlayer();
        info.shiftPlayer();
        info.shiftPlayer();
        assertEquals(2, info.getInning(CaromInfo.INDEX_A));
        assertEquals("0.667", info.getAverage(CaromInfo.INDEX_A));
        assertEquals("2", info.getHighRun(CaromInfo.INDEX_A));
    }

    @Test
    public void gameEndsByGoalPointOrMaxInning() {
        for (int i = 0; i < 5; i++) {
            info.setBall();
        }
        assertTrue(info.winsA());
        assertFalse(info.winsB());
        assertTrue(info.isGameSet());

        CaromInfo maxInningGame = new CaromInfo(1);
        maxInningGame.setPlayerInfo_A(makePlayer(1L, "Alice", 10));
        maxInningGame.setPlayerInfo_B(makePlayer(2L, "Bob", 10));
        maxInningGame.shiftPlayer(); // B inning 0
        maxInningGame.shiftPlayer(); // inning advances to 1 == maxInning
        assertTrue(maxInningGame.isGameSet());
        assertFalse(maxInningGame.winsA());
        assertFalse(maxInningGame.winsB());
    }
}
