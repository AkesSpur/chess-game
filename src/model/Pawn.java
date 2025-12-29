package model;

import util.PieceColor;
import util.Position;
import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    public Pawn(PieceColor color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getLegalMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        int direction = (color == PieceColor.WHITE) ? -1 : 1; // White moves up (row decreases), Black moves down
        int row = position.getRow();
        int col = position.getCol();

        // move forward one square
        Position forwardOne = new Position(row + direction, col);
        if (forwardOne.isValid() && board.getPiece(forwardOne) == null) {
            moves.add(forwardOne);
            
            // move forward two squares on the first move
            if (!hasMoved) {
                Position forwardTwo = new Position(row + (direction * 2), col);
                if (forwardTwo.isValid() && board.getPiece(forwardTwo) == null) {
                    moves.add(forwardTwo);
                }
            }
        }

        // capture diagonally
        int[] captureCols = {col - 1, col + 1};
        for (int c : captureCols) {
            Position target = new Position(row + direction, c);
            if (target.isValid()) {
                Piece targetPiece = board.getPiece(target);
                if (targetPiece != null && targetPiece.getColor() != this.color) {
                    moves.add(target);
                }
            }
        }

        return moves;
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "P" : "p";
    }
}
