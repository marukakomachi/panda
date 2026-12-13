package jp.maruka.komachi.game.calc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import jp.maruka.komachi.db.data.LocationInfo;
import jp.maruka.komachi.db.data.PlayerInfo;
import jp.maruka.komachi.game.data.Apa9Info;

public class ApaScoreAnalyzerTest {

    private Apa9Info info;
    private ApaScoreAnalyzer analyzer;

    private static PlayerInfo makePlayer(long id, String name, int skl, int goalPoint) {
        PlayerInfo p = new PlayerInfo();
        p.setId(id);
        p.setName(name);
        p.setSkl(skl);
        p.setGoalPoint(goalPoint);
        p.setPlusWin(0);
        return p;
    }

    @Before
    public void setUp() {
        info = new Apa9Info(40);
        info.setPlayerInfo_A(makePlayer(1L, "Alice", 5, 38));
        info.setPlayerInfo_B(makePlayer(2L, "Bob", 3, 25));
        LocationInfo loc = new LocationInfo();
        loc.setId(1L);
        loc.setName("Hall");
        info.setLocationInfo(loc);
        analyzer = new ApaScoreAnalyzer();
        analyzer.setCondition(info);
    }

    @Test
    public void goalPointsMatchOfficialSkillLevelTable() {
        int[] expectedGoals = { 14, 19, 25, 31, 38, 46, 55, 65, 75 };
        for (int skl = 1; skl <= 9; skl++) {
            info.setPlayerInfo_A(makePlayer(1L, "Alice", skl, expectedGoals[skl - 1]));
            assertEquals(Integer.valueOf(expectedGoals[skl - 1]), analyzer.getGoalPoint_A());
        }
    }

    @Test
    public void scoringInningsAverageHighRunSafetyAndDeadBalls() {
        assertTrue(info.isTurn_A());
        assertEquals(0, analyzer.getInningA());
        assertEquals(0, analyzer.getInningB());

        // Turn A, inning 0: pocket 1, 2 (1 pt each) and 9 (2 pts), leaving 3..8 (6 dead balls)
        info.setBall(1);
        info.setBall(2);
        info.setBall(9);
        assertEquals(Integer.valueOf(4), info.getTotalPoint_A());
        assertEquals(Integer.valueOf(6), info.getDeadBallCount());
        assertTrue(info.isBallVisible(3));

        // Shift to B, inning 0: 1 ball + safety
        info.shiftPlayer();
        assertFalse(info.isTurn_A());
        info.setBall(1);
        info.setSafety();
        assertEquals(Integer.valueOf(1), info.getTotalPoint_B());

        // Shift to A, inning 1: pocket 2 + 3 + 4 = 3 pts
        info.shiftPlayer();
        assertTrue(info.isTurn_A());
        assertEquals(1, analyzer.getInningA());
        assertEquals(0, analyzer.getInningB());
        info.setBall(2);
        info.setBall(3);
        info.setBall(4);

        assertEquals(Integer.valueOf(7), info.getTotalPoint_A());
        assertEquals("3.50", analyzer.getAverageA());
        assertEquals("1.00", analyzer.getAverageB());
        assertEquals("4", analyzer.getHighrunA());
        assertEquals("1", analyzer.getHighrunB());
        assertEquals("0", analyzer.getSafetyCountA());
        assertEquals("1", analyzer.getSafetyCountB());
    }

    @Test
    public void teamPointsSumToTwentyWhenPlayerAWins() {
        // Bob (SL3) scores 11 -> team point 3 (sk3_score[3] == 11)
        info.shiftPlayer();
        for (int i = 0; i < 11; i++) {
            int ball = (i % 8) + 1;
            info.setBall(ball);
        }
        assertEquals(Integer.valueOf(11), info.getTotalPoint_B());

        // Shift to Alice (SL5, goal 38) and win
        info.shiftPlayer();
        for (int i = 0; i < 19; i++) {
            info.setBall(9);
        }
        assertTrue(info.winsA());
        assertFalse(info.winsB());
        assertTrue(info.isGameSet());

        assertEquals(Integer.valueOf(3), analyzer.getTeamPoint_B());
        assertEquals(Integer.valueOf(17), analyzer.getTeamPoint_A());
        assertEquals(20, analyzer.getTeamPoint_A() + analyzer.getTeamPoint_B());
    }

    @Test
    public void undoAtInitialStateIsSafeNoOpAndRestoresBalls() {
        info.undo();
        assertTrue(info.isTurn_A());
        assertEquals(Integer.valueOf(0), info.getTotalPoint_A());

        info.setBall(4);
        assertFalse(info.isBallVisible(4));
        info.undo();
        assertTrue(info.isBallVisible(4));
        assertEquals(Integer.valueOf(0), info.getTotalPoint_A());
    }
}
