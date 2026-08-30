package com.chess.engine.move.generation;

import static com.chess.common.Constants.WHITE;
import java.util.Arrays;

import static com.chess.common.Constants.BISHOP;
import static com.chess.common.Constants.BLACK;
import static com.chess.common.Constants.KING;
import static com.chess.common.Constants.KNIGHT;
import static com.chess.common.Constants.PAWN;
import static com.chess.common.Constants.QUEEN;
import static com.chess.common.Constants.ROOK;

import com.chess.common.MoveList;
import com.chess.common.MoveUtils;
import com.chess.engine.Utils;

public class LegalMovesGenerator {

    private final BitboardsHandler bitboardsHandler;
    private final MoveList moveList;
    private long[] squareToAttacks;

    private final KnightAttacksGenerator knightAttacksGenerator;
    private final KingMovesGenerator kingMovesGenerator;
    private final RookAttacksGenerator rookAttacksGenerator;
    private final BishopAttacksGenerator bishopAttacksGenerator;
    private final QueenAttacksGenerator queenAttacksGenerator;
    private final PawnMovesGenerator pawnMovesGenerator;

    private long opponentAttackMap;
    private long opponentKingAttacks;
    private long opponentKnightAttacks;
    private long opponentBishopAttacks;
    private long opponentRookAttacks;
    private long opponentQueenAttacks;
    private long opponentPawnAttacks;

    private String castlingRights;
    private int enPassantTarget;
    private boolean inCheck;
    private long checkRay;

    public LegalMovesGenerator(BitboardsHandler bitboardsHandler) {
        this.bitboardsHandler = bitboardsHandler;
        moveList = new MoveList();
        squareToAttacks = new long[64];

        knightAttacksGenerator = new KnightAttacksGenerator();
        kingMovesGenerator = new KingMovesGenerator();
        rookAttacksGenerator = new RookAttacksGenerator();
        bishopAttacksGenerator = new BishopAttacksGenerator();
        queenAttacksGenerator = new QueenAttacksGenerator(rookAttacksGenerator, bishopAttacksGenerator);
        pawnMovesGenerator = new PawnMovesGenerator();

        opponentAttackMap = 0L;
        opponentKingAttacks = 0L;
        opponentKnightAttacks = 0L;
        opponentBishopAttacks = 0L;
        opponentRookAttacks = 0L;
        opponentQueenAttacks = 0L;
        opponentPawnAttacks = 0L;
    }

    public MoveList getMoveList() {
        return moveList;
    }

    public MoveList generateLegalMoves(boolean whiteToMove, String castlingRights, int enPassantTarget) {
        moveList.clear();
        Arrays.fill(squareToAttacks, 0L);

        int ownColor = whiteToMove ? WHITE : BLACK;
        int opponentColor = Utils.getOpponentColor(ownColor);

        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;

        // Generate opponent's attack map first so that we know what squares are
        // dangerous
        opponentKnightAttacks = populatePieceAttacks(opponentColor, KNIGHT, knightAttacksGenerator);
        opponentRookAttacks = populatePieceAttacks(opponentColor, ROOK, rookAttacksGenerator);
        opponentBishopAttacks = populatePieceAttacks(opponentColor, BISHOP, bishopAttacksGenerator);
        opponentQueenAttacks = populatePieceAttacks(opponentColor, QUEEN, queenAttacksGenerator);
        opponentPawnAttacks = populatePieceAttacks(opponentColor, PAWN, pawnMovesGenerator);
        opponentKingAttacks = populatePieceAttacks(opponentColor, KING, kingMovesGenerator);

        opponentAttackMap = opponentKnightAttacks | opponentRookAttacks | opponentBishopAttacks | opponentQueenAttacks
                | opponentPawnAttacks | opponentKingAttacks;
                
        // Check if own king is in check, find the checking pieces bitboard and
        // generate the check ray
        // This uses the opponent's attack map generated above
        checkRay = calculateCheckRay(ownColor);

        // Generate own king's attack map and then its legal moves by using opponent's
        // attack map
        populatePieceAttacks(ownColor, KING, kingMovesGenerator);
        generatePieceLegalMoves(ownColor, KING);

        // Generate own pieces attack maps for all other pieces
        populatePieceAttacks(ownColor, KNIGHT, knightAttacksGenerator);
        populatePieceAttacks(ownColor, ROOK, rookAttacksGenerator);
        populatePieceAttacks(ownColor, BISHOP, bishopAttacksGenerator);
        populatePieceAttacks(ownColor, QUEEN, queenAttacksGenerator);
        populatePieceAttacks(ownColor, PAWN, pawnMovesGenerator);

        //TODO: Calculate pinned pieces and reduce their attack maps to the pin ray

        // Generate own piece legal moves from their respective attack maps
        // If own king is in check, each piece's legal moves can only contain the
        // checking opponent's piece square as for capture move
        // If checking piece is a sliding piece, each piece's legal moves can also
        // contain the square along the check ray
        // Additionally, pinned pieces will have their attack maps reduced to the pin ray
        generatePieceLegalMoves(ownColor, KNIGHT);
        generatePieceLegalMoves(ownColor, ROOK);
        generatePieceLegalMoves(ownColor, BISHOP);
        generatePieceLegalMoves(ownColor, QUEEN);
        generatePieceLegalMoves(ownColor, PAWN);

        return moveList;
    }

    private long populatePieceAttacks(int color, int pieceType, IAttacksGenerator attacksGenerator) {
        long bitboard = bitboardsHandler.getPieceBitboards()[color][pieceType];
        if (bitboard == 0)
            return 0L;

        long attacks = 0L;
        long occupancyBitboard = bitboardsHandler.getOccupancyBitboard();

        while (bitboard != 0) {
            int square = Long.numberOfTrailingZeros(bitboard);
            long squareAttacks = 0L;
            switch (pieceType) {
                case PAWN:
                    squareAttacks = pawnMovesGenerator.generateAttacks(square, color);
                    break;
                case KING:
                    squareAttacks = kingMovesGenerator.generateAttacks(square);
                    break;
                case KNIGHT:
                    squareAttacks = knightAttacksGenerator.generateAttacks(square);
                    break;
                default:
                    squareAttacks = attacksGenerator.generateAttacks(square, occupancyBitboard);
                    break;
            }
            squareToAttacks[square] = squareAttacks;
            attacks |= squareAttacks;
            bitboard &= bitboard - 1;
        }
        return attacks;
    }

    private void generatePieceLegalMoves(int color, int pieceType) {
        long pieceBitboard = bitboardsHandler.getPieceBitboards()[color][pieceType];
        if (pieceBitboard == 0)
            return;

        long ownOccupancyBitboard = bitboardsHandler.getOccupancyBitboardsByColor()[color];
        long occupancyBitboard = bitboardsHandler.getOccupancyBitboard();

        while (pieceBitboard != 0) {
            int square = Long.numberOfTrailingZeros(pieceBitboard);
            long attacks = squareToAttacks[square];

            if (pieceType == PAWN) {
                int opponentColor = Utils.getOpponentColor(color);
                long opponentOccupancyBitboard = bitboardsHandler.getOccupancyBitboardsByColor()[opponentColor];

                long enPassantBitboard = 0L;
                if (enPassantTarget != -1)
                    enPassantBitboard = 1L << enPassantTarget;
                // Since pawns can only attack if there is a piece at their attack square or if
                // it en-passant
                attacks &= (opponentOccupancyBitboard | enPassantBitboard);

                // Forward pawn moves
                long moves = pawnMovesGenerator.generateNonAttackingMoves(square, color, occupancyBitboard);

                attacks |= moves;
            } else if (pieceType == KING) {
                attacks &= ~opponentAttackMap; // King cannot move to squares attacked by opponent

                // Castling moves
                if (!inCheck) {
                    long rooksBitboard = bitboardsHandler.getPieceBitboards()[color][ROOK];
                    long castlingMoves = kingMovesGenerator.generateCastlingMoves(square, rooksBitboard, occupancyBitboard,
                            castlingRights, color);
                    
                            attacks |= castlingMoves;
                }
            }

            attacks &= ~ownOccupancyBitboard; // Remove attacks that land on squares having own pieces
            // For all other pieces, if own king is in check, only allow moves that block or
            // capture the checking piece
            if (inCheck && pieceType != KING)
                attacks &= checkRay;

            generateMovesFromAttacks(attacks, square, color, pieceType);
            pieceBitboard &= pieceBitboard - 1L;
        }
    }

    private void generateMovesFromAttacks(long attacks, int fromSquare, int color, int pieceType) {
        while (attacks != 0) {
            long toSquareBitboard = attacks & -attacks;
            int toSquare = Long.numberOfTrailingZeros(toSquareBitboard);

            int flag = generateMoveFlag(fromSquare, toSquareBitboard, color, enPassantTarget);

            attacks &= attacks - 1L;
            int move = MoveUtils.encodeMove(fromSquare, toSquare, pieceType, flag);
            moveList.add(move);
        }
    }

    private int generateMoveFlag(int fromSquare, long toSquareBitboard, int color, int enPassantTarget) {
        int flag = 0;

        int toSquare = Long.numberOfTrailingZeros(toSquareBitboard);
        int pieceType = bitboardsHandler.getSquareToPieceType()[fromSquare];
        int opponentColor = Utils.getOpponentColor(color);

        // Check double pawn move
        if (pieceType == PAWN && Math.abs(toSquare - fromSquare) == 16)
            flag = MoveUtils.MOVE_FLAG_PAWN_DOUBLE;

        // Check en-passant move
        else if (toSquare == enPassantTarget)
            flag = color == WHITE ? MoveUtils.MOVE_FLAG_EN_PASSANT_WHITE : MoveUtils.MOVE_FLAG_EN_PASSANT_BLACK;

        //TODO: Set flag for promotion moves

        // Check if the move is a capture of an opponent piece (skip king as it cannot
        // be captured)
        else if ((toSquareBitboard & bitboardsHandler.getOccupancyBitboardsByColor()[opponentColor]) != 0) {
            int capturedPieceType = bitboardsHandler.getSquareToPieceType()[toSquare];
            if (capturedPieceType != -1 && capturedPieceType != KING)
                flag = MoveUtils.getCaptureFlagFromPieceType(capturedPieceType);
        }

        // Check castling move
        else if (pieceType == KING && Math.abs(toSquare - fromSquare) == 2) {
            if (toSquare > fromSquare)
                flag = MoveUtils.MOVE_FLAG_CASTLE_KS;
            else
                flag = MoveUtils.MOVE_FLAG_CASTLE_QS;
        }

        return flag;
    }

    private long calculateCheckRay(int ownColor) {
        long kingBitboard = bitboardsHandler.getPieceBitboards()[ownColor][KING];
        int kingSquare = Long.numberOfTrailingZeros(kingBitboard);
        int opponentColor = Utils.getOpponentColor(ownColor);

        int checkerCount = 0;
        long checkRay = 0L;

        long opponentOccupancyBitboard = bitboardsHandler.getOccupancyBitboardsByColor()[opponentColor];
        while (opponentOccupancyBitboard != 0) {
            int sq = Long.numberOfTrailingZeros(opponentOccupancyBitboard);
            int pieceType = bitboardsHandler.getSquareToPieceType()[sq];
            long attacks = squareToAttacks[sq];
            if ((attacks & kingBitboard) != 0) {
                long sqBitboard = 1L << sq;
                checkerCount++;
                if (pieceType == ROOK || pieceType == BISHOP || pieceType == QUEEN) {
                    checkRay = bitboardsHandler.getSquaresBetween(sq, kingSquare) | sqBitboard;
                } else
                    checkRay = sqBitboard;
            }
            opponentOccupancyBitboard &= opponentOccupancyBitboard - 1;
        }

        if (checkerCount >= 2)
            checkRay = 0L; // No moves possible except king moves

        if (checkerCount >= 1)
            inCheck = true;
        else
            inCheck = false;

        return checkRay;
    }
}
