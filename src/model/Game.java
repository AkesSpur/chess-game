package model;

import util.PieceColor;
import util.Position;
import java.util.List;

public class Game {
    private final Board board;
    private PieceColor currentTurn;
    private boolean isGameOver;
    private String statusMessage;

    public Game() {
        this.board = new Board();
        this.currentTurn = PieceColor.WHITE;
        this.isGameOver = false;
        this.statusMessage = "White's Turn";
    }

    public Board getBoard() {
        return board;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public boolean handleMove(Position start, Position end) {
        if (isGameOver) return false;

        Piece piece = board.getPiece(start);
        if (piece == null || piece.getColor() != currentTurn) {
            return false; 
        }

        // validate the move
        List<Position> legalMoves = board.getLegalMoves(piece);
        if (!legalMoves.contains(end)) {
            return false; 
        }

        // execute the move
        Move move = new Move(start, end, piece, board.getPiece(end));
        board.movePiece(move);

        // switch turns
        currentTurn = currentTurn.opponent();

        // update game state
        if (board.isCheck(currentTurn)) {
            if (board.isCheckmate(currentTurn)) {
                isGameOver = true;
                statusMessage = (currentTurn == PieceColor.WHITE ? "Black" : "White") + " Wins by Checkmate!";
            } else {
                statusMessage = (currentTurn == PieceColor.WHITE ? "White" : "Black") + " is in Check!";
            }
        } else {
            // Check for stalemate could be added here, but checkmate is the requirement
            statusMessage = (currentTurn == PieceColor.WHITE ? "White" : "Black") + "'s Turn";
        }

        return true;
    }
}
