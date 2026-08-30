package com.chess.engine.move.generation.benchmark;

import org.openjdk.jmh.annotations.*;
import java.util.concurrent.TimeUnit;

import static com.chess.common.Constants.WHITE;
import static com.chess.engine.move.generation.Constants.BENCHMARKING_FEN;
import static com.chess.common.Constants.KING;

import com.chess.common.BoardState;
import com.chess.engine.move.generation.BitboardsHandler;
import com.chess.engine.move.generation.KingMovesGenerator;
import com.chess.engine.FENDecoder;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
@State(Scope.Benchmark)
public class KingBenchmark {

    private KingMovesGenerator kingGen;
    private long kingBB;

    @Setup(Level.Trial)
    public void setup() {
        // Starting FEN: standard initial chess position
        BoardState bs = FENDecoder.decode(BENCHMARKING_FEN);

        BitboardsHandler handler = new BitboardsHandler(bs.getPieceInfos());
        kingGen = new KingMovesGenerator();

        // White king bitboard from initial position
        kingBB = handler.getPieceBitboards()[WHITE][KING];
    }

    @Benchmark
    public void benchKingMoves() {
        kingGen.generateAttacks(Long.numberOfTrailingZeros(kingBB));
    }
}