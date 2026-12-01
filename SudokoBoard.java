package Project;

public class SudokoBoard {

    private int[][] board;
    public static final int TOTALROWS = 9;
    public static final int TOTALCOLS = 9;

    public SudokoBoard(int[][] board) {
        if (board == null || board.length != TOTALROWS) {
            throw new IllegalArgumentException("Invalid Sudoku dimensions!");
        }

        for (int i = 0; i < TOTALROWS; i++) {
            if (board[i] == null || board[i].length != TOTALCOLS) {
                throw new IllegalArgumentException("Invalid Sudoku dimensions!");
            }

            for (int j = 0; j < TOTALCOLS; j++) {
                if (board[i][j] < 0 || board[i][j] > 9) {
                    throw new IllegalArgumentException("Invalid Sudoku value!");
                }
            }
        }

        this.board = board;

        if (!isBoardValid()) {
            throw new IllegalArgumentException("Invalid Sudoku puzzle!");
        }
    }

    public int get(int row, int col) {
        return this.board[row][col];
    }

    public void set(int row, int col, int value) {
        this.board[row][col] = value;
    }

    public boolean isValid(int row, int col, int value) {

        // Iteration Row
        for (int i = 0; i < TOTALCOLS; i++) {
            if (this.board[row][i] == value && i != col)
                return false;
        }

        // Iteration Col
        for (int j = 0; j < TOTALROWS; j++) {
            if (this.board[j][col] == value && j != row)
                return false;
        }

        // Iteration in the same grid
        int start_box_X = col / 3;
        int start_box_Y = row / 3;

        for (int i = start_box_Y * 3; i < start_box_Y * 3 + 3; i++) {
            for (int j = start_box_X * 3; j < start_box_X * 3 + 3; j++) {
                if (this.board[i][j] == value && (i != row || j != col))
                    return false;
            }
        }
        return true;
    }

    public int[] isEmpty() {
        // Not empty only
        for (int i = 0; i < TOTALROWS; i++) {
            for (int j = 0; j < TOTALCOLS; j++) {
                if (board[i][j] == 0) {
                    int[] position = { i, j };
                    return position;
                }
            }
        }
        return null;
    }

    public boolean isComplete() {
        return this.isEmpty() == null && this.isBoardValid();
    }

    public boolean isBoardValid() {
        int temp;
        for (int i = 0; i < TOTALROWS; i++) {
            for (int j = 0; j < TOTALCOLS; j++) {
                if (board[i][j] != 0) {
                    temp = board[i][j];
                    board[i][j] = 0;

                    if (!isValid(i, j, temp)) {
                        board[i][j] = temp;
                        return false;
                    }

                    board[i][j] = temp;
                }
            }
        }
        return true;
    }

    public int[][] getBoard() {
        return board;
    }

    @Override
    public SudokoBoard clone() {
        int[][] copy = new int[TOTALROWS][];

        for (int i = 0; i < TOTALROWS; i++) {
            copy[i] = board[i].clone();
        }

        return new SudokoBoard(copy);
    }

}
