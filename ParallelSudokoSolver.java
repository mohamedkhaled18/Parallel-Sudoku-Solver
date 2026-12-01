package Project;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.ArrayList;
import java.util.List;

public class ParallelSudokoSolver implements SudokoSolver {

    private static class SudokuTask extends RecursiveTask<SudokoBoard> {

        private SudokoBoard board;
        private int depth;
        private int threshold;

        public SudokuTask(SudokoBoard board, int depth, int threshold) {
            this.depth = depth;
            this.board = board;
            this.threshold = threshold;
        }

        @Override
        protected SudokoBoard compute() {
            // Sequential
            if (threshold <= depth) {
                return new SequentialSudokoSolver(board).solve();
            }

            int[] found_empty = board.isEmpty();

            if (found_empty == null)
                return board;

            int row = found_empty[0], col = found_empty[1];

            List<SudokuTask> tasks = new ArrayList<SudokuTask>();

            for (int n = 1; n <= 9; n++) {
                if (board.isValid(row, col, n)) {
                    SudokoBoard newBoard = board.clone();
                    newBoard.set(row, col, n);

                    SudokuTask task = new SudokuTask(newBoard, depth + 1, threshold);
                    tasks.add(task);
                }
            }

            for (SudokuTask task : tasks) {
                task.fork();
            }

            for (SudokuTask task : tasks) {
                SudokoBoard result = task.join();
                if (result != null)
                    return result;
            }

            return null;
        }
    }

    private SudokoBoard board;
    private int threshold;

    public ParallelSudokoSolver(SudokoBoard board, int threshold) {
        this.board = board;
        this.threshold = threshold;
    }

    @Override
    public SudokoBoard solve() {

        if (threshold == 0) {
            return new SequentialSudokoSolver(board).solve();
        }

        ForkJoinPool pool = new ForkJoinPool();

        try {
            SudokuTask task = new SudokuTask(board, 0, threshold);
            return pool.invoke(task);
        } finally {
            pool.shutdown();
        }
    }
}
