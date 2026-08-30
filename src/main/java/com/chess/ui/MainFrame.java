package com.chess.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;

import com.chess.common.BoardState;
import com.chess.ui.panels.BoardPanel;

public class MainFrame {
    private JFrame frame;
    private BoardPanel boardPanel;

    public MainFrame(BoardState boardState) throws IOException {

        frame = new JFrame("Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout());

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        int boardSize = screenSize.height;
        int sidePanelWidth = (screenWidth - boardSize) / 2;

        JPanel leftPanel = createSidePanel(Constants.SIDE_PANEL_COLOR, sidePanelWidth, boardSize);
        JPanel rightPanel = createSidePanel(Constants.SIDE_PANEL_COLOR, sidePanelWidth, boardSize);

        frame.add(leftPanel, BorderLayout.WEST);
        frame.add(rightPanel, BorderLayout.EAST);

        boardPanel = new BoardPanel(boardSize, boardState);
        frame.add(boardPanel, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    private JPanel createSidePanel(Color color, int width, int height) {
        JPanel panel = new JPanel();
        panel.setBackground(color);
        panel.setPreferredSize(new Dimension(width, height));
        return panel;
    }
}

