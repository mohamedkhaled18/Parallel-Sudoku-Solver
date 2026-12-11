# Parallel Sudoku Solver
## Project Report

## 1. Introduction

Sudoku is a logic-based puzzle played on a 9×9 grid. The objective is to fill all empty cells with digits from 1 to 9 while satisfying three constraints:

- Each row must contain unique digits.
- Each column must contain unique digits.
- Each 3×3 subgrid must contain unique digits.

This project implements and compares two Sudoku-solving approaches: a sequential backtracking algorithm and a parallel algorithm using Java's Fork/Join framework.

The sequential solver explores possible values recursively until it finds a valid solution or determines that no solution exists. The parallel solver divides the search space into independent tasks, allowing different branches to be explored concurrently.

The project also includes a graphical user interface and a Sudoku puzzle generator. Performance experiments are conducted using Easy, Medium, and Hard puzzles to evaluate the effect of parallel execution and task-splitting thresholds.

## 2. Project Objectives

The main objectives of this project are:

1. Implement a Sudoku board with validation mechanisms.
2. Develop a sequential Sudoku solver using backtracking.
3. Develop a parallel Sudoku solver using Java's Fork/Join framework.
4. Divide the search space into independent tasks using board cloning.
5. Implement early termination when a valid solution is found.
6. Investigate the effect of task-splitting thresholds on performance.
7. Compare sequential and parallel execution using puzzles of different difficulty levels.
8. Implement a graphical user interface for interacting with Sudoku puzzles.
9. Provide a Sudoku puzzle generator.

## 3. System Design and Architecture

The project follows an object-oriented design. Its main components are separated according to their responsibilities.

### 3.1 SudokoBoard

The `SudokoBoard` class represents the Sudoku grid.

Its main responsibilities include:

- Storing the 9×9 Sudoku grid.
- Checking whether a value can be placed in a specific cell.
- Finding the next empty cell.
- Checking whether the board is valid.
- Determining whether the puzzle is complete.
- Creating independent copies of the board through deep cloning.

The class validates board dimensions and ensures that cell values are between 0 and 9. Zero represents an empty cell.

### 3.2 SudokoSolverInterface

The `SudokoSolverInterface` defines a common interface for the solving algorithms.

It provides a `solve()` method that returns a solved `SudokoBoard` or `null` if no solution exists.

This allows both solver implementations to follow the same interface.

### 3.3 SequentialSudokoSolver

This class implements the sequential backtracking algorithm.

It recursively explores possible values for empty cells and returns a solution when one is found.

### 3.4 ParallelSudokoSolver

This class implements the parallel solving algorithm using Java's Fork/Join framework.

It divides the search space into independent tasks and uses a configurable threshold to control how deeply the search is parallelized.

### 3.5 SudokoIO

The `SudokoIO` class handles loading Sudoku puzzles from files and retrieving board data.

It checks the input format, ensures that the expected number of integer values is provided, and rejects values outside the range from 0 to 9.

### 3.6 SudokuGUI

The `SudokuGUI` class provides a graphical interface using Java Swing.

It allows users to:

- Enter Sudoku values.
- Load puzzles from files.
- Clear the board.
- Generate Sudoku puzzles.
- Solve puzzles using either the sequential or parallel solver.
- Display the resulting solution.

Newly filled cells are visually distinguished from the original puzzle values.

### 3.7 ExperimentRunner

The `ExperimentRunner` class is responsible for evaluating the sequential and parallel implementations.

It performs correctness verification, runs multiple puzzles using different thresholds, measures execution time, and calculates speedup values.

## 4. Sudoku Validation

A valid Sudoku board must satisfy the following conditions:

1. No repeated non-zero value exists in the same row.
2. No repeated non-zero value exists in the same column.
3. No repeated non-zero value exists in the same 3×3 subgrid.
4. Every cell must contain a value between 0 and 9.

The `isValid()` method checks whether a candidate value can be placed in a specific cell without violating Sudoku rules.

The `isBoardValid()` method checks the board for conflicting values.

The `isComplete()` method determines whether the board contains no empty cells and remains valid.

These validation mechanisms are used to ensure that returned solutions satisfy the Sudoku constraints.

## 5. Sequential Algorithm

### 5.1 Backtracking Approach

The sequential solver uses recursive backtracking.

The algorithm follows these steps:

1. Find an empty cell.
2. Try candidate values from 1 to 9.
3. Check whether each candidate satisfies the Sudoku constraints.
4. If a candidate is valid, place it in the cell.
5. Recursively solve the remaining puzzle.
6. If the recursive call fails, reset the cell to zero and try another candidate.
7. If no empty cells remain, return the completed board.

If all candidates fail for a particular cell, the algorithm returns to the previous recursive call and explores another possibility.

### 5.2 Pseudocode

```text
SOLVE(board):

    cell = find an empty cell

    if no empty cell exists:
        return board

    for value from 1 to 9:

        if value is valid for the cell:

            place value in the cell

            if SOLVE(board) returns a solution:
                return board

            reset the cell to 0

    return null
```

### 5.3 Characteristics

The sequential algorithm explores one branch at a time.

Its main advantage is low execution overhead because it does not create parallel tasks or manage multiple threads.

However, its execution time can increase for difficult puzzles that require extensive backtracking.

## 6. Parallel Algorithm

### 6.1 Fork/Join Framework

The parallel solver uses Java's `ForkJoinPool` and `RecursiveTask` classes.

The Fork/Join framework allows a computational problem to be divided into smaller independent tasks.

In this project, each task represents a possible branch of the Sudoku search tree.

When an empty cell is found, the solver:

1. Finds valid candidate values.
2. Creates a separate board copy for each valid candidate.
3. Places the candidate value in its corresponding copy.
4. Creates a new `SudokuTask` for each branch.
5. Forks the generated tasks so they can execute concurrently.
6. Joins the tasks to collect their results.

The first valid solution found is returned.

### 6.2 Task Splitting

The solver uses a configurable threshold to control task creation.

Each task maintains its current search depth.

When the current depth reaches the configured threshold, the task stops creating additional parallel tasks and switches to the sequential solver.

The experiments use three threshold values:

- **Threshold = 1:** Parallel task creation is limited to the first branching level.
- **Threshold = 2:** Parallel task creation can continue for two branching levels.
- **Threshold = 3:** Parallel task creation can continue for three branching levels.

A smaller threshold generally reduces task creation overhead, while a larger threshold may expose more parallelism. The best choice depends on the puzzle and the overhead associated with task scheduling.

### 6.3 Board Cloning

Each parallel branch must operate on an independent board.

If multiple tasks shared the same mutable board, one task could overwrite another task's changes, causing race conditions and incorrect results.

To avoid this problem, the solver creates a deep copy of the board using the `clone()` method before assigning a candidate value to a new branch.

Each task therefore works on its own independent board state.

### 6.4 Early Termination

The parallel solver uses an `AtomicBoolean` named `solved` as a shared solution flag.

When a task finds a complete valid solution, it sets the flag to `true`.

Other tasks periodically check this flag. If another task has already found a solution, unnecessary computation can be stopped.

The atomic variable provides safe visibility of the shared flag across multiple threads.

Forked tasks are joined before the parent task completes so that their results can be collected.

### 6.5 Parallel Algorithm Pseudocode

```text
COMPUTE(board, depth):

    if a solution has already been found:
        return null

    if depth >= threshold:
        return SEQUENTIAL_SOLVE(board)

    cell = find an empty cell

    if no empty cell exists:
        mark solution as found
        return board

    tasks = empty list

    for each valid candidate:

        if a solution has already been found:
            stop generating tasks

        create a deep copy of the board
        place the candidate in the copied board
        create a new task with depth + 1
        add the task to the list

    fork generated tasks

    for each task:

        result = join the task

        if a solution is found:
            save the result

    return the solution if one was found
```

## 7. Performance Experiments

### 7.1 Experimental Setup

The performance evaluation compares the sequential solver with the parallel solver using three Sudoku puzzles:

- Easy
- Medium
- Hard

The parallel solver is tested using three different thresholds:

- Threshold = 1
- Threshold = 2
- Threshold = 3

The benchmark configuration is:

| Parameter | Value |
|---|---:|
| Warm-up runs | 10 |
| Measured runs | 50 |
| Number of puzzles | 3 |
| Parallel thresholds | 1, 2, 3 |

Average execution time is measured in milliseconds.

For each puzzle and solver configuration, 10 warm-up runs are performed before 50 measured runs. Warm-up runs are excluded from the final average to reduce the influence of Java Virtual Machine initialization and Just-In-Time (JIT) compilation.

A fresh copy of the original board is created before each solving attempt. Board cloning is performed before starting the timer so that the benchmark focuses on the solving process.

The measured parallel execution time includes the overhead incurred by the parallel solver during the timed operation.

### 7.2 Performance Results

The following table presents the benchmark results.

| Puzzle | Sequential (ms) | Parallel T=1 (ms) | Parallel T=2 (ms) | Parallel T=3 (ms) |
|---|---:|---:|---:|---:|
| Easy | 0.0076 | 0.1878 | 0.2218 | 0.2388 |
| Medium | 0.1444 | 0.6344 | 0.4556 | 0.5280 |
| Hard | 0.4310 | 0.4223 | 0.5114 | 0.7282 |

### 7.3 Speedup Results

Speedup is calculated using the following formula:

\[
Speedup = \frac{Sequential\ Time}{Parallel\ Time}
\]

A speedup greater than 1 indicates that the parallel implementation is faster. A value below 1 indicates that the sequential implementation is faster.

| Puzzle | Threshold 1 | Threshold 2 | Threshold 3 |
|---|---:|---:|---:|
| Easy | 0.0406x | 0.0343x | 0.0319x |
| Medium | 0.2276x | 0.3169x | 0.2734x |
| Hard | 1.0206x | 0.8428x | 0.5918x |

### 7.4 Results Analysis

The experimental results demonstrate that parallel execution does not always outperform sequential execution.

**Easy Puzzle**

The sequential solver achieved the best performance. The puzzle requires relatively little computation, so the overhead of creating and scheduling parallel tasks is greater than the time saved through parallel execution.

**Medium Puzzle**

The sequential solver also performed better. Although this puzzle requires more computation than the Easy puzzle, the parallelization overhead still outweighs the benefits.

**Hard Puzzle**

The parallel solver with threshold 1 achieved a slightly better result than the sequential solver, with a speedup of approximately 1.02x. The difference is small, indicating that both approaches have nearly identical performance for this puzzle.

### 7.5 Threshold Analysis

The results show that threshold selection has a significant impact on parallel performance.

Threshold 1 achieved the best parallel performance for the Hard puzzle.

Increasing the threshold did not necessarily improve performance. Creating additional levels of parallel tasks introduces scheduling and synchronization overhead.

Therefore, the optimal threshold depends on the complexity of the puzzle and the amount of work available in each search branch.

### 7.6 Overall Performance Conclusion

The experiments demonstrate that parallel processing is most beneficial when the problem contains enough computational work to compensate for parallelization overhead.

For Easy and Medium puzzles, sequential execution is more efficient.

For the Hard puzzle, parallel execution with threshold 1 achieved a small performance improvement.

The results also show that choosing an appropriate task-splitting threshold is important for achieving good performance.

## 8. Testing and Correctness

Several tests are used to verify the correctness and reliability of the implementation.

### 8.1 Puzzle Solving Tests

The sequential and parallel solvers are tested using Easy, Medium, and Hard puzzles.

The experiment runner verifies that each returned solution:

- Is not `null`.
- Contains no empty cells.
- Satisfies the Sudoku validation rules.

The parallel solver is also tested with all three configured thresholds.

### 8.2 Unsolvable Puzzle Test

An unsolvable puzzle is used to verify that both implementations correctly detect the absence of a solution.

| Solver | Expected Result | Actual Result |
|---|---|---|
| Sequential | null | null |
| Parallel | null | null |

Both solvers correctly return `null`.

### 8.3 Input Preservation Test

The project uses board cloning to prevent modifications to the original puzzle during solving.

The original input is compared with the stored input after both solvers have executed.

```text
Original input unchanged: true
```

This confirms that the solving operations do not modify the original input board.

### 8.4 Board Validation Tests

The board validation mechanisms check:

- Row constraints.
- Column constraints.
- 3×3 subgrid constraints.
- Valid cell values.
- Correct board dimensions.

These checks prevent invalid Sudoku configurations from being accepted as valid puzzles.

## 9. Graphical User Interface

The project includes a graphical interface implemented using Java Swing.

The interface provides a 9×9 Sudoku grid and allows users to interact with puzzles.

Its main features include:

- Manual puzzle entry.
- Loading puzzles from files.
- Clearing the grid.
- Generating Sudoku puzzles.
- Solving using the sequential algorithm.
- Solving using the parallel algorithm.
- Displaying the completed solution.
- Visually distinguishing newly filled cells from the original puzzle values.

The GUI provides a simple way to demonstrate the project functionality and interact with both solving approaches.

## 10. Conclusion

This project implements two Sudoku-solving approaches: sequential backtracking and parallel processing using Java's Fork/Join framework.

The sequential implementation provides a straightforward and efficient solution for simpler puzzles, while the parallel implementation divides the search space into independent tasks to improve performance on more computationally demanding puzzles.

Deep cloning ensures that parallel tasks operate on independent board states, preventing unwanted interference between tasks. The use of `AtomicBoolean` allows the solver to stop unnecessary computation after a solution has been found.

The performance experiments showed that parallel execution is not always faster. For Easy and Medium puzzles, sequential execution performed better because parallelization overhead exceeded the benefits. For the Hard puzzle, the parallel solver with threshold 1 achieved a small speedup of approximately 1.02x.

Overall, the project demonstrates the practical application of recursion, backtracking, task decomposition, concurrency, synchronization, and performance evaluation in Java.

## 11. Technologies Used

- **Programming Language:** Java
- **Concurrency Framework:** Java Fork/Join Framework
- **GUI Framework:** Java Swing
- **Data Structures:** Two-dimensional arrays
- **Algorithms:** Recursive Backtracking and Parallel Search
- **Synchronization:** AtomicBoolean
- **Performance Measurement:** System.nanoTime()</code>