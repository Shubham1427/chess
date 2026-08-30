package com.chess.ui;

import java.awt.Color;

import com.chess.common.Coordinate;

public class Utils {
    public static Color getSquareColor(Coordinate coordinate) {
        return (coordinate.getRow() + coordinate.getColumn()) % 2 == 1 ? 
                Constants.LIGHT_SQUARE_COLOR : Constants.DARK_SQUARE_COLOR;
    }

    
}
