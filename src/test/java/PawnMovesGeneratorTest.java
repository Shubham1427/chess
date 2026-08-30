import org.junit.jupiter.api.Test;
import com.chess.engine.move.generation.PawnMovesGenerator;
import static com.chess.common.Constants.WHITE;
import static com.chess.common.Constants.BLACK;
import static org.junit.jupiter.api.Assertions.*;

public class PawnMovesGeneratorTest {

    private final PawnMovesGenerator generator = new PawnMovesGenerator();

    // --- Captures ---
    @Test
    public void testWhitePawnCapturesFromD4() {
        int square = 27; // d4
        long expected = (1L << 34) | (1L << 36); // c5, e5
        long actual = generator.generateAttacks(square, WHITE);
        assertEquals(expected, actual);
    }

    @Test
    public void testBlackPawnCapturesFromD5() {
        int square = 35; // d5
        long expected = (1L << 26) | (1L << 28); // c4, e4
        long actual = generator.generateAttacks(square, BLACK);
        assertEquals(expected, actual);
    }

    // --- Single Pushes ---
    @Test
    public void testWhitePawnSinglePushFromD4() {
        int square = 27; // d4
        long occupancy = 0L;
        long expected = (1L << 35); // d5
        long actual = generator.generateNonAttackingMoves(square, WHITE, occupancy);
        assertEquals(expected, actual);
    }

    @Test
    public void testBlackPawnSinglePushFromD5() {
        int square = 35; // d5
        long occupancy = 0L;
        long expected = (1L << 27); // d4
        long actual = generator.generateNonAttackingMoves(square, BLACK, occupancy);
        assertEquals(expected, actual);
    }

    // --- Double Pushes ---
    @Test
    public void testWhitePawnDoublePushFromD2() {
        int square = 11; // d2
        long occupancy = 0L;
        long expected = (1L << 19) | (1L << 27); // d3, d4
        long actual = generator.generateNonAttackingMoves(square, WHITE, occupancy);
        assertEquals(expected, actual);
    }

    @Test
    public void testBlackPawnDoublePushFromD7() {
        int square = 51; // d7
        long occupancy = 0L;
        long expected = (1L << 43) | (1L << 35); // d6, d5
        long actual = generator.generateNonAttackingMoves(square, BLACK, occupancy);
        assertEquals(expected, actual);
    }

    // --- Promotions ---
    // @Test
    // public void testWhitePawnPromotionFromG7() {
    //     int square = 54; // g7
    //     long expected = (1L << 62); // g8
    //     long actual = generator.generatePromotions(square, WHITE);
    //     assertEquals(expected, actual);
    // }

    // @Test
    // public void testBlackPawnPromotionFromB2() {
    //     int square = 9; // b2
    //     long expected = (1L << 1); // b1
    //     long actual = generator.generatePromotions(square, BLACK);
    //     assertEquals(expected, actual);
    // }

    // --- En Passant ---
    // @Test
    // public void testWhiteEnPassantFromE5() {
    //     int square = 36; // e5
    //     int epSquare = 29; // d6
    //     long expected = (1L << 29);
    //     long actual = generator.generateEnPassant(square, WHITE, epSquare);
    //     assertEquals(expected, actual);
    // }

    // @Test
    // public void testBlackEnPassantFromD4() {
    //     int square = 27; // d4
    //     int epSquare = 20; // e3
    //     long expected = (1L << 20);
    //     long actual = generator.generateEnPassant(square, BLACK, epSquare);
    //     assertEquals(expected, actual);
    // }
}
