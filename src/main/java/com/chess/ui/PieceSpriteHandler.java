package com.chess.ui;

import static com.chess.common.Constants.NUM_PIECE_TYPES;
import static com.chess.common.Constants.PIECE_TYPE_TO_NAME;
import static com.chess.common.Constants.WHITE;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public class PieceSpriteHandler {

    private static PieceSpriteHandler INSTANCE;

    private Map<String, ImageIcon> spritesMap;

    public PieceSpriteHandler() throws IOException {
        spritesMap = IntStream.range(0, NUM_PIECE_TYPES)
        .mapToObj(Integer::valueOf)
        .flatMap(pieceType -> {
            String pieceName = PIECE_TYPE_TO_NAME[pieceType];
            String whitePieceKey = "white-" + pieceName;
            String blackPieceKey = "black-" + pieceName;
            Map.Entry<String, ImageIcon> whitePiece;
            Map.Entry<String, ImageIcon> blackPiece;
            try {
                whitePiece = Map.entry(whitePieceKey, loadPieceIcon(whitePieceKey));
                blackPiece = Map.entry(blackPieceKey, loadPieceIcon(blackPieceKey));
            } catch (IOException e) {
                throw new RuntimeException("Failed to load piece icon for " + pieceType, e);
            }
            return Stream.of(whitePiece, blackPiece);
        }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public static PieceSpriteHandler getInstance() throws IOException {
        if (INSTANCE == null) {
            INSTANCE = new PieceSpriteHandler();
        }
        return INSTANCE;
    }

    public ImageIcon getPieceIcon(int type, int color) {
        String colorName = color == WHITE ? "white" : "black";
        String key = (colorName + "-" + PIECE_TYPE_TO_NAME[type]).toLowerCase();
        return spritesMap.getOrDefault(key, null);
    }

    private ImageIcon loadPieceIcon(String path) throws IOException {
        BufferedImage image = ImageIO.read(getClass().getResource("/" + path + ".png"));
        return new ImageIcon(image.getScaledInstance(Constants.PIECE_SIZE, Constants.PIECE_SIZE, BufferedImage.SCALE_SMOOTH));
    }
}
