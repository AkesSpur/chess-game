package ui;

import util.Position;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Font;

public class SquareButton extends JButton {
    private final int row;
    private final int col;

    public SquareButton(int row, int col) {
        this.row = row;
        this.col = col;
        this.setFont(new Font("Serif", Font.PLAIN, 40));
        this.setFocusPainted(false);
        resetBackground();
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Position getPosition() {
        return new Position(row, col);
    }

    public void resetBackground() {
        if ((row + col) % 2 == 0) {
            this.setBackground(new Color(240, 217, 181)); // a light square color (beige).
        } else {
            this.setBackground(new Color(181, 136, 99));  // a dark square color (brown).
        }
    }
    
    public void setHighlight(boolean highlight) {
        if (highlight) {
            this.setBackground(new Color(100, 255, 100)); // greenish for valid moves.
        } else {
            resetBackground();
        }
    }
}
