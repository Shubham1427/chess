package com.chess.engine.move.generation;

public class QueenAttacksGenerator implements IAttacksGenerator {

    private final RookAttacksGenerator rookGen;
    private final BishopAttacksGenerator bishopGen;

    public QueenAttacksGenerator(RookAttacksGenerator rookGen, BishopAttacksGenerator bishopGen) {
        this.rookGen = rookGen;
        this.bishopGen = bishopGen;
    }

    @Override
    public long generateAttacks(int square, long occupancy) {
        return rookGen.generateAttacks(square, occupancy)
                | bishopGen.generateAttacks(square, occupancy);
    }

}
