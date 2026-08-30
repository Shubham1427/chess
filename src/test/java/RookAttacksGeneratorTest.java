import org.junit.jupiter.api.Test;

import com.chess.engine.move.generation.RookAttacksGenerator;

import static org.junit.jupiter.api.Assertions.*;

public class RookAttacksGeneratorTest {

    private final RookAttacksGenerator generator = new RookAttacksGenerator();

    @Test
    public void testRookCenterEmptyBoard() {
        int square = 27; // d4
        long occupancy = 0L;

        // File D mask
        long fileMask = 0x101010101010101L << (square % 8);
        // Rank 4 mask
        long rankMask = 0xFFL << ((square / 8) * 8);

        long expected = (fileMask | rankMask) & ~(1L << square);

        long actual = generator.generateAttacks(square, occupancy);
        assertEquals(expected, actual, "Rook attacks from d4 on empty board");
    }

    @Test
    public void testRookBlockedByOwnPieces() {
        int square = 27; // d4
        long occupancy = (1L << 35) | (1L << 19) | (1L << 26) | (1L << 28); // d5, d3, c4, e4
        long expected = (1L << 35) | (1L << 19) | (1L << 26) | (1L << 28);

        long actual = generator.generateAttacks(square, occupancy);
        assertEquals(expected, actual, "Rook attacks from d4 blocked by own pieces");
    }

    @Test
    public void testRookCornerEmptyBoard() {
        int square = 0; // a1
        long occupancy = 0L;

        int file = square % 8; // 0
        int rank = square / 8; // 0
        long fileMask = 0x0101010101010101L << file; // full file a
        long rankMask = 0xFFL << (rank * 8); // full rank 1

        long expected = (fileMask | rankMask) & ~(1L << square); // remove a1

        long actual = generator.generateAttacks(square, occupancy);
        assertEquals(expected, actual, "Rook attacks from a1 on empty board");
    }

    // Add more tests for captures, edge squares, and full blockage
}
