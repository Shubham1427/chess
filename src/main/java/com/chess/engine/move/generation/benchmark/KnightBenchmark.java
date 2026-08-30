package com.chess.engine.move.generation.benchmark;

import org.openjdk.jmh.annotations.*;

import static com.chess.common.Constants.WHITE;
import static com.chess.engine.move.generation.Constants.BENCHMARKING_FEN;
import static com.chess.common.Constants.KNIGHT;

import com.chess.common.BoardState;
import com.chess.engine.FENDecoder;
import com.chess.engine.move.generation.BitboardsHandler;
import com.chess.engine.move.generation.KnightAttacksGenerator;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
@State(Scope.Benchmark)
public class KnightBenchmark {

    private KnightAttacksGenerator knightGen;
    private long knightsBB;

    @Setup(Level.Trial)
    public void setup() {
        BoardState bs = FENDecoder.decode(BENCHMARKING_FEN);
        BitboardsHandler handler = new BitboardsHandler(bs.getPieceInfos());
        knightGen = new KnightAttacksGenerator();
        knightsBB = handler.getPieceBitboards()[WHITE][KNIGHT];
    }

    @Benchmark
    public void benchKnightMoves() {
        while (knightsBB != 0) {
            knightGen.generateAttacks(Long.numberOfTrailingZeros(knightsBB));
            knightsBB &= knightsBB - 1; 
        }
    }
}
