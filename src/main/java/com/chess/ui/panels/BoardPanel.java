package com.chess.ui.panels;

import javax.swing.JPanel;

import com.chess.common.BoardState;
import com.chess.common.Coordinate;
import com.chess.common.MoveList;
import com.chess.common.MoveUtils;
import com.chess.common.PieceInfo;
import com.chess.engine.ChessEngine;
import com.chess.ui.Constants;
import com.chess.ui.Utils;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BoardPanel extends JPanel {

    private Map<Coordinate, SquarePanel> squares;
    private List<PiecePanel> piecePanels;
    private PiecePanel selectedPiece = null;

    public BoardPanel(int boardSize, BoardState boardState) throws IOException {
        super(new GridLayout(8, 8));
        squares = new HashMap<>();
        piecePanels = new ArrayList<>();

        populateSquares();
        this.setPreferredSize(new Dimension(boardSize, boardSize));

        populatePieces(boardState.getPieceInfos());
    }

    private void populateSquares() {
        for (int row = 7; row >= 0; row--) {
            for (int col = 0; col < 8; col++) {
                Coordinate coordinate = new Coordinate(row, col);
                SquarePanel square = new SquarePanel(new BorderLayout(), coordinate);
                square.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        handleSquareClick(square);
                    }
                });
                squares.put(new Coordinate(row, col), square);
                this.add(square);
            }
        }
    }

    private void populatePieces(List<PieceInfo> pieceInfos) {
        pieceInfos.forEach(pieceInfo -> {
            try {
                PiecePanel piecePanel = new PiecePanel(pieceInfo);
                piecePanels.add(piecePanel);

                int row = pieceInfo.getCoordinate().getRow();
                int col = pieceInfo.getCoordinate().getColumn();
                squares.get(new Coordinate(row, col)).add(piecePanel, BorderLayout.CENTER);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void handleSquareClick(SquarePanel square) {
        Coordinate coord = square.getCoordinate();
        Optional<PiecePanel> clickedPiece = findPieceAt(coord);
        resetHighlights();

        // 1) No piece selected yet: just select and highlight
        if (selectedPiece == null) {
            clickedPiece.ifPresent(this::selectPieceAndHighlightMoves);
            repaintBoard();
            return;
        }

        // 2) Try to move → if succeeds, clear selection
        if (tryMoveSelectedPiece(coord)) {
            selectedPiece = null;
            repaintBoard();
            return;
        }

        // 3) Same piece clicked again: deselect
        if (clickedPiece.isPresent() && clickedPiece.get() == selectedPiece) {
            selectedPiece = null;
            repaintBoard();
            return;
        }

        // 4) Otherwise: deselect and treat this click as a fresh one
        selectedPiece = null;
        clickedPiece.ifPresent(piece -> handleSquareClick(squares.get(piece.getPieceInfo().getCoordinate())));

        repaintBoard();

    }

    private Optional<PiecePanel> findPieceAt(Coordinate coord) {
        return piecePanels.stream()
                .filter(piecePanel -> piecePanel.getPieceInfo().getCoordinate().equals(coord))
                .findFirst();
    }

    private void selectPieceAndHighlightMoves(PiecePanel piece) {
        selectedPiece = piece;
        SquarePanel selectedSquare = squares.get(piece.getPieceInfo().getCoordinate());
        selectedSquare.setBackground(Constants.GLOW_COLOR);

        MoveList moveList = ChessEngine.getInstance().generateLegalMoves();
        int fromIndex = piece.getPieceInfo().getCoordinate().toIndex();

        for (int i = 0; i < moveList.getCount(); i++) {
            int move = moveList.getMoves()[i];
            if (MoveUtils.decodeFrom(move) == fromIndex) {
                Coordinate toCoord = new Coordinate(MoveUtils.decodeTo(move));
                squares.get(toCoord).setBackground(Constants.LEGAL_MOVE_COLOR);
            }
        }
    }

    private boolean tryMoveSelectedPiece(Coordinate targetCoord) {
        MoveList moveList = ChessEngine.getInstance().getLastGeneratedLegalMoves();
        int fromIndex = selectedPiece.getPieceInfo().getCoordinate().toIndex();
        int toIndex = targetCoord.toIndex();

        for (int i = 0; i < moveList.getCount(); i++) {
            int move = moveList.getMoves()[i];
            if (MoveUtils.decodeFrom(move) == fromIndex && MoveUtils.decodeTo(move) == toIndex) {
                int flag = MoveUtils.decodeFlag(move);
                ChessEngine.getInstance().makeMove(move);
                movePiece(selectedPiece, targetCoord, flag);
                return true;
            }
        }
        return false;
    }

    private void movePiece(PiecePanel piece, Coordinate newCoord, int flag) {
        squares.get(piece.getPieceInfo().getCoordinate()).remove(piece);
        piece.getPieceInfo().setCoordinate(newCoord);
        JPanel targetSquare = squares.get(newCoord);

        // Remove any existing PiecePanel from the target square
        removePiece(targetSquare);

        // Get en-passant captured pawn square coordinate if the move is en-passant
        Coordinate enPassantCoordinate = null;
        if (MoveUtils.isEnPassantFlag(flag)) {
            enPassantCoordinate = flag == MoveUtils.MOVE_FLAG_EN_PASSANT_WHITE
                    ? new Coordinate(newCoord.getRow() - 1, newCoord.getColumn())
                    : new Coordinate(newCoord.getRow() + 1, newCoord.getColumn());
        }
        // Remove piece on en-passant square
        if (enPassantCoordinate != null) {
            JPanel enPassantSquare = squares.get(enPassantCoordinate);
            removePiece(enPassantSquare);
        }

        // Move the rook as well if the move is castling
        if (MoveUtils.isCastlingFlag(flag)) {
            Coordinate rookFromCoord;
            Coordinate rookToCoord;
            if (flag == MoveUtils.MOVE_FLAG_CASTLE_KS) {
                // Kingside castling
                rookFromCoord = new Coordinate(newCoord.getRow(), newCoord.getColumn() + 1);
                rookToCoord = new Coordinate(newCoord.getRow(), newCoord.getColumn() - 1);
            } else {
                // Queenside castling
                rookFromCoord = new Coordinate(newCoord.getRow(), newCoord.getColumn() - 2);
                rookToCoord = new Coordinate(newCoord.getRow(), newCoord.getColumn() + 1);
            }
            System.out.println(rookFromCoord + " " +rookToCoord);
            Optional<PiecePanel> rookPieceOpt = findPieceAt(rookFromCoord);
            if (rookPieceOpt.isPresent()) {
                PiecePanel rookPiece = rookPieceOpt.get();
                movePiece(rookPiece, rookToCoord, MoveUtils.MOVE_FLAG_NORMAL);
            }
        }

        targetSquare.add(piece);
    }

    private void repaintBoard() {
        this.revalidate();
        this.repaint();
    }

    private void resetHighlights() {
        for (SquarePanel square : squares.values()) {
            square.setBackground(Utils.getSquareColor(square.getCoordinate()));
        }
    }

    private void removePiece (JPanel square) {
        // Remove any existing PiecePanel from the target square
        for (Component comp : square.getComponents()) {
            if (comp instanceof PiecePanel) {
                square.remove(comp);
                piecePanels.remove(comp);
                break;
            }
        }
    }
}
