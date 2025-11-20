import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ChessGame extends JFrame {

    private Container contents;
    private JButton[][] squares = new JButton[8][8];
    private Color colorBlack = Color.GRAY;
    private Color colorWhite = Color.WHITE;
    
    // Game State
    private String[][] board = new String[8][8];
    private boolean isWhiteTurn = true;
    private int selectedRow = -1;
    private int selectedCol = -1;

    // Unicode Chess Pieces
    private final String W_KING = "\u2654";
    private final String W_QUEEN = "\u2655";
    private final String W_ROOK = "\u2656";
    private final String W_BISHOP = "\u2657";
    private final String W_KNIGHT = "\u2658";
    private final String W_PAWN = "\u2659";
    
    private final String B_KING = "\u265A";
    private final String B_QUEEN = "\u265B";
    private final String B_ROOK = "\u265C";
    private final String B_BISHOP = "\u265D";
    private final String B_KNIGHT = "\u265E";
    private final String B_PAWN = "\u265F";

    public ChessGame() {
        contents = getContentPane();
        contents.setLayout(new GridLayout(8, 8));

        // Initialize Buttons (Grid)
        ButtonHandler buttonHandler = new ButtonHandler();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                squares[i][j] = new JButton();
                if ((i + j) % 2 != 0) {
                    squares[i][j].setBackground(colorBlack);
                } else {
                    squares[i][j].setBackground(colorWhite);
                }
                squares[i][j].setOpaque(true);
                squares[i][j].setBorderPainted(false);
                squares[i][j].setFont(new Font("Serif", Font.BOLD, 40));
                squares[i][j].addActionListener(buttonHandler);
                contents.add(squares[i][j]);
            }
        }

        initializeBoard();
        updateBoardUI();
        
        setTitle("Simple Chess in Java");
        setSize(600, 600);
        setResizable(false);
        setLocationRelativeTo(null); // Center window
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void initializeBoard() {
        // Clear board
        for(int i=0; i<8; i++) for(int j=0; j<8; j++) board[i][j] = null;

        // Black Pieces
        board[0][0] = B_ROOK; board[0][1] = B_KNIGHT; board[0][2] = B_BISHOP; board[0][3] = B_QUEEN;
        board[0][4] = B_KING; board[0][5] = B_BISHOP; board[0][6] = B_KNIGHT; board[0][7] = B_ROOK;
        for (int i = 0; i < 8; i++) board[1][i] = B_PAWN;

        // White Pieces
        board[7][0] = W_ROOK; board[7][1] = W_KNIGHT; board[7][2] = W_BISHOP; board[7][3] = W_QUEEN;
        board[7][4] = W_KING; board[7][5] = W_BISHOP; board[7][6] = W_KNIGHT; board[7][7] = W_ROOK;
        for (int i = 0; i < 8; i++) board[6][i] = W_PAWN;
    }

    private void updateBoardUI() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                squares[i][j].setText(board[i][j]);
            }
        }
    }

    private boolean isWhitePiece(String piece) {
        if(piece == null) return false;
        return piece.equals(W_KING) || piece.equals(W_QUEEN) || piece.equals(W_ROOK) ||
               piece.equals(W_BISHOP) || piece.equals(W_KNIGHT) || piece.equals(W_PAWN);
    }

    private void processMove(int row, int col) {
        // 1. Select a piece
        if (selectedRow == -1) {
            if (board[row][col] != null) {
                if (isWhiteTurn && isWhitePiece(board[row][col]) || 
                   !isWhiteTurn && !isWhitePiece(board[row][col])) {
                    selectedRow = row;
                    selectedCol = col;
                    squares[row][col].setBackground(Color.YELLOW); // Highlight selection
                }
            }
        } 
        // 2. Move the piece
        else {
            // If clicking the same piece, deselect
            if (row == selectedRow && col == selectedCol) {
                resetSelection();
                return;
            }

            // Move Logic
            if (isValidMove(selectedRow, selectedCol, row, col)) {
                // Execute Move
                board[row][col] = board[selectedRow][selectedCol];
                board[selectedRow][selectedCol] = null;
                
                isWhiteTurn = !isWhiteTurn; // Switch turn
                resetSelection();
                updateBoardUI();
            } else {
                // Invalid move, just reset selection
                resetSelection();
            }
        }
    }

    private void resetSelection() {
        if(selectedRow != -1 && selectedCol != -1) {
            // Reset color
            if ((selectedRow + selectedCol) % 2 != 0) {
                squares[selectedRow][selectedCol].setBackground(colorBlack);
            } else {
                squares[selectedRow][selectedCol].setBackground(colorWhite);
            }
        }
        selectedRow = -1;
        selectedCol = -1;
    }

    // --- MOVEMENT LOGIC ---
    private boolean isValidMove(int startR, int startC, int endR, int endC) {
        String piece = board[startR][startC];
        String target = board[endR][endC];

        // Cannot capture own piece
        if (target != null) {
            if (isWhitePiece(piece) && isWhitePiece(target)) return false;
            if (!isWhitePiece(piece) && !isWhitePiece(target)) return false;
        }

        int dRow = Math.abs(endR - startR);
        int dCol = Math.abs(endC - startC);

        // PAWN LOGIC
        if (piece.equals(W_PAWN)) {
            if (startC == endC && target == null) { // Move forward
                if (endR == startR - 1) return true;
                if (startR == 6 && endR == 4 && board[5][startC] == null) return true; // Double move
            }
            if (dCol == 1 && endR == startR - 1 && target != null) return true; // Capture
            return false;
        }
        if (piece.equals(B_PAWN)) {
            if (startC == endC && target == null) { // Move forward
                if (endR == startR + 1) return true;
                if (startR == 1 && endR == 3 && board[2][startC] == null) return true; // Double move
            }
            if (dCol == 1 && endR == startR + 1 && target != null) return true; // Capture
            return false;
        }

        // KNIGHT LOGIC
        if (piece.equals(W_KNIGHT) || piece.equals(B_KNIGHT)) {
            return (dRow == 2 && dCol == 1) || (dRow == 1 && dCol == 2);
        }

        // ROOK LOGIC
        if (piece.equals(W_ROOK) || piece.equals(B_ROOK)) {
            return (startR == endR || startC == endC) && isPathClear(startR, startC, endR, endC);
        }

        // BISHOP LOGIC
        if (piece.equals(W_BISHOP) || piece.equals(B_BISHOP)) {
            return (dRow == dCol) && isPathClear(startR, startC, endR, endC);
        }

        // QUEEN LOGIC
        if (piece.equals(W_QUEEN) || piece.equals(B_QUEEN)) {
            return ((startR == endR || startC == endC) || (dRow == dCol)) && isPathClear(startR, startC, endR, endC);
        }

        // KING LOGIC
        if (piece.equals(W_KING) || piece.equals(B_KING)) {
            return dRow <= 1 && dCol <= 1;
        }

        return false;
    }

    private boolean isPathClear(int startR, int startC, int endR, int endC) {
        int deltaR = Integer.compare(endR, startR);
        int deltaC = Integer.compare(endC, startC);

        int currR = startR + deltaR;
        int currC = startC + deltaC;

        while (currR != endR || currC != endC) {
            if (board[currR][currC] != null) return false;
            currR += deltaR;
            currC += deltaC;
        }
        return true;
    }

    private class ButtonHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    if (source == squares[i][j]) {
                        processMove(i, j);
                        return;
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        new ChessGame();
    }
}
