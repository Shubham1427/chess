package com.chess.engine;

import static com.chess.common.Constants.BISHOP;
import static com.chess.common.Constants.BLACK;
import static com.chess.common.Constants.KING;
import static com.chess.common.Constants.KNIGHT;
import static com.chess.common.Constants.PAWN;
import static com.chess.common.Constants.QUEEN;
import static com.chess.common.Constants.ROOK;
import static com.chess.common.Constants.WHITE;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.chess.common.BoardState;
import com.chess.common.Coordinate;
import com.chess.common.PieceInfo;

public class FENDecoder {

    public static BoardState decode(String fen) {

        String[] fields = fen.split(" ");
        String[] ranks = fields[0].split("/");

        List<PieceInfo> pieceInfos = IntStream.range(0, 8)
        .mapToObj(rank -> {
            String row = ranks[rank];
            List<PieceInfo> rowPieces = new ArrayList<>();
            int file = 0;

            for (char c : row.toCharArray()) {
                if (Character.isDigit(c)) {
                    file += Character.getNumericValue(c);
                } else {
                    int color = Character.isUpperCase(c) ? WHITE : BLACK;
                    int type = charToPieceType(Character.toLowerCase((char) c));
                    Coordinate coord = new Coordinate(7-rank, file);
                    rowPieces.add(new PieceInfo(color, type, coord));
                    file++;
                }
            }

            return rowPieces;
        })
        .flatMap(List::stream)
        .collect(Collectors.toList());

        boolean whiteToMove = fields[1].equals("w");
        String castlingRights = fields[2];
        String enPassantTarget = fields[3];
        int enPassantTargetIndex = enPassantTarget.equals("-") ? -1 : squareNameToIndex(enPassantTarget);

        return new BoardState(pieceInfos, whiteToMove, castlingRights, enPassantTargetIndex);
    }

    private static int charToPieceType(char c) {
        switch (c) {
            case 'p': return PAWN;
            case 'r': return ROOK;
            case 'n': return KNIGHT;
            case 'b': return BISHOP;
            case 'q': return QUEEN;
            case 'k': return KING;
            default: throw new IllegalArgumentException("Invalid piece character: " + c);
        }
    }

    private static int squareNameToIndex (String name) {
        Coordinate coordinate = new Coordinate(name.charAt(0)-'a', name.charAt(1)-'1');
        return coordinate.toIndex();
    }
}
