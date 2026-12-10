
package Project.Experiments;

import Project.SudokoBoard;
import Project.SudokoIO;
import Project.Solver.SequentialSudokoSolver;
import Project.Solver.ParallelSudokoSolver;

import java.io.IOException;
import java.util.Locale;

public class ExperimentRunner {

    private static final int WARMUP_RUNS = 10;
    private static final int TEST_RUNS = 50;

    private static final int[] THRESHOLDS = { 1, 2, 3 };

    private static final String[] PUZZLES = {
            "Project/Tests/easy.txt",
            "Project/Tests/medium.txt",
            "Project/Tests/hard.txt",
            "Project/Tests/extreme.txt"
    };

    private static double runSequential(SudokoBoard original) {

        SudokoBoard board = original.clone();

        long start = System.nanoTime();

        SudokoBoard solution = new SequentialSudokoSolver(board).solve();

        long end = System.nanoTime();

        if (solution == null || !solution.isComplete()) {
            throw new RuntimeException(
                    "Sequential solver failed!");
        }

        return (end - start) / 1_000_000.0;
    }

    private static double runParallel(
            SudokoBoard original, int threshold) {

        SudokoBoard board = original.clone();

        long start = System.nanoTime();

        SudokoBoard solution = new ParallelSudokoSolver(board, threshold).solve();

        long end = System.nanoTime();

        if (solution == null || !solution.isComplete()) {
            throw new RuntimeException(
                    "Parallel solver failed! Threshold: " + threshold);
        }

        return (end - start) / 1_000_000.0;
    }

    private static double averageSequential(SudokoBoard puzzle) {

        double total = 0;

        for (int i = 0; i < WARMUP_RUNS; i++) {
            runSequential(puzzle);
        }

        for (int i = 0; i < TEST_RUNS; i++) {
            total += runSequential(puzzle);
        }

        return total / TEST_RUNS;
    }

    private static double averageParallel(
            SudokoBoard puzzle, int threshold) {

        double total = 0;

        for (int i = 0; i < WARMUP_RUNS; i++) {
            runParallel(puzzle, threshold);
        }

        for (int i = 0; i < TEST_RUNS; i++) {
            total += runParallel(puzzle, threshold);
        }

        return total / TEST_RUNS;
    }

    public static void main(String[] args) {

        System.out.println("Sudoku Benchmark:");
        System.out.println("warmup runs: " + WARMUP_RUNS);
        System.out.println("measured runs: " + TEST_RUNS);

        for (String path : PUZZLES) {

            System.out.println("\npuzzle: " + path);

            try {
                SudokoIO io = new SudokoIO(path);
                SudokoBoard puzzle = new SudokoBoard(io.getBoard());

                double sequentialTime = averageSequential(puzzle);

                System.out.printf(
                        Locale.US,
                        "Sequential Average: %.4f ms%n",
                        sequentialTime);

                System.out.println("------------------");

                System.out.printf(
                        "%-12s %-18s %-18s%n",
                        "Threshold",
                        "Parallel (ms)",
                        "Speedup");

                for (int threshold : THRESHOLDS) {

                    double parallelTime = averageParallel(puzzle, threshold);

                    double speedup = sequentialTime / parallelTime;

                    System.out.printf(
                            Locale.US,
                            "%-12d %-18.4f %-18.4f%n",
                            threshold,
                            parallelTime,
                            speedup);
                }
            } catch (IOException | IllegalArgumentException ex) {
                System.out.println(
                        "Could not load puzzle: " + ex.getMessage());
            }
        }
    }
}
