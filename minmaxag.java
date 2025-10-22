// Author: Jun Kim
// Date: 02/07/2025
// Class: Intro to AI
// Instructor: Dr. A

import java.util.*;

public class minmaxag {
    private int max_depth = 8;
    private int gRow = 6;
    private int gCol = 7;

    public minmaxag() {
    }

    public int move(String S) {
        char[][] grid = new char[gRow][gCol];

        int index = 0;

        // populate grid
        for (int i = 0; i < gRow; i++) {
            for (int j = 0; j < gCol; j++) {
                grid[i][j] = S.charAt(index++);
            }
        }

        int maxVal = Integer.MIN_VALUE;
        int bestPlay = 0;

        // find best move by recursively calling minimax
        for (int col = 0; col < gCol; col++) {
            // if column is not full then make move
            if (grid[0][col] == '_') {
                int row = -1;
                for (int r = gRow - 1; r >= 0; r--) {
                    if (grid[r][col] == '_') {
                        row = r;
                        break;
                    }
                }
                grid[row][col] = 'O';

                int moveValue = minimax(grid, false, max_depth, Integer.MIN_VALUE, Integer.MAX_VALUE);

                grid[row][col] = '_';

                // if move is better than previous best move then update
                if (moveValue > maxVal) {
                    maxVal = moveValue;
                    bestPlay = col + (row * gCol);
                }
            }
        }

        return bestPlay;
    }

    private int minimax(char[][] grid, boolean isAgent, int depth, int a, int b) {

        // game over state
        if (depth == 0 || checkWin(grid))
            return checkGrid(grid);

        // agent's turn
        if (isAgent) {
            int maxEval = Integer.MIN_VALUE;

            // recursively check all possible moves
            for (int col = 0; col < gCol; col++) {
                // if column is not full then make move
                if (grid[0][col] == '_') {
                    int row = -1;

                    for (int r = gRow - 1; r >= 0; r--) {
                        if (grid[r][col] == '_') {
                            row = r;
                            break;
                        }
                    }

                    grid[row][col] = 'O';

                    int eval = minimax(grid, false, depth - 1, a, b);

                    grid[row][col] = '_';

                    maxEval = Math.max(maxEval, eval);

                    a = Math.max(a, eval);

                    if (b <= a)
                        break;
                }
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;

            for (int col = 0; col < gCol; col++) {
                if (grid[0][col] == '_') {
                    int row = -1;

                    for (int r = gRow - 1; r >= 0; r--) {
                        if (grid[r][col] == '_') {
                            row = r;
                            break;
                        }
                    }

                    grid[row][col] = 'X';

                    int eval = minimax(grid, true, depth - 1, a, b);

                    grid[row][col] = '_';

                    minEval = Math.min(minEval, eval);

                    b = Math.min(b, eval);

                    if (b <= a)
                        break;
                }
            }
            return minEval;
        }
    }

    // check all possible winning combinations
    private int checkGrid(char[][] grid) {
        return checkH(grid, 0, 0) +
                checkV(grid, 0, 0) +
                checkPosDiag(grid, 0, 0) +
                checkNegDiag(grid, 3, 0);
    }

    private int checkH(char[][] grid, int row, int col) {
        if (row >= gRow)
            return 0;

        if (col > gCol - 4)
            return checkH(grid, row + 1, 0);

        return Scorer(grid[row][col], grid[row][col + 1], grid[row][col + 2], grid[row][col + 3]) +
                checkH(grid, row, col + 1);
    }

    private int checkV(char[][] grid, int row, int col) {
        if (col >= gCol)
            return 0;

        if (row > gRow - 4)
            return checkV(grid, 0, col + 1);

        return Scorer(grid[row][col], grid[row + 1][col], grid[row + 2][col], grid[row + 3][col]) +
                checkV(grid, row + 1, col);
    }

    private int checkPosDiag(char[][] grid, int row, int col) {
        if (row > gRow - 4)
            return 0;

        if (col > gCol - 4)
            return checkPosDiag(grid, row + 1, 0);

        return Scorer(grid[row][col], grid[row + 1][col + 1], grid[row + 2][col + 2], grid[row + 3][col + 3]) +
                checkPosDiag(grid, row, col + 1);
    }

    private int checkNegDiag(char[][] grid, int row, int col) {
        if (row >= gRow)
            return 0;

        if (col > gCol - 4)
            return checkNegDiag(grid, row + 1, 0);

        return Scorer(grid[row][col], grid[row - 1][col + 1], grid[row - 2][col + 2], grid[row - 3][col + 3]) +
                checkNegDiag(grid, row, col + 1);
    }

    // score each possible combination
    private int Scorer(char a, char b, char c, char d) {
        int val = 0;
        int agent = 0;
        int player = 0;
        int empty = 0;

        char[] grid = { a, b, c, d };

        if (grid[0] == 'O')
            agent++;
        else if (grid[0] == 'X')
            player++;
        else if (grid[0] == '_')
            empty++;

        if (grid[1] == 'O')
            agent++;
        else if (grid[1] == 'X')
            player++;
        else if (grid[1] == '_')
            empty++;

        if (grid[2] == 'O')
            agent++;
        else if (grid[2] == 'X')
            player++;
        else if (grid[2] == '_')
            empty++;

        if (grid[3] == 'O')
            agent++;
        else if (grid[3] == 'X')
            player++;
        else if (grid[3] == '_')
            empty++;

        if (agent == 4)
            val += 1000;
        else if (agent == 3 && empty == 1)
            val += 50;
        else if (agent == 2 && empty == 2)
            val += 10;
        else if (agent == 1 && empty == 3)
            val += 1;

        if (player == 4)
            val -= 1000;
        else if (player == 3 && empty == 1)
            val -= 50;
        else if (player == 2 && empty == 2)
            val -= 10;
        else if (player == 1 && empty == 3)
            val -= 1;

        return val;
    }

    // Look for winning move
    private boolean checkWin(char[][] grid) {
        for (int row = 0; row < gRow; row++) {
            for (int col = 0; col < gCol - 3; col++) {
                if (grid[row][col] != '_' && grid[row][col] == grid[row][col + 1]
                        && grid[row][col] == grid[row][col + 2] && grid[row][col] == grid[row][col + 3])
                    return true;
            }
        }

        // Vertical
        for (int row = 0; row < gRow - 3; row++) {
            for (int col = 0; col < gCol; col++) {
                if (grid[row][col] != '_' && grid[row][col] == grid[row + 1][col]
                        && grid[row][col] == grid[row + 2][col] && grid[row][col] == grid[row + 3][col])
                    return true;

            }
        }

        // Diagonal 1
        for (int row = 0; row < gRow - 3; row++) {
            for (int col = 0; col < gCol - 3; col++) {
                if (grid[row][col] != '_' && grid[row][col] == grid[row + 1][col + 1]
                        && grid[row][col] == grid[row + 2][col + 2] && grid[row][col] == grid[row + 3][col + 3])
                    return true;

            }
        }

        // Diagonal 2
        for (int row = 3; row < gRow; row++) {
            for (int col = 0; col < gCol - 3; col++) {
                if (grid[row][col] != '_' && grid[row][col] == grid[row - 1][col + 1]
                        && grid[row][col] == grid[row - 2][col + 2] && grid[row][col] == grid[row - 3][col + 3])
                    return true;

            }
        }

        // check tie
        boolean tie = true;

        for (int col = 0; col < gCol; col++) {
            if (grid[0][col] == '_') {
                tie = false;
                break;
            }
        }

        return tie;
    }
}