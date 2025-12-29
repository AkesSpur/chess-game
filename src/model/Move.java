package model;

import util.Position;

public class Move {
    private final Position start;
    private final Position end;
    private final Piece piece;
    private final Piece capturedPiece;

    public Move(Position start, Position end, Piece piece, Piece capturedPiece) {
        this.start = start;
        this.end = end;
        this.piece = piece;
        this.capturedPiece = capturedPiece;
    }

    public Position getStart() {
        return start;
    }

    public Position getEnd() {
        return end;
    }

    public Piece getPiece() {
        return piece;
    }

    public Piece getCapturedPiece() {
        return capturedPiece;
    }
}
