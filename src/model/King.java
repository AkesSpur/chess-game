package model;

import util.PieceColor;
import util.Position;
import java.util.ArrayList;
import java.util.List;

public class King extends Piece {

    public King(PieceColor color, Position position) {
        super(color, position);
    }

    @Override
    public List<Position> getLegalMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        int[][] offsets = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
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
        
        // castling logic
        if (!hasMoved) {
            // kingside castling
            checkCastling(board, moves, 7, 5, 6);
            // queenside castling
            checkCastling(board, moves, 0, 3, 2); 
        }

        return moves;
    }

    private void checkCastling(Board board, List<Position> moves, int rookCol, int empty1, int empty2) {
        Piece rook = board.getPiece(position.getRow(), rookCol);
        if (rook instanceof Rook && !rook.hasMoved() && rook.getColor() == this.color) {
            // check if path is clear
            
            int r = position.getRow();
            if (rookCol == 7) {
                if (board.getPiece(r, 5) == null && board.getPiece(r, 6) == null) {
                    moves.add(new Position(r, 6));
                }
            } else if (rookCol == 0) {
                if (board.getPiece(r, 1) == null && board.getPiece(r, 2) == null && board.getPiece(r, 3) == null) {
                    moves.add(new Position(r, 2));
                }
            }
        }
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "K" : "k";
    }
}
