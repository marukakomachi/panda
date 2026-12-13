package jp.maruka.komachi.game.calc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import jp.maruka.komachi.db.data.LocationInfo;
import jp.maruka.komachi.db.data.PlayerInfo;
import jp.maruka.komachi.game.data.BowlliardInfo;

public class BowlliardScoreAnalyzerTest {

    private BowlliardInfo info;
    private BowlliardScoreAnalyzer analyzer;

    @Before
    public void setUp() {
        info = new BowlliardInfo();
        PlayerInfo p = new PlayerInfo();
        p.setId(1L);
        p.setName("Alice");
        p.setPlusWin(0);
        LocationInfo loc = new LocationInfo();
        loc.setId(1L);
        loc.setName("Hall");
        info.setPlayerInfo_A(p);
        info.setLocationInfo(loc);

        analyzer = new BowlliardScoreAnalyzer();
    }

    @Test
    public void perfectGameScoresThreeHundred() {
        for (int i = 0; i < 12; i++) {
            info.setBonus();
        }
        assertTrue(info.isGameSet());
        assertEquals(Integer.valueOf(300), info.getTotalPoint_A());
        assertEquals("300", info.getScore(9));

        analyzer.setScoreInfo(info);
        analyzer.analyze();
        assertEquals("12", analyzer.getStrikeCount());
        assertEquals("0", analyzer.getSpareCount());
        assertEquals("120", analyzer.getHighRun());
        assertEquals("120", analyzer.getShootCount());
        assertEquals("1", analyzer.getMissCount());
    }

    @Test
    public void allSparesWithFiveScoresOneFifty() {
        for (int frame = 0; frame < 10; frame++) {
            info.setScore(5);
            info.setBonus();
        }
        info.setScore(5);

        assertTrue(info.isGameSet());
        assertEquals(Integer.valueOf(150), info.getTotalPoint_A());
        assertEquals("150", info.getScore(9));

        analyzer.setScoreInfo(info);
        analyzer.analyze();
        assertEquals("0", analyzer.getStrikeCount());
        assertEquals("10", analyzer.getSpareCount());
        assertEquals("105", analyzer.getShootCount());
        assertEquals("11", analyzer.getMissCount());
    }

    @Test
    public void openFramesCalculateShootRateAndHighRun() {
        for (int frame = 0; frame < 10; frame++) {
            info.setScore(4);
            info.setScore(3);
        }
        assertTrue(info.isGameSet());
        assertEquals(Integer.valueOf(70), info.getTotalPoint_A());

        analyzer.setScoreInfo(info);
        analyzer.analyze();
        assertEquals("70", analyzer.getShootCount());
        assertEquals("20", analyzer.getMissCount());
        assertEquals("90", analyzer.getTotalShoot());
        assertEquals("77.800", analyzer.getShootRate());
        assertEquals("4", analyzer.getHighRun());
    }

    @Test
    public void gutterFormattingAndUndoAcrossFinishedTenthFrame() {
        info.setScore(0);
        info.setScore(0);
        assertEquals("G", info.getScore1st(0));
        assertEquals("-", info.getScore2nd(0));

        info.undo();
        assertEquals("", info.getScore2nd(0));
        info.undo();
        assertEquals("", info.getScore1st(0));

        for (int i = 0; i < 12; i++) {
            info.setBonus();
        }
        assertTrue(info.isGameSet());
        assertEquals(Integer.valueOf(300), info.getTotalPoint_A());

        info.undo();
        assertFalse(info.isGameSet());
        assertEquals("", info.getScore(9));
        info.setBonus();
        assertTrue(info.isGameSet());
        assertEquals(Integer.valueOf(300), info.getTotalPoint_A());
    }
}
