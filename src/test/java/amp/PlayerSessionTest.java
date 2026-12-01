package amp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests de PlayerSession : syntaxe, ordre des messages et codes d'erreur (voir docs/protocol.md). */
class PlayerSessionTest {
    private TradeRoom room;
    private PlayerSession session;

    @BeforeEach
    void setUp() {
        room = new TradeRoom(new String[] {"PS5"}, new long[] {300}, List.of("alice", "bob"));
        session = new PlayerSession(room);
    }

    private void join() {
        assertEquals("OK", session.handle("JOIN alice"));
    }

    // messages invalides : ERROR -1

    @Test
    void answersAnUnknownMessageWithAnError() {
        assertEquals("ERROR -1", session.handle("HELLO"));
    }

    @Test
    void answersAnEmptyLineWithAnError() {
        assertEquals("ERROR -1", session.handle(""));
    }

    @Test
    void answersNullWithAnError() {
        assertEquals("ERROR -1", session.handle(null));
    }

    @Test
    void refusesJoinWithoutName() {
        assertEquals("ERROR -1", session.handle("JOIN"));
    }

    @Test
    void refusesJoinWithTooManyParameters() {
        assertEquals("ERROR -1", session.handle("JOIN alice bob"));
    }

    @Test
    void refusesLowercaseKeyword() {
        assertEquals("ERROR -1", session.handle("join alice"));
    }

    @Test
    void refusesNonNumericBid() {
        join();
        assertEquals("ERROR -1", session.handle("BID abc"));
    }

    @Test
    void refusesNegativeBid() {
        join();
        assertEquals("ERROR -1", session.handle("BID -1"));
    }

    @Test
    void checksSyntaxBeforeJoinState() {
        assertEquals("ERROR -1", session.handle("BID abc"));
    }

    // ordre des messages

    @Test
    void refusesBidBeforeJoin() {
        assertEquals("ERROR -2", session.handle("BID 400"));
    }

    @Test
    void acceptsJoinOfListedPlayer() {
        join();
        assertTrue(session.hasJoined());
        assertEquals("alice", session.name());
    }

    @Test
    void refusesJoinOfUnlistedPlayer() {
        assertEquals("ERROR 3", session.handle("JOIN eve"));
        assertFalse(session.hasJoined());
    }

    @Test
    void acceptsJoinAfterRefusedJoin() {
        session.handle("JOIN eve");
        join();
    }

    @Test
    void refusesSecondJoin() {
        join();
        assertEquals("ERROR 2", session.handle("JOIN bob"));
    }

    @Test
    void refusesNameAlreadyTaken() {
        join();
        assertEquals("ERROR 1", new PlayerSession(room).handle("JOIN alice"));
    }

    // offres

    @Test
    void refusesBidOutsideRound() {
        join();
        assertEquals("ERROR 4", session.handle("BID 400"));
    }

    @Test
    void refusesBidBelowBasePrice() {
        join();
        room.nextRound();
        assertEquals("ERROR 5", session.handle("BID 299"));
    }

    @Test
    void acceptsBidEqualToBasePrice() {
        join();
        room.nextRound();
        assertEquals("OK", session.handle("BID 300"));
    }

    @Test
    void refusesBidAfterRoundClosed() {
        join();
        room.nextRound();
        room.closeRound();
        assertEquals("ERROR 4", session.handle("BID 400"));
    }
}
