package model;

import util.PieceColor;
import util.Position;
import java.util.ArrayList;
import java.util.List;

public class Board {
    private final Piece[][] grid;
    private List<Piece> whitePieces;
    private List<Piece> blackPieces;

    public Board() {
        this.grid = new Piece[8][8];
        this.whitePieces = new ArrayList<>();
        this.blackPieces = new ArrayList<>();
        initializeBoard();
    }

    private void initializeBoard() {
        for (int i = 0; i < 8; i++) {
            addPiece(new Pawn(PieceColor.BLACK, new Position(1, i)));
            addPiece(new Pawn(PieceColor.WHITE, new Position(6, i)));
        }

        addPiece(new Rook(PieceColor.BLACK, new Position(0, 0)));
        addPiece(new Rook(PieceColor.BLACK, new Position(0, 7)));
        addPiece(new Rook(PieceColor.WHITE, new Position(7, 0)));
        addPiece(new Rook(PieceColor.WHITE, new Position(7, 7)));

        addPiece(new Knight(PieceColor.BLACK, new Position(0, 1)));
        addPiece(new Knight(PieceColor.BLACK, new Position(0, 6)));
        addPiece(new Knight(PieceColor.WHITE, new Position(7, 1)));
        addPiece(new Knight(PieceColor.WHITE, new Position(7, 6)));

        addPiece(new Bishop(PieceColor.BLACK, new Position(0, 2)));
        addPiece(new Bishop(PieceColor.BLACK, new Position(0, 5)));
        addPiece(new Bishop(PieceColor.WHITE, new Position(7, 2)));
        addPiece(new Bishop(PieceColor.WHITE, new Position(7, 5)));

        addPiece(new Queen(PieceColor.BLACK, new Position(0, 3)));
        addPiece(new Queen(PieceColor.WHITE, new Position(7, 3)));

        addPiece(new King(PieceColor.BLACK, new Position(0, 4)));
        addPiece(new King(PieceColor.WHITE, new Position(7, 4)));
    }

    private void addPiece(Piece piece) {
        Position pos = piece.getPosition();
        grid[pos.getRow()][pos.getCol()] = piece;
        if (piece.getColor() == PieceColor.WHITE) {
            whitePieces.add(piece);
        } else {
            blackPieces.add(piece);
        }
    }

    public Piece getPiece(Position pos) {
        if (!pos.isValid()) return null;
        return grid[pos.getRow()][pos.getCol()];
    }
    
    public Piece getPiece(int row, int col) {
        if (row < 0 || row >= 8 || col < 0 || col >= 8) return null;
        return grid[row][col];
    }

    // this method returns all legal moves for a given piece, considering checks.
    public List<Position> getLegalMoves(Piece piece) {
        List<Position> pseudoLegalMoves = piece.getLegalMoves(this);
        List<Position> safeMoves = new ArrayList<>();

        for (Position dest : pseudoLegalMoves) {
            // Extra Check for Castling
            if (piece instanceof King && Math.abs(piece.getPosition().getCol() - dest.getCol()) == 2) {
                if (isCheck(piece.getColor())) continue; // Cannot castle out of check
                
                int startCol = piece.getPosition().getCol();
                int endCol = dest.getCol();
                int midCol = (startCol + endCol) / 2;
                Position midPos = new Position(piece.getPosition().getRow(), midCol);
                
                if (isSquareAttacked(midPos, piece.getColor().opponent())) continue; // Cannot castle through check
            }

            Move move = new Move(piece.getPosition(), dest, piece, getPiece(dest));
            if (isMoveSafe(move)) {
                safeMoves.add(dest);
            }
        }
        return safeMoves;
    }

    // simulates a move to check if it leaves the king in check.
    private boolean isMoveSafe(Move move) {
        // Apply move
        Piece piece = move.getPiece();
        Position start = move.getStart();
        Position end = move.getEnd();
        Piece captured = move.getCapturedPiece();
        boolean originalHasMoved = piece.hasMoved();

        // handle simple move
        grid[start.getRow()][start.getCol()] = null;
        grid[end.getRow()][end.getCol()] = piece;
        piece.setPosition(end);
        
        if (captured != null) {
            if (captured.getColor() == PieceColor.WHITE) whitePieces.remove(captured);
            else blackPieces.remove(captured);
        }

        boolean isSafe = !isCheck(piece.getColor());

        // undo move
        piece.setPosition(start);
        grid[start.getRow()][start.getCol()] = piece;
        grid[end.getRow()][end.getCol()] = captured;
        piece.setHasMoved(originalHasMoved);

        if (captured != null) {
            if (captured.getColor() == PieceColor.WHITE) whitePieces.add(captured);
            else blackPieces.add(captured);
        }

        return isSafe;
    }

    public void movePiece(Move move) {
        Piece piece = move.getPiece();
        Position start = move.getStart();
        Position end = move.getEnd();
        Piece captured = move.getCapturedPiece();

        // 1. Remove the piece from its starting position.
        grid[start.getRow()][start.getCol()] = null;

        // 2. If a piece was captured, remove it from the appropriate list.
        if (captured != null) {
            if (captured.getColor() == PieceColor.WHITE) whitePieces.remove(captured);
            else blackPieces.remove(captured);
        }

        // 3. Place the moving piece at the new position and update its state.
        grid[end.getRow()][end.getCol()] = piece;
        piece.setPosition(end);
        piece.setHasMoved(true);

        // 4. Handle pawn promotion if applicable.
        if (piece instanceof Pawn) {
            if ((piece.getColor() == PieceColor.WHITE && end.getRow() == 0) ||
                (piece.getColor() == PieceColor.BLACK && end.getRow() == 7)) {
                Piece queen = new Queen(piece.getColor(), end);
                grid[end.getRow()][end.getCol()] = queen;
                if (piece.getColor() == PieceColor.WHITE) {
                    whitePieces.remove(piece);
                    whitePieces.add(queen);
                } else {
                    blackPieces.remove(piece);
                    blackPieces.add(queen);
                }
            }
        }

        // 5. Handle castling by moving the rook.
        if (piece instanceof King && Math.abs(start.getCol() - end.getCol()) == 2) {
            int row = start.getRow();
            if (end.getCol() > start.getCol()) {
                // Kingside castling: move rook from column 7 to 5.
                Piece rook = grid[row][7];
                grid[row][7] = null;
                grid[row][5] = rook;
                rook.setPosition(new Position(row, 5));
                rook.setHasMoved(true);
            } else {
                // Queenside castling: move rook from column 0 to 3.
                Piece rook = grid[row][0];
                grid[row][0] = null;
                grid[row][3] = rook;
                rook.setPosition(new Position(row, 3));
                rook.setHasMoved(true);
            }
        }
    }

    // Checks if a given square is attacked by any piece of the specified color.
    public boolean isSquareAttacked(Position pos, PieceColor byColor) {
        List<Piece> enemies = (byColor == PieceColor.WHITE) ? whitePieces : blackPieces;
        for (Piece enemy : enemies) {
            for (Position move : enemy.getLegalMoves(this)) {
                if (move.equals(pos)) return true;
            }
        }
        return false;
    }

    // checks if the king of the given color is in check.
    public boolean isCheck(PieceColor color) {
        Position kingPos = findKing(color);
        return kingPos != null && isSquareAttacked(kingPos, color.opponent());
    }

    // checks if the king of the given color is in checkmate.
    public boolean isCheckmate(PieceColor color) {
        if (!isCheck(color)) return false;

        List<Piece> allies = (color == PieceColor.WHITE) ? whitePieces : blackPieces;
        for (Piece ally : allies) {
            if (!getLegalMoves(ally).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // finds the position of the king of the specified color.
    private Position findKing(PieceColor color) {
        List<Piece> allies = (color == PieceColor.WHITE) ? whitePieces : blackPieces;
        for (Piece p : allies) {
            if (p instanceof King) {
                return p.getPosition();
            }
        }
        return null;
    }
}
