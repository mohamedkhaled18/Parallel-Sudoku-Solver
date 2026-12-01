package Project;


public class SequentialSudokoSolver implements SudokoSolver {

    private SudokoBoard board;

    public SequentialSudokoSolver(SudokoBoard board) {
        this.board = board;
    }

    public SudokoBoard solve() {

        int[] found_empty = board.isEmpty();
        
        if (found_empty == null) return board;
        
        int row = found_empty[0], col = found_empty[1];
        
        for (int n = 1; n <= 9; n++) {
            if (board.isValid(row, col, n)) {
                board.set(row, col, n);
                if (solve() != null) return board;
            }
        }
        board.set(row, col, 0);
        return null;
    }
        
    public SudokoBoard sequentialSolver() {
        return this.solve();
    }
}