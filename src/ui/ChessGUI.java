package ui;

import model.*;
import util.PieceColor;
import util.Position;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class ChessGUI extends JFrame {
    private final Game game;
    private final SquareButton[][] squares;
    private Position selectedPosition;

    public ChessGUI() {
        this.game = new Game();
        this.squares = new SquareButton[8][8];
        this.selectedPosition = null;

        initializeUI();
        refreshBoard();
    }

    private void initializeUI() {
        setTitle("Java Chess Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLayout(new GridLayout(8, 8));

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                SquareButton button = new SquareButton(r, c);
                button.addActionListener(this::handleSquareClick);
                squares[r][c] = button;
                add(button);
            }
        }
        
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void handleSquareClick(ActionEvent e) {
        SquareButton clickedButton = (SquareButton) e.getSource();
        Position clickedPos = clickedButton.getPosition();

        if (selectedPosition == null) {
            // if no piece is selected, try to select one.
            Piece piece = game.getBoard().getPiece(clickedPos);
            if (piece != null && piece.getColor() == game.getCurrentTurn()) {
                selectedPosition = clickedPos;
                highlightLegalMoves(piece);
            }
        } else {
            // if a piece is already selected, try to move it or change selection.
            if (clickedPos.equals(selectedPosition)) {
                // deselect the piece.
                selectedPosition = null;
                resetHighlights();
            } else {
                // attempt to move the selected piece.
                boolean moved = game.handleMove(selectedPosition, clickedPos);
                if (moved) {
                    selectedPosition = null;
                    resetHighlights();
                    refreshBoard();
                    checkGameState();
                } else {
                    // if the move was invalid, check if we're trying to select another one of our pieces.
                    Piece piece = game.getBoard().getPiece(clickedPos);
                    if (piece != null && piece.getColor() == game.getCurrentTurn()) {
                        selectedPosition = clickedPos;
                        resetHighlights();
                        highlightLegalMoves(piece);
                    } else {
                        // if it's not a valid move or a new selection, just deselect.
                        selectedPosition = null;
                        resetHighlights();
                    }
                }
            }
        }
    }

    private void highlightLegalMoves(Piece piece) {
        List<Position> moves = game.getBoard().getLegalMoves(piece);
        // highlight the selected square.
        squares[piece.getPosition().getRow()][piece.getPosition().getCol()].setBackground(Color.YELLOW);
        
        // highlight possible target squares.
        for (Position pos : moves) {
            squares[pos.getRow()][pos.getCol()].setHighlight(true);
        }
    }

    private void resetHighlights() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                squares[r][c].resetBackground();
            }
        }
    }

    private void refreshBoard() {
        Board board = game.getBoard();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece piece = board.getPiece(r, c);
                if (piece != null) {
                    squares[r][c].setText(getPieceSymbol(piece));
                    // using black text for high contrast on the board squares.
                    squares[r][c].setForeground(Color.BLACK);
                } else {
                    squares[r][c].setText("");
                }
            }
        }
        setTitle("Java Chess Game - " + game.getStatusMessage());
    }
    
    private void checkGameState() {
        if (game.isGameOver()) {
            JOptionPane.showMessageDialog(this, game.getStatusMessage(), "Game Over", JOptionPane.INFORMATION_MESSAGE);
        } else if (game.getStatusMessage().contains("Check!")) {
             // show a message if a king is in check.
             JOptionPane.showMessageDialog(this, game.getStatusMessage(), "Check", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String getPieceSymbol(Piece piece) {
        // uses unicode chess symbols to represent pieces.
        if (piece.getColor() == PieceColor.WHITE) {
            if (piece instanceof King) return "\u2654"; // white king
            if (piece instanceof Queen) return "\u2655"; // white queen
            if (piece instanceof Rook) return "\u2656"; // white rook
            if (piece instanceof Bishop) return "\u2657"; // white bishop
            if (piece instanceof Knight) return "\u2658"; // white knight
            if (piece instanceof Pawn) return "\u2659"; // white pawn
        } else {
            if (piece instanceof King) return "\u265A"; // black king
            if (piece instanceof Queen) return "\u265B"; // black queen
            if (piece instanceof Rook) return "\u265C"; // black rook
            if (piece instanceof Bishop) return "\u265D"; // black bishop
            if (piece instanceof Knight) return "\u265E"; // black knight
            if (piece instanceof Pawn) return "\u265F"; // black pawn
        }
        return "?";
    }
}
