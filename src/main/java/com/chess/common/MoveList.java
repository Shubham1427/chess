package com.chess.common;

import lombok.Getter;

@Getter
public class MoveList {
    private final int[] moves;
    private int count;

    public MoveList() {
        moves = new int[256];
        count = 0;
    }

    public void add(int move) {
        if (count < moves.length) {
            moves[count++] = move;
        } else {
            throw new IllegalStateException("Move list is full");
        }
    }

    public void clear() {
        count = 0;
    }
}
