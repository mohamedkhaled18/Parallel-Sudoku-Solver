# Parallel Sudoku Solver

A Java-based Sudoku solver implementing sequential backtracking and parallel search using the Fork/Join framework.

## Features

- Sequential Sudoku solving using recursive backtracking.
- Parallel Sudoku solving using Java Fork/Join.
- Configurable task-splitting thresholds.
- Independent board copies using deep cloning.
- Early termination after finding a solution.
- Sudoku board validation.
- Sudoku puzzle generation.
- Graphical user interface built with Java Swing.
- Performance benchmarking and speedup comparison.

## Technologies Used

- Java
- Fork/Join Framework
- Java Swing
- AtomicBoolean
- System.nanoTime()

## Project Structure

- `SudokoBoard`: Sudoku board representation and validation.
- `SudokoSolverInterface`: Common solver interface.
- `SequentialSudokoSolver`: Sequential backtracking implementation.
- `ParallelSudokoSolver`: Parallel Fork/Join implementation.
- `SudokoIO`: Puzzle file loading.
- `SudokuGUI`: Graphical user interface.
- `ExperimentRunner`: Performance and correctness testing.
- `Tests`: Sudoku puzzle input files.

## How to Run

1. Open the project in a Java IDE.
2. Ensure the project source files and test puzzle files are available.
3. Run `SudokuGUI` to use the graphical interface.
4. Run `ExperimentRunner` to execute correctness tests and performance benchmarks.

## Performance Evaluation

The benchmark compares sequential and parallel execution using multiple Sudoku puzzles and different parallelization thresholds.

For detailed experimental results, methodology, and analysis, see [Project Report](projectReport.md).

## Project Report

The complete project report is provided separately in [Project Report](projectReport.md).