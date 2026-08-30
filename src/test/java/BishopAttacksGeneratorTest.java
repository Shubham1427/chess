import org.junit.jupiter.api.Test;

import com.chess.engine.move.generation.BishopAttacksGenerator;

import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

public class BishopAttacksGeneratorTest {

    private final BishopAttacksGenerator gen = new BishopAttacksGenerator();

    // Helpers
    private static long bb(int sq) { return 1L << sq; }
    private static int sq(int file, int rank) { return (rank << 3) | file; } // file=a=0..7, rank=1=0..7

    private static long slowBishopAttacks(int square, long occ) {
        long attacks = 0L;
        int rank = square >>> 3, file = square & 7;
        int[] dr = {1, 1, -1, -1};
        int[] df = {1, -1, 1, -1};
        for (int dir = 0; dir < 4; dir++) {
            int r = rank + dr[dir], f = file + df[dir];
            while (r >= 0 && r < 8 && f >= 0 && f < 8) {
                int sq = (r << 3) | f;
                attacks |= 1L << sq;
                if (((occ >>> sq) & 1L) != 0) break; // stop at first blocker (include it)
                r += dr[dir];
                f += df[dir];
            }
        }
        // Bishop's own square must never be in the attacks
        attacks &= ~(1L << square);
        return attacks;
    }

    @Test
    void emptyBoard_corners_edges_center() {
        long occ = 0L;
        int[] squares = {
                sq(0,0), // a1
                sq(7,7), // h8
                sq(0,7), // a8
                sq(7,0), // h1
                sq(3,3), // d4
                sq(4,4), // e5
                sq(0,3), // a4 (edge)
                sq(4,0)  // e1 (edge)
        };
        for (int s : squares) {
            long expected = slowBishopAttacks(s, occ);
            long actual = gen.generateAttacks(s, occ);
            assertEquals(expected, actual, "Empty board mismatch at sq=" + s);
            assertEquals(0L, actual & bb(s), "Own square must not be in attacks at sq=" + s);
        }
    }

    @Test
    void ownSquare_never_included() {
        Random rnd = new Random(1);
        for (int t = 0; t < 200; t++) {
            long occ = rnd.nextLong();
            for (int s = 0; s < 64; s++) {
                // Ensure bishop itself is present in occupancy (most HQ formulas assume so)
                long occWithSelf = occ | bb(s);
                long attacks = gen.generateAttacks(s, occWithSelf);
                assertEquals(0L, attacks & bb(s), "Own square included at sq=" + s);
            }
        }
    }

    @Test
    void immediateBlockers_adjacent_on_all_diagonals() {
        int d4 = sq(3,3);
        // Place blockers adjacent to d4 on all four diagonals: c5, e5, c3, e3
        long occ = bb(d4) | bb(sq(2,4)) | bb(sq(4,4)) | bb(sq(2,2)) | bb(sq(4,2));
        long expected = slowBishopAttacks(d4, occ);
        long actual = gen.generateAttacks(d4, occ);
        assertEquals(expected, actual, "Immediate blockers from d4");
        // Each adjacent blocker must be included, nothing beyond
        assertTrue((actual & bb(sq(2,4))) != 0);
        assertTrue((actual & bb(sq(4,4))) != 0);
        assertTrue((actual & bb(sq(2,2))) != 0);
        assertTrue((actual & bb(sq(4,2))) != 0);
    }

    @Test
    void singleBlocker_each_direction_varied_distance_from_center() {
        int d4 = sq(3,3);
        for (int dist = 1; dist <= 4; dist++) {
            long occ = bb(d4);
            // NE (increasing file, increasing rank)
            if (3 + dist <= 7 && 3 + dist <= 7) occ |= bb(sq(3 + dist, 3 + dist));
            // NW
            if (3 - dist >= 0 && 3 + dist <= 7) occ |= bb(sq(3 - dist, 3 + dist));
            // SE
            if (3 + dist <= 7 && 3 - dist >= 0) occ |= bb(sq(3 + dist, 3 - dist));
            // SW
            if (3 - dist >= 0 && 3 - dist >= 0) occ |= bb(sq(3 - dist, 3 - dist));

            long expected = slowBishopAttacks(d4, occ);
            long actual = gen.generateAttacks(d4, occ);
            assertEquals(expected, actual, "Varied single blockers at dist=" + dist);
        }
    }

    @Test
    void multipleBlockers_on_same_ray_only_nearest_counts() {
        int e4 = sq(4,3);
        long occ = bb(e4)
                // NE ray: nearest f5, then g6, h7
                | bb(sq(5,4)) | bb(sq(6,5)) | bb(sq(7,6))
                // SW ray: nearest d3, then c2, b1
                | bb(sq(3,2)) | bb(sq(2,1)) | bb(sq(1,0))
                // NW ray: only far blocker b7
                | bb(sq(1,6))
                // SE ray: no blocker
                ;
        long expected = slowBishopAttacks(e4, occ);
        long actual = gen.generateAttacks(e4, occ);
        assertEquals(expected, actual, "Multiple blockers on rays from e4");
        // Ensure beyond-nearest on NE and SW are not included
        assertTrue((actual & bb(sq(5,4))) != 0); // nearest included
        assertEquals(0L, actual & bb(sq(6,5)));
        assertEquals(0L, actual & bb(sq(7,6)));
    }

    @Test
    void offDiagonal_occupancy_does_not_affect_attacks() {
        int c3 = sq(2,2);
        long baseline = gen.generateAttacks(c3, 0L);
        // Fill many non-diagonal squares with occupancy
        long occ = 0L;
        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 8; f++) {
                int s = sq(f, r);
                boolean onDiagonal = Math.abs(f - 2) == Math.abs(r - 2);
                if (!onDiagonal) occ |= bb(s);
            }
        }
        // Ensure bishop itself is set in occ
        occ |= bb(c3);
        long actual = gen.generateAttacks(c3, occ);
        assertEquals(baseline, actual, "Off-diagonal occupancy should be ignored");
    }

    @Test
    void fullBoard_occupancy_attacks_are_adjacent_only() {
        for (int s = 0; s < 64; s++) {
            long occ = -1L; // all squares occupied (including bishop)
            long actual = gen.generateAttacks(s, occ);
            // Only immediate diagonal neighbors inside board should be set
            long expected = 0L;
            int r = s >>> 3, f = s & 7;
            int[][] deltas = {{1,1},{1,-1},{-1,1},{-1,-1}};
            for (int[] d : deltas) {
                int rf = r + d[0], ff = f + d[1];
                if (rf >= 0 && rf < 8 && ff >= 0 && ff < 8) {
                    expected |= bb(sq(ff, rf));
                }
            }
            assertEquals(expected, actual, "Full board adjacency from sq=" + s);
        }
    }

    @Test
    void randomFuzz_allSquares_against_reference() {
        Random rnd = new Random(42);
        for (int t = 0; t < 300; t++) {
            long occ = rnd.nextLong();
            for (int s = 0; s < 64; s++) {
                long occWithSelf = occ | bb(s);
                long expected = slowBishopAttacks(s, occWithSelf);
                long actual = gen.generateAttacks(s, occWithSelf);
                assertEquals(expected, actual);
            }
        }
    }
}