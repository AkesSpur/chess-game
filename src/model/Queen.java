package model;

import util.PieceColor;
import util.Position;
import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece {

    public Queen(PieceColor color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getLegalMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        // queen combines rook and bishop directions
        int[][] directions = {
            {0, 1}, {0, -1}, {1, 0}, {-1, 0}, // rook
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1} // bishop
        };

        for (int[] dir : directions) {
            int r = position.getRow();
            int c = position.getCol();

            while (true) {
                r += dir[0];
                c += dir[1];
                Position newPos = new Position(r, c);

                if (!newPos.isValid()) break;

                Piece pieceAtTarget = board.getPiece(newPos);
                if (pieceAtTarget == null) {
                    moves.add(newPos);
                } else {
                    if (pieceAtTarget.getColor() != this.color) {
                        moves.add(newPos);
                    }
                    break; // Blocked
                }
            }
        }
        return moves;
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "Q" : "q";
    }
}
