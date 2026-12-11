
package Project.src;

import javax.swing.*;

import Project.src.Solver.ParallelSudokoSolver;
import Project.src.Solver.SequentialSudokoSolver;

import java.awt.*;
import java.io.*;

public class SudokuGUI extends JFrame {

    private JTextField[][] cells = new JTextField[SudokoBoard.TOTALROWS][SudokoBoard.TOTALCOLS];
    private SudokoBoard puzzle = null;

    private void displaySolution(SudokoBoard solution) {
        System.out.println();
        for (int i = 0; i < SudokoBoard.TOTALROWS; i++) {
            for (int j = 0; j < SudokoBoard.TOTALCOLS; j++) {

                int number = solution.get(i, j);

                cells[i][j].setText(number == 0 ? "" : String.valueOf(number));

                if (puzzle.get(i, j) == 0) {
                    cells[i][j].setForeground(Color.BLUE);
                } else {
                    cells[i][j].setForeground(Color.BLACK);
                }
            }
        }
    }

    private void displayPuzzle(SudokoBoard board) {

        for (int i = 0; i < SudokoBoard.TOTALROWS; i++) {
            for (int j = 0; j < SudokoBoard.TOTALCOLS; j++) {

                int number = board.get(i, j);

                cells[i][j].setText(
                        number == 0 ? "" : String.valueOf(number));

                cells[i][j].setForeground(Color.BLACK);
            }
        }
    }

    private boolean isValidCell(String cell) {
        return cell.length() == 1 && cell.charAt(0) >= '1' && cell.charAt(0) <= '9';
    }

    private boolean isGUIBoardValid() {
        int[][] values = new int[SudokoBoard.TOTALROWS][SudokoBoard.TOTALCOLS];
        boolean isBoardWritten = false;

        for (int i = 0; i < SudokoBoard.TOTALROWS; i++) {
            for (int j = 0; j < SudokoBoard.TOTALCOLS; j++) {
                String cell = cells[i][j].getText().trim();

                if (cell.isEmpty()) {
                    values[i][j] = 0;
                    continue;
                }
                isBoardWritten = true;

                if (!isValidCell(cell)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Invalid input. Enter numbers from 1 to 9 only.",
                            "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    cells[i][j].requestFocus();
                    return false;
                }
                values[i][j] = Integer.parseInt(cell);
            }
        }

        if (!isBoardWritten) {
            JOptionPane.showMessageDialog(this, "Please enter or load a Sudoku puzzle first");
            return false;
        }

        SudokoBoard board;

        try {
            board = new SudokoBoard(values);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Sudoku puzzle. There are conflicting numbers.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (board.isComplete()) {
            JOptionPane.showMessageDialog(
                    this,
                    "The puzzle is already solved");
            return false;
        }

        puzzle = board;

        return true;
    }

    public SudokuGUI() {
        setTitle("Sudoku Solver");
        setSize(700, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel gridPanel = new JPanel(new GridLayout(SudokoBoard.TOTALROWS, SudokoBoard.TOTALCOLS));

        for (int row = 0; row < SudokoBoard.TOTALROWS; row++) {
            for (int col = 0; col < SudokoBoard.TOTALCOLS; col++) {

                cells[row][col] = new JTextField();

                cells[row][col].setHorizontalAlignment(
                        JTextField.CENTER);

                cells[row][col].setFont(
                        new Font("Arial", Font.PLAIN, 24));

                int top = (row % 3 == 0) ? 2 : 1;
                int left = (col % 3 == 0) ? 2 : 1;
                int bottom = (row == 8) ? 2 : 1;
                int right = (col == 8) ? 2 : 1;

                cells[row][col].setBorder(
                        BorderFactory.createMatteBorder(
                                top, left, bottom, right, Color.BLACK));

                gridPanel.add(cells[row][col]);
            }
        }

        add(gridPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        JButton sequentialButton = new JButton("Solve Sequential");
        JButton parallelButton = new JButton("Solve Parallel");
        JButton loadTestCaseButton = new JButton("Load test case");
        JButton clearButton = new JButton("Clear");
        JComboBox<SudokuBoardGenerator.Difficulty> difficultyBox = new JComboBox<>(
                SudokuBoardGenerator.Difficulty.values());

        JButton generateButton = new JButton("Generate");

        buttonPanel.add(sequentialButton);
        buttonPanel.add(parallelButton);
        buttonPanel.add(loadTestCaseButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(difficultyBox);
        buttonPanel.add(generateButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // actions

        loadTestCaseButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser("Project\\Tests");

            int result = chooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    File selectedFile = chooser.getSelectedFile();
                    SudokoIO io = new SudokoIO(selectedFile.getAbsolutePath());
                    puzzle = new SudokoBoard(io.getBoard());
                } catch (IOException | IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            ex.getMessage(),
                            "Loading Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                displaySolution(puzzle);
            }

        });

        sequentialButton.addActionListener(e -> {
            if (!isGUIBoardValid())
                return;
            long start = System.nanoTime();

            SudokoBoard board = puzzle.clone();
            SudokoBoard solution = new SequentialSudokoSolver(board).solve();

            long end = System.nanoTime();

            if (solution == null) {
                JOptionPane.showMessageDialog(this, "No solution exists");
                return;
            }

            displaySolution(solution);

            double time = (end - start) / 1_000_000.0;

            JOptionPane.showMessageDialog(this, String.format("Solved in %.4f ms", time));

        });

        parallelButton.addActionListener(e -> {
            if (!isGUIBoardValid())
                return;

            long start = System.nanoTime();

            SudokoBoard board = puzzle.clone();
            SudokoBoard solution = new ParallelSudokoSolver(board, 1).solve();

            long end = System.nanoTime();

            if (solution == null) {
                JOptionPane.showMessageDialog(this, "No solution exists");
                return;
            }

            displaySolution(solution);

            double time = (end - start) / 1_000_000.0;

            JOptionPane.showMessageDialog(this, String.format("Solved in %.4f ms", time));
        });

        clearButton.addActionListener(e -> {
            puzzle = null;

            for (int i = 0; i < SudokoBoard.TOTALROWS; i++) {
                for (int j = 0; j < SudokoBoard.TOTALCOLS; j++) {
                    cells[i][j].setText("");
                    cells[i][j].setForeground(Color.BLACK);
                }
            }
        });

        generateButton.addActionListener(e -> {

            SudokuBoardGenerator.Difficulty difficulty = (SudokuBoardGenerator.Difficulty) difficultyBox
                    .getSelectedItem();

            try {
                puzzle = SudokuBoardGenerator.generate(difficulty);

                displayPuzzle(puzzle);

            } catch (RuntimeException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to generate Sudoku: " + ex.getMessage(),
                        "Generation Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SudokuGUI gui = new SudokuGUI();
            gui.setVisible(true);
        });
    }
}
