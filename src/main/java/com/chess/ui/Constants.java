package com.chess.ui;

import java.awt.Color;

public class Constants {

    public static final Color DARK_SQUARE_COLOR = new Color(200, 90, 60);
    public static final Color LIGHT_SQUARE_COLOR = new Color(240, 220, 210);
    public static final Color SIDE_PANEL_COLOR = new Color(50, 50, 50);
    public static final Color GLOW_COLOR = new Color(180, 0, 255);
    public static final Color LEGAL_MOVE_COLOR = new Color(0, 255, 0, 100);
    public static final int PIECE_SIZE = 128;

    private Constants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
