package com.chess.engine.move.generation.benchmark;

import org.openjdk.jmh.annotations.*;

import static com.chess.common.Constants.WHITE;
import static com.chess.engine.move.generation.Constants.BENCHMARKING_FEN;
import static com.chess.common.Constants.ROOK;

import com.chess.common.BoardState;
import com.chess.engine.FENDecoder;
import com.chess.engine.move.generation.BitboardsHandler;
import com.chess.engine.move.generation.RookAttacksGenerator;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
@State(Scope.Benchmark)
public class RookBenchmark {

    private RookAttacksGenerator rookGen;
    private long rooksBB;
    private long occupancy;

    @Setup(Level.Trial)
    public void setup() {
        BoardState bs = FENDecoder.decode(BENCHMARKING_FEN);
        BitboardsHandler handler = new BitboardsHandler(bs.getPieceInfos());
        rookGen = new RookAttacksGenerator();
        rooksBB = handler.getPieceBitboards()[WHITE][ROOK];
        occupancy = handler.getOccupancyBitboard();
    }

    @Benchmark
    public void benchRookMoves() {
        long temp = rooksBB;
        while (temp != 0) {
            int square = Long.numberOfTrailingZeros(temp);
            rookGen.generateAttacks(square, occupancy);
            temp &= temp - 1;
        }
    }
}
