
package Project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


// class GeneratorTest {

//     public static void main(String[] args) {

//         for (SudokuBoardGenerator.Difficulty difficulty :
//                 SudokuBoardGenerator.Difficulty.values()) {

//             long start = System.nanoTime();

//             SudokoBoard board =
//                     SudokuBoardGenerator.generate(difficulty);

//             long end = System.nanoTime();

//             int clues = 0;

//             for (int i = 0; i < SudokoBoard.TOTALROWS; i++) {
//                 for (int j = 0; j < SudokoBoard.TOTALCOLS; j++) {

//                     if (board.get(i, j) != 0) {
//                         clues++;
//                     }
//                 }
//             }

//             System.out.println("Difficulty: " + difficulty);
//             System.out.println("Valid board: " + board.isBoardValid());
//             System.out.println("Clues: " + clues);
//             System.out.printf(
//                     "Generation time: %.2f ms%n",
//                     (end - start) / 1_000_000.0
//             );

//             System.out.println("------------------------");
//         }
//     }
// }


public class SudokuBoardGenerator {

    public enum Difficulty {
        EASY(40),
        MEDIUM(34),
        HARD(30);

        private final int clues;

        Difficulty(int clues) {
            this.clues = clues;
        }
    }

    private static final Random random = new Random();

    public static SudokoBoard generate(Difficulty difficulty) {

        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty cannot be null");
        }

        SudokoBoard board = new SudokoBoard(
                new int[SudokoBoard.TOTALROWS][SudokoBoard.TOTALCOLS]
        );

        if (!fillBoard(board)) {
            throw new IllegalStateException("Failed to generate Sudoku");
        }

        List<Integer> positions = new ArrayList<>();

        int totalCells = SudokoBoard.TOTALROWS * SudokoBoard.TOTALCOLS;

        for (int i = 0; i < totalCells; i++) {
            positions.add(i);
        }

        Collections.shuffle(positions, random);

        int clues = totalCells;

        for (int position : positions) {

            if (clues <= difficulty.clues) {
                break;
            }

            int row = position / SudokoBoard.TOTALCOLS;
            int col = position % SudokoBoard.TOTALCOLS;

            int previousValue = board.get(row, col);

            board.set(row, col, 0);

            if (countSolutions(board) == 1) {
                clues--;
            } else {
                board.set(row, col, previousValue);
            }
        }

        return board;
    }

    private static boolean fillBoard(SudokoBoard board) {

        int[] empty = board.isEmpty();

        if (empty == null) {
            return true;
        }

        int row = empty[0];
        int col = empty[1];

        List<Integer> numbers = new ArrayList<>();

        for (int n = 1; n <= SudokoBoard.TOTALCOLS; n++) {
            numbers.add(n);
        }

        Collections.shuffle(numbers, random);

        for (int n : numbers) {

            if (board.isValid(row, col, n)) {

                board.set(row, col, n);

                if (fillBoard(board)) {
                    return true;
                }

                board.set(row, col, 0);
            }
        }

        return false;
    }

    private static int countSolutions(SudokoBoard board) {

        int[] empty = board.isEmpty();

        if (empty == null) {
            return 1;
        }

        int row = empty[0];
        int col = empty[1];

        int count = 0;

        for (int n = 1; n <= SudokoBoard.TOTALCOLS; n++) {

            if (board.isValid(row, col, n)) {

                board.set(row, col, n);

                count += countSolutions(board);

                board.set(row, col, 0);

                if (count > 1) {
                    return count;
                }
            }
        }
        return count;
    }
}
