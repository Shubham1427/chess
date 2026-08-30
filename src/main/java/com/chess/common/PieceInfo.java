package com.chess.common;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PieceInfo {
    private final int color;
    private int type;
    private Coordinate coordinate;
}
