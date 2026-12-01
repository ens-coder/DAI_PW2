package amp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests de TradeRoom : configuration, déroulement des rounds et désignation du gagnant. */
class TradeRoomTest {
    private static final String[] ITEMS = {"PS5", "chemise à carreaux"};
    private static final long[] PRICES = {300, 20};

    private TradeRoom room;

    @BeforeEach
    void setUp() {
        room = new TradeRoom(ITEMS, PRICES, List.of("alice", "bob"));
    }

    // configuration invalide

    @Test
    void rejectsItemsAndPricesOfDifferentLengths() {
        assertThrows(IllegalArgumentException.class,
                () -> new TradeRoom(ITEMS, new long[] {300}, List.of("alice")));
    }

    @Test
    void rejectsEmptyPlayerList() {
        assertThrows(IllegalArgumentException.class, () -> new TradeRoom(ITEMS, PRICES, List.of()));
    }

    @Test
    void rejectsDuplicatePlayer() {
        assertThrows(IllegalArgumentException.class,
                () -> new TradeRoom(ITEMS, PRICES, List.of("alice", "alice")));
    }

    @Test
    void rejectsPlayerNameWithSpace() {
        assertThrows(IllegalArgumentException.class,
                () -> new TradeRoom(ITEMS, PRICES, List.of("alice smith")));
    }

    // joueurs et rounds

    @Test
    void isCompleteOnlyWhenEveryPlayerHasJoined() {
        room.join("alice");
        assertFalse(room.allPresent());
        room.join("bob");
        assertTrue(room.allPresent());
    }

    @Test
    void opensRoundsInItemOrder() {
        assertEquals("ROUND 300 PS5", room.nextRound());
        room.closeRound();
        assertEquals("ROUND 20 chemise à carreaux", room.nextRound());
        room.closeRound();
        assertFalse(room.hasNextItem());
        assertNull(room.nextRound());
    }

    @Test
    void detectsWhenEveryPlayerHasBid() {
        room.nextRound();
        room.bid("alice", 300);
        assertFalse(room.allBid());
        room.bid("bob", 300);
        assertTrue(room.allBid());
    }

    // résultat

    @Test
    void announcesHighestBidder() {
        room.nextRound();
        room.bid("alice", 350);
        room.bid("bob", 400);
        assertEquals("RESULT bob 400", room.closeRound());
    }

    @Test
    void breaksTieWithPlayerListOrder() {
        room.nextRound();
        room.bid("bob", 400);
        room.bid("alice", 400);
        assertEquals("RESULT alice 400", room.closeRound());
    }

    @Test
    void keepsHighestBidOfEachPlayer() {
        room.nextRound();
        room.bid("alice", 500);
        assertEquals(AmpReply.OK, room.bid("alice", 350));
        room.bid("bob", 400);
        assertEquals("RESULT alice 500", room.closeRound());
    }

    @Test
    void announcesNoWinnerWithoutBid() {
        room.nextRound();
        assertEquals("RESULT NONE", room.closeRound());
    }

    @Test
    void resetsBidsAtNextRound() {
        room.nextRound();
        room.bid("alice", 400);
        room.closeRound();
        room.nextRound();
        assertEquals("RESULT NONE", room.closeRound());
    }
}
