package com.chess.common;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Coordinate {
    private final int row;
    private final int column;

    public Coordinate(int squareIndex) {
        this.row = squareIndex / 8;
        this.column = squareIndex % 8;
    }

    public int toIndex() {
        return row * 8 + column;
    }
}
