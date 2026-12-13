package jp.maruka.komachi.game.calc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import jp.maruka.komachi.db.data.PlayerInfo;
import jp.maruka.komachi.game.data.StraightInfo;

public class StraightScoreAnalyzerTest {

    private StraightInfo info;
    private StraightScoreAnalyzer analyzer;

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
        info = new StraightInfo(20);
        info.setPlayerInfo_A(makePlayer(1L, "Alice", 50));
        info.setPlayerInfo_B(makePlayer(2L, "Bob", 50));
        analyzer = new StraightScoreAnalyzer(info);
    }

    @Test
    public void firstBreakFlagAndAverageHighRunSafety() {
        assertTrue(analyzer.isFirstBreak());

        // Turn A, inning 0: pocket 5
        for (int i = 0; i < 5; i++) {
            info.setPocket();
        }
        assertFalse(analyzer.isFirstBreak());

        // Turn B, inning 0: safety + foul (-1)
        info.shiftPlayer();
        info.setSafety();
        info.setFoul();
        assertEquals(Integer.valueOf(-1), info.getTotalPoint_B());

        // Turn A, inning 1: illegal break (-2) then pocket 10
        info.shiftPlayer();
        assertEquals(1, analyzer.getInning());
        assertEquals(1, analyzer.getInningA());
        assertEquals(0, analyzer.getInningB());

        info.setIllegalBreak();
        assertTrue(info.isFoul());
        for (int i = 0; i < 10; i++) {
            info.setPocket();
        }

        assertEquals(Integer.valueOf(13), info.getTotalPoint_A());
        assertEquals("6.50", analyzer.getAverageA());
        assertEquals("-1.00", analyzer.getAverageB());
        assertEquals("8", analyzer.getHighrunA());
        assertEquals("0", analyzer.getHighrunB());
        assertEquals("0", analyzer.getSafetyCountA());
        assertEquals("1", analyzer.getSafetyCountB());
    }

    @Test
    public void rackCrossingUpdatesHistoryAndOnTableCount() {
        for (int i = 0; i < 15; i++) {
            info.setPocket();
        }
        assertEquals("+14 -1 ", info.getScoreHistory());
        assertEquals("14", info.getOnTableCount());
    }

    @Test
    public void threeConsecutiveZeroPocketFoulsTriggerThreeFoulWarning() {
        assertFalse(info.isThreeFoul());

        // Inning 0 A foul
        info.setFoul();
        info.shiftPlayer();
        info.shiftPlayer();

        // Inning 1 A foul
        info.setFoul();
        info.shiftPlayer();
        info.shiftPlayer();

        // Now A is in inning 2 after two consecutive zero-pocket fouls
        assertTrue(info.isThreeFoul());

        info.set3Foul();
        assertEquals(Integer.valueOf(-18), info.getTotalPoint_A());
    }

    @Test
    public void undoAndWinDetectionWorkCorrectly() {
        info.setPocket();
        info.setPocket();
        assertEquals(Integer.valueOf(2), info.getTotalPoint_A());
        info.undo();
        assertEquals(Integer.valueOf(1), info.getTotalPoint_A());

        for (int i = 0; i < 49; i++) {
            info.setPocket();
        }
        assertTrue(info.winsA());
        assertFalse(info.winsB());
        assertTrue(info.isGameSet());
    }
}
