package jp.maruka.komachi.game.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;

import jp.maruka.komachi.db.data.EntryInfo;
import jp.maruka.komachi.db.data.GameInfo;
import jp.maruka.komachi.db.data.HistoryInfo;
import jp.maruka.komachi.db.data.LocationInfo;
import jp.maruka.komachi.db.data.PlayerInfo;

public class SerializationCompatibilityTest {

    @Test
    public void explicitSerialVersionUidsMatchUnobfuscatedDefaults() throws Exception {
        assertSerialVersionUid(EntryInfo.class, -8891513914408952138L);
        assertSerialVersionUid(GameInfo.class, 6589870289546043553L);
        assertSerialVersionUid(HistoryInfo.class, 6742904225717102101L);
        assertSerialVersionUid(LocationInfo.class, 2203476111036915426L);
        assertSerialVersionUid(PlayerInfo.class, -1965408941519810250L);

        assertSerialVersionUid(MatchInfo.class, -153413729289431470L);
        assertSerialVersionUid(Apa9Info.class, -4458030811452412734L);
        assertSerialVersionUid(Apa9Info.InningScore.class, -5452544039524500984L);
        assertSerialVersionUid(BowlliardInfo.class, 6704198484617215950L);
        assertSerialVersionUid(BowlliardInfo.BowlliardFrameData.class, 360816883814566096L);
        assertSerialVersionUid(CaromInfo.class, -6660987902740152422L);
        assertSerialVersionUid(JapanInfo.class, -2121192713800865938L);
        assertSerialVersionUid(
                Class.forName("jp.maruka.komachi.game.data.JapanInfo$JapanScore"),
                -8686459185557767287L);
        assertSerialVersionUid(
                Class.forName("jp.maruka.komachi.game.data.JapanInfo$RackScore"),
                -8999603466958969718L);
        assertSerialVersionUid(RotationInfo.class, -5142770263675206259L);
        assertSerialVersionUid(
                Class.forName("jp.maruka.komachi.game.data.RotationInfo$InningScore"),
                6554668486189924102L);
        assertSerialVersionUid(SetMatchInfo.class, -3395630595344943608L);
        assertSerialVersionUid(StraightInfo.class, 6514734754158667974L);
        assertSerialVersionUid(StraightInfo.InningScore.class, 7995776150683171684L);
        assertSerialVersionUid(TakeBallsInfo.class, 3349989716005877905L);
        assertSerialVersionUid(
                Class.forName("jp.maruka.komachi.game.data.TakeBallsInfo$Score"),
                9187080186498695980L);
    }

    @Test
    public void matchModelsRoundTripThroughJavaSerialization() throws Exception {
        PlayerInfo playerA = new PlayerInfo();
        playerA.setId(1L);
        playerA.setName("Alice");
        playerA.setFaceType(0);

        PlayerInfo playerB = new PlayerInfo();
        playerB.setId(2L);
        playerB.setName("Bob");
        playerB.setFaceType(1);

        LocationInfo location = new LocationInfo();
        location.setId(10L);
        location.setName("Billiards Club");

        TakeBallsInfo takeBalls = new TakeBallsInfo(2);
        takeBalls.setGameKind("1 Pocket");
        takeBalls.setPlayerInfo_A(playerA);
        takeBalls.setPlayerInfo_B(playerB);
        takeBalls.setLocationInfo(location);
        takeBalls.setBallToA();
        takeBalls.setBallToA();
        takeBalls.setBallToA();

        TakeBallsInfo restoredTakeBalls = roundTrip(takeBalls);
        assertEquals("1 Pocket", restoredTakeBalls.getGameKind());
        assertEquals("Alice", restoredTakeBalls.getPlayerInfo_A().getName());
        assertEquals("Bob", restoredTakeBalls.getPlayerInfo_B().getName());
        assertEquals("Billiards Club", restoredTakeBalls.getLocationInfo().getName());
        assertEquals(Integer.valueOf(3), restoredTakeBalls.getBallCount_A());
        assertEquals(Integer.valueOf(0), restoredTakeBalls.getBallCount_B());

        Apa9Info apa9 = new Apa9Info(40);
        apa9.setGameKind("APA 9 Ball");
        apa9.setPlayerInfo_A(playerA);
        apa9.setPlayerInfo_B(playerB);
        Apa9Info restoredApa9 = roundTrip(apa9);
        assertEquals("APA 9 Ball", restoredApa9.getGameKind());
        assertEquals(Integer.valueOf(40), restoredApa9.getMaxInning());

        SetMatchInfo setMatch = new SetMatchInfo(5);
        setMatch.setGameKind("9 Ball");
        setMatch.setPlayerInfo_A(playerA);
        setMatch.setPlayerInfo_B(playerB);
        setMatch.setCountToA();
        SetMatchInfo restoredSetMatch = roundTrip(setMatch);
        assertEquals("9 Ball", restoredSetMatch.getGameKind());
        assertEquals(Integer.valueOf(1), restoredSetMatch.getSetCount_A());
    }

    private static void assertSerialVersionUid(Class<?> clazz, long expected) {
        ObjectStreamClass osc = ObjectStreamClass.lookup(clazz);
        assertNotNull("ObjectStreamClass missing for " + clazz.getName(), osc);
        assertEquals("serialVersionUID mismatch for " + clazz.getName(),
                expected, osc.getSerialVersionUID());
    }

    @SuppressWarnings("unchecked")
    private static <T> T roundTrip(T value) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(value);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
            return (T) ois.readObject();
        }
    }
}
