package com.chess.ui.panels;

import java.awt.Color;
import java.awt.LayoutManager;
import javax.swing.JPanel;

import com.chess.common.Coordinate;
import com.chess.ui.Utils;

import lombok.Getter;

@Getter
public class SquarePanel extends JPanel{
    private final Coordinate coordinate;

    public SquarePanel(LayoutManager layoutManager, Coordinate coordinate) {
        super(layoutManager);
        this.coordinate = coordinate;
        this.setOpaque(true);
        Color color = Utils.getSquareColor(coordinate);
        this.setBackground(color);
    }
}
