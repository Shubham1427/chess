import org.junit.jupiter.api.Test;

import com.chess.engine.move.generation.KingMovesGenerator;

import static org.junit.jupiter.api.Assertions.*;

public class KingAttacksGeneratorTest {

    private final KingMovesGenerator generator = new KingMovesGenerator();

    @Test
    public void testKingCenterD4() {
        int square = 27; // d4
        long expected = (1L << 18) | (1L << 19) | (1L << 20) |
                (1L << 26) | (1L << 28) |
                (1L << 34) | (1L << 35) | (1L << 36);
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "King attacks from d4");
    }

    @Test
    public void testKingCornerA1() {
        int square = 0; // a1
        long expected = (1L << 1) | (1L << 8) | (1L << 9);
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "King attacks from a1");
    }

    @Test
    public void testKingEdgeH4() {
        int square = 31; // h4
        long expected = (1L << 22) | (1L << 23) |
                (1L << 30) |
                (1L << 38) | (1L << 39);
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "King attacks from h4");
    }

    @Test
    public void testKingCornerH8() {
        int square = 63; // h8

        long expected = (1L << 54) | (1L << 55) | (1L << 62);
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "King attacks from h8");
    }

    @Test
    public void testKingCornerA8() {
        int square = 56; // a8

        long expected = (1L << 48) | (1L << 49) | (1L << 57);
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "King attacks from a8");
    }
}