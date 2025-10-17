package com.example.sudokugame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Sudoku model for a 6x6 (2x3 blocks) puzzle.
 * Public API kept to match GameController expectations:
 * - public Sudoku()
 * - int getValue(int row, int col)
 * - boolean isFixed(int row, int col)
 * - void setValue(int row, int col, int value)
 * - boolean giveHint()
 * - void reset()
 * - boolean isSolved()
 */
/**
 * Sudoku - brief description.
 * Part of the Sudoku project. Contains responsibilities related to its role.
 * Documentation written in English; concise and practical.
 * 
 * Authors:
 *  Hector Ivan Sanchez - 2340635
 *  Juan Salazar Caicedo - 2344293
 *
 * Emails:
 *  hector.ivan.sanchez@correounivalle.edu.co
 *  juan.salazar.caicedo@correounivale.edu.co
 */

public class Sudoku {

    private static final int SIZE = 6;
    private static final int BLOCK_ROWS = 2;
    private static final int BLOCK_COLS = 3;

    private final int[][] board;     // current puzzle state (0 = empty)
    private final int[][] solution;  // solved board (kept up-to-date when needed)
    private final boolean[][] fixed; // true if cell is an initial clue (non-editable)

    private final Random rnd = new Random();

    /**
     * Constructs a new Sudoku instance and generates a puzzle.
     */
    public Sudoku() {
        board = new int[SIZE][SIZE];
        solution = new int[SIZE][SIZE];
        fixed = new boolean[SIZE][SIZE];
        reset(); // generate initial puzzle
    }

    /**
     * Returns the value at the given cell (0 if empty).
     *
     * @param row row index 0..5
     * @param col column index 0..5
     * @return value at cell
     */
    public int getValue(int row, int col) {
        return board[row][col];
    }

    /**
     * Returns whether the cell is fixed (a clue) and cannot be edited.
     *
     * @param row row index
     * @param col column index
     * @return true if fixed
     */
    public boolean isFixed(int row, int col) {
        return fixed[row][col];
    }

    /**
     * Sets a value on the board if the cell is not fixed.
     * If value is out of range it sets 0 (clears).
     *
     * @param row   row index
     * @param col   col index
     * @param value value to set (1..6), 0 to clear
     */
    public void setValue(int row, int col, int value) {
        if (!fixed[row][col]) {
            if (value >= 1 && value <= SIZE) board[row][col] = value;
            else board[row][col] = 0;
        }
    }

    /**
     * Provides one valid hint (unlimited). It solves the current board (if possible)
     * and fills one random empty editable cell with the correct value.
     *
     * @return true if a hint was applied, false if no empty editable cells or not solvable
     */
    public boolean giveHint() {
        // build temp copy and solve it to get solution for current puzzle
        int[][] temp = new int[SIZE][SIZE];
        copy(board, temp);
        if (!solveBacktrack(temp)) return false;

        // collect editable empty positions
        List<Integer> empties = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (!fixed[r][c] && board[r][c] == 0) empties.add(r * SIZE + c);
            }
        }
        if (empties.isEmpty()) return false;

        // pick random empty and fill with solved value
        int pos = empties.get(rnd.nextInt(empties.size()));
        int rr = pos / SIZE;
        int cc = pos % SIZE;
        board[rr][cc] = temp[rr][cc];
        // update solution cache so future calls use latest solved board
        copy(temp, solution);
        return true;
    }

    /**
     * Resets and generates a new puzzle.
     * Generation strategy: build a full valid solution then remove cells randomly.
     */
    public void reset() {
        // clear
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c] = 0;
                solution[r][c] = 0;
                fixed[r][c] = false;
            }
        }

        // build full solution
        solveBacktrack(solution);

        // copy solution into board, then remove random cells to form puzzle
        copy(solution, board);

        // number of clues: keep ~12 clues (original intent). Adjust as needed.
        int clues = 12;
        List<Integer> positions = new ArrayList<>(SIZE * SIZE);
        for (int i = 0; i < SIZE * SIZE; i++) positions.add(i);
        Collections.shuffle(positions, rnd);

        int toRemove = SIZE * SIZE - clues;
        for (int k = 0; k < toRemove; k++) {
            int pos = positions.get(k);
            int r = pos / SIZE;
            int c = pos % SIZE;
            board[r][c] = 0;
        }

        // mark fixed cells (non-zero are fixed)
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                fixed[r][c] = board[r][c] != 0;
            }
        }

        // ensure solution cache matches the generated full solution
        // we keep the previous 'solution' filled; regenerate to be safe
        int[][] tempSol = new int[SIZE][SIZE];
        copy(board, tempSol);
        // try to solve puzzle; if solvable, store solved board in solution
        if (solveBacktrack(tempSol)) {
            copy(tempSol, solution);
        } else {
            // fallback: regenerate by filling then removing again (simple retry)
            reset();
        }
    }

    /**
     * Checks whether the current board (player state) is completely filled and valid.
     *
     * @return true if solved correctly
     */
    public boolean isSolved() {
        // check all filled and valid
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int v = board[r][c];
                if (v < 1 || v > SIZE) return false;
                // temporarily clear and validate placing v
                board[r][c] = 0;
                boolean ok = isValidPlacement(board, r, c, v);
                board[r][c] = v;
                if (!ok) return false;
            }
        }
        return true;
    }

    /* ----------------- Internal helpers ----------------- */

    // Backtracking solver working on provided grid (0 = empty).
    private boolean solveBacktrack(int[][] grid) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == 0) {
                    for (int v = 1; v <= SIZE; v++) {
                        if (isValidPlacement(grid, r, c, v)) {
                            grid[r][c] = v;
                            if (solveBacktrack(grid)) return true;
                            grid[r][c] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    // Validates whether placing number at (row,col) in given grid obeys Sudoku rules.
    private boolean isValidPlacement(int[][] grid, int row, int col, int number) {
        if (number < 1 || number > SIZE) return false;
        // row & column
        for (int i = 0; i < SIZE; i++) {
            if (grid[row][i] == number) return false;
            if (grid[i][col] == number) return false;
        }
        // block
        int br = (row / BLOCK_ROWS) * BLOCK_ROWS;
        int bc = (col / BLOCK_COLS) * BLOCK_COLS;
        for (int r = br; r < br + BLOCK_ROWS; r++) {
            for (int c = bc; c < bc + BLOCK_COLS; c++) {
                if (grid[r][c] == number) return false;
            }
        }
        return true;
    }

    // Copy src -> dst (both SIZE x SIZE)
    private void copy(int[][] src, int[][] dst) {
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(src[r], 0, dst[r], 0, SIZE);
        }
    }
}
