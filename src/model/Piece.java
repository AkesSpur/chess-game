package model;

import util.PieceColor;
import util.Position;
import java.util.List;

public abstract class Piece {
    protected final PieceColor color;
    protected Position position;
    protected boolean hasMoved;

    public Piece(PieceColor color, Position position) {
        this.color = color;
        this.position = position;
        this.hasMoved = false;
    }

    public PieceColor getColor() {
        return color;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    public abstract List<Position> getLegalMoves(Board board);

    // a helper to check if a move is within the board and doesn't target one of our own pieces.
    protected boolean isWithinBoardAndNotSelf(Position target, Board board) {
        if (!target.isValid()) return false;
        Piece pieceAtTarget = board.getPiece(target);
        if (pieceAtTarget == null) return true;
        return pieceAtTarget.getColor() != this.color;
    }
    

    public abstract String getSymbol();
}
