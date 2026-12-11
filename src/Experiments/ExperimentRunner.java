
package Project.src.Experiments;

import Project.src.Solver.SequentialSudokoSolver;
import Project.src.SudokoBoard;
import Project.src.SudokoIO;
import Project.src.Solver.ParallelSudokoSolver;

import java.io.IOException;

public class ExperimentRunner {

    private static final int WARMUP_RUNS = 10;
    private static final int TEST_RUNS = 50;

    private static final int[] THRESHOLDS = { 1, 2, 3 };

    private static final String[] PUZZLES = {
            "Project/Tests/easy.txt",
            "Project/Tests/medium.txt",
            "Project/Tests/hard.txt"
    };

    private static void verifySolution(SudokoBoard solution, String solverName) {

        if (solution == null) {
            throw new RuntimeException(solverName + " returned null!");
        }

        if (!solution.isComplete()) {
            throw new RuntimeException(solverName + " returned incomplete solution!");
        }

        if (!solution.isBoardValid()) {
            throw new RuntimeException(solverName + " returned invalid solution!");
        }
    }

    private static void verifyCorrectness(SudokoBoard original) {

        System.out.println("\nCorrectness Verification:");

        SudokoBoard sequentialBoard = original.clone();

        SudokoBoard sequentialSolution = new SequentialSudokoSolver(sequentialBoard).solve();

        verifySolution(sequentialSolution, "Sequential");

        System.out.println("Sequential: VALID");

        for (int threshold : THRESHOLDS) {

            SudokoBoard parallelBoard = original.clone();

            SudokoBoard parallelSolution = new ParallelSudokoSolver(parallelBoard, threshold).solve();

            verifySolution(parallelSolution, "Parallel (Threshold " + threshold + ")");

            System.out.println("Parallel (Threshold " + threshold + "): VALID");
        }

        System.out.println("All correctness tests passed!");
    }

    private static double runSequential(SudokoBoard original) {

        SudokoBoard board = original.clone();

        long start = System.nanoTime();

        SudokoBoard solution = new SequentialSudokoSolver(board).solve();

        long end = System.nanoTime();

        verifySolution(solution, "Sequential");

        return (end - start) / 1_000_000.0;
    }

    private static double runParallel(
            SudokoBoard original, int threshold) {

        SudokoBoard board = original.clone();

        long start = System.nanoTime();

        SudokoBoard solution = new ParallelSudokoSolver(board, threshold).solve();

        long end = System.nanoTime();

        verifySolution(solution, "Parallel (Threshold " + threshold + ")");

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

    private static double averageParallel(SudokoBoard puzzle, int threshold) {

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
        System.out.println("Warmup runs: " + WARMUP_RUNS);
        System.out.println("Measured runs: " + TEST_RUNS);

        for (String path : PUZZLES) {

            System.out.println("\nPuzzle: " + path);

            try {
                SudokoIO io = new SudokoIO(path);

                SudokoBoard puzzle = new SudokoBoard(io.getBoard());

                verifyCorrectness(puzzle);

                System.out.println("\nPerformance Comparison:");

                double sequentialTime = averageSequential(puzzle);

                System.out.printf("Sequential Average: %.4f ms%n", sequentialTime);

                System.out.println("------------------");

                System.out.printf("%-12s %-18s %-18s%n", "Threshold", "Parallel (ms)", "Speedup");
                
                for (int threshold : THRESHOLDS) {

                    double parallelTime = averageParallel(puzzle, threshold);

                    double speedup = sequentialTime / parallelTime;

                    System.out.printf("%-12d %-18.4f %-18.4f%n", threshold, parallelTime, speedup);
                }

            } catch (IOException | IllegalArgumentException ex) {

                System.out.println(
                        "Could not load puzzle: " + ex.getMessage());
            }
        }
    }
}
