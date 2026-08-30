package com.chess.ui.panels;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

import com.chess.common.PieceInfo;
import com.chess.ui.PieceSpriteHandler;
import com.chess.ui.ScalablePieceLabel;

import lombok.Getter;

@Getter
public class PiecePanel extends JPanel {

    private PieceInfo pieceInfo;

    public PiecePanel(PieceInfo pieceInfo) throws IOException {
        super();
        this.setLayout(new BorderLayout());
        this.setOpaque(false);

        ImageIcon pieceIcon = PieceSpriteHandler.getInstance()
                .getPieceIcon(pieceInfo.getType(), pieceInfo.getColor());
        ScalablePieceLabel pieceLabel = new ScalablePieceLabel(pieceIcon);
        this.add(pieceLabel);
        this.pieceInfo = pieceInfo;
    }
}
