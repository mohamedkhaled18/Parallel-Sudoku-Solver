package Project.src.Solver;

import java.util.concurrent.atomic.AtomicBoolean;

import Project.src.SudokoBoard;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.ArrayList;
import java.util.List;

public class ParallelSudokoSolver implements SudokoSolverInterface {

    private static class SudokuTask extends RecursiveTask<SudokoBoard> {

        private SudokoBoard board;
        private int depth;
        private int threshold;
        private AtomicBoolean solved;

        public SudokuTask(SudokoBoard board, int depth, int threshold, AtomicBoolean solved) {
            this.depth = depth;
            this.board = board;
            this.threshold = threshold;
            this.solved = solved;
        }

        @Override
        protected SudokoBoard compute() {

            if (solved.get())
                return null;

            if (threshold <= depth) {
                return new SequentialSudokoSolver(board, solved).solve();
            }

            int[] found_empty = board.isEmpty();

            if (found_empty == null) {
                solved.set(true);
                return board;
            }

            int row = found_empty[0], col = found_empty[1];

            List<SudokuTask> tasks = new ArrayList<SudokuTask>();

            for (int n = 1; n <= 9; n++) {
                if (solved.get()) {
                    return null;
                }

                if (board.isValid(row, col, n)) {
                    SudokoBoard newBoard = board.clone();
                    newBoard.set(row, col, n);

                    SudokuTask task = new SudokuTask(newBoard, depth + 1, threshold, solved);
                    tasks.add(task);
                }
            }

            for (SudokuTask task : tasks) {
                task.fork();
            }

            SudokoBoard solution = null;

            for (SudokuTask task : tasks) {
                SudokoBoard result = task.join();

                if (result != null && solution == null) {
                    solution = result;
                }
            }

            return solution;
        }
    }

    private SudokoBoard board;
    private int threshold;

    public ParallelSudokoSolver(SudokoBoard board, int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative");
        }
        this.board = board;
        this.threshold = threshold;
    }

    @Override
    public SudokoBoard solve() {
        AtomicBoolean solved = new AtomicBoolean(false);

        if (threshold == 0) {
            return new SequentialSudokoSolver(board, solved).solve();
        }

        ForkJoinPool pool = new ForkJoinPool();

        try {
            SudokuTask task = new SudokuTask(board, 0, threshold, solved);
            return pool.invoke(task);
        } finally {
            pool.shutdown();
        }
    }
}
