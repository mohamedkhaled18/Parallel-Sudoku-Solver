package Project.src.Solver;

import java.util.concurrent.atomic.AtomicBoolean;

import Project.src.SudokoBoard;

public class SequentialSudokoSolver implements SudokoSolverInterface {

    private SudokoBoard board;
    private AtomicBoolean solved;

    public SequentialSudokoSolver(SudokoBoard board) {
        this(board, new AtomicBoolean(false));
    }

    public SequentialSudokoSolver(SudokoBoard board, AtomicBoolean solved) {
        this.board = board;
        this.solved = solved;
    }

    public SudokoBoard solve() {

        if (solved.get())
            return null;

        int[] found_empty = board.isEmpty();

        if (found_empty == null) {
            solved.set(true);
            return board;
        }

        int row = found_empty[0], col = found_empty[1];

        for (int n = 1; n <= 9; n++) {
            if (solved.get())
                return null;

            if (board.isValid(row, col, n)) {
                board.set(row, col, n);
                if (solve() != null) {
                    return board;
                }
            }
        }
        board.set(row, col, 0);
        return null;
    }
}