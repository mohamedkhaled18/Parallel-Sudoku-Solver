
package Project.src;

import java.io.*;
import java.util.Scanner;

public class SudokoIO {

    private int[][] board;

    public SudokoIO(int[][] board) {
        this.board = SudokoBoard.copyBoard(board);
    }

    public SudokoIO(String puzzleFilename) throws IOException {

        board = new int[SudokoBoard.TOTALROWS][SudokoBoard.TOTALCOLS];

        try (Scanner input = new Scanner(new File(puzzleFilename))) {

            for (int row = 0; row < SudokoBoard.TOTALROWS; row++) {
                for (int col = 0; col < SudokoBoard.TOTALCOLS; col++) {

                    if (!input.hasNextInt()) {
                        throw new IllegalArgumentException("Invalid puzzle file");
                    }

                    board[row][col] = input.nextInt();

                    if (board[row][col] < 0 || board[row][col] > 9) {
                        throw new IllegalArgumentException("Numbers must be between 0 and 9");
                    }
                }
            }

            if (input.hasNext()) {
                throw new IllegalArgumentException("Puzzle file contains extra data");
            }
        }
    }

    public int[][] getBoard() {
        return SudokoBoard.copyBoard(board);
    }

    public void printBoard() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                System.out.print(board[row][col] + " ");

                if ((col + 1) % 3 == 0 && col != 8) {
                    System.out.print("| ");
                }
            }

            System.out.println();

            if ((row + 1) % 3 == 0 && row != 8) {
                System.out.println("---------------------");
            }
        }
    }
}
