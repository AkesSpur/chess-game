package model;

import util.PieceColor;
import util.Position;
import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece {

    public Knight(PieceColor color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getLegalMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        int[][] offsets = {
            {2, 1}, {2, -1}, {-2, 1}, {-2, -1},
            {1, 2}, {1, -2}, {-1, 2}, {-1, -2}
        };

        for (int[] offset : offsets) {
            Position newPos = new Position(position.getRow() + offset[0], position.getCol() + offset[1]);
            
            if (newPos.isValid()) {
                Piece pieceAtTarget = board.getPiece(newPos);
                if (pieceAtTarget == null || pieceAtTarget.getColor() != this.color) {
                    moves.add(newPos);
                }
            }
        }
        return moves;
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "N" : "n";
    }
}
