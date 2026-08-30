import org.junit.jupiter.api.Test;

import com.chess.engine.move.generation.KnightAttacksGenerator;

import static org.junit.jupiter.api.Assertions.*;

public class KnightAttacksGeneratorTest {

    private final KnightAttacksGenerator generator = new KnightAttacksGenerator();

    @Test
    public void testKnightCenter() {
        int square = 27; // d4
        long expected = (1L << 10) | (1L << 12) | (1L << 17) | (1L << 21) |
                        (1L << 33) | (1L << 37) | (1L << 42) | (1L << 44);
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "Knight attacks from d4");
    }

    @Test
    public void testKnightCornerA1() {
        int square = 0; // a1
        long expected = (1L << 10) | (1L << 17); // b3, c2
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "Knight attacks from a1");
    }

    @Test
    public void testKnightEdgeH4() {
        int square = 31; // h4
        long expected = (1L << 14) | (1L << 21) | (1L << 46) | (1L << 37);
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "Knight attacks from h4");
    }

    @Test
    public void testKnightE5() {
        int square = 36; // e5
        long expected = (1L << 19) | (1L << 21) | (1L << 26) | (1L << 30) |
                        (1L << 42) | (1L << 46) | (1L << 51) | (1L << 53);
        long actual = generator.generateAttacks(square);
        assertEquals(expected, actual, "Knight attacks from e5");
    }
}