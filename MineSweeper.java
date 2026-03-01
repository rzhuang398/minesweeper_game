package org.cis1200.MineSweeper;

import java.io.*;


public class MineSweeper {
    private int[][] board;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private int width;
    private int height;
    private boolean gameOver;
    private boolean gameWon;
    private boolean firstTurn;

    public MineSweeper(String filename) throws FileNotFoundException {
        try {
            loadFromFile(filename);
        } catch (IOException e) {
            throw new FileNotFoundException("Could not load file");
        }
        firstTurn = true;
        
    }

    private void loadFromFile(String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));

        String[] firstLine = reader.readLine().split(" ");
        height = Integer.parseInt(firstLine[0]);
        width = Integer.parseInt(firstLine[1]);

        board = new int[height][width];
        revealed = new boolean[height][width];
        flagged = new boolean[height][width];
        gameOver = false;

        String line;
        int row = 0;
        while ((line = reader.readLine()) != null && row < height) {
            if (!line.isEmpty()) {
                String[] minePositions = line.split(",");
                for (String pos : minePositions) {
                    if (!pos.trim().isEmpty()) {
                        int col = Integer.parseInt(pos.trim());
                        if (col < width) {
                            board[row][col] = -1;
                            updateSurroundingCells(row, col);
                        }
                    }
                }
            }
            row++;
        }
        reader.close();
    }

    private void updateSurroundingCells(int row, int col) {
        for (int i = row - 1; i <= row + 1; i++) {
            for (int j = col - 1; j <= col + 1; j++) {
                if (i >= 0 && i < height && j >= 0 && j < width && board[i][j] != -1) {
                    board[i][j]++;
                }
            }
        }
    }

    public boolean revealCell(int row, int col) {
        if (row < 0 || row >= height || col < 0 || col >= width ||
                revealed[row][col] || flagged[row][col] || gameOver) {
            return false;
        }
        if (firstTurn) {
            firstTurn = false;
            if (board[row][col] != -1) {
                revealAdjacentCells(row, col);
            } else {
                gameOver = true;
            }
            return true;
        }
        revealed[row][col] = true;

        if (board[row][col] == -1) {
            gameOver = true;
        } else if (board[row][col] == 0) {
            revealAdjacentCells(row, col);
        }
        return true;
    }

    private void revealAdjacentCells(int row, int col) {
        for (int i = row - 1; i <= row + 1; i++) {
            for (int j = col - 1; j <= col + 1; j++) {
                if (i >= 0 && i < height && j >= 0 && j < width) {
                    if (!revealed[i][j] && board[i][j] != -1) {
                        revealed[i][j] = true;
                        if (board[i][j] == 0) {
                            revealAdjacentCells(i, j);
                        }
                    }
                }
            }
        }
    }

    public void toggleFlag(int row, int col) {
        if (!gameOver && !gameWon && !revealed[row][col]) {
            flagged[row][col] = !flagged[row][col];
        }
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isWin() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (board[i][j] != -1 && !revealed[i][j]) {
                    return false;
                }
            }
        }
        gameWon = true;
        gameOver = true;
        return true;
    }

    public boolean isFlagged(int row, int col) {
        if (row < 0 || col < 0 || row >= height || col >= width) {
            return false;
        }
        return flagged[row][col];
    }

    public boolean isRevealed(int row, int col) {
        if (row < 0 || col < 0 || row >= height || col >= width) {
            return false;
        }
        return revealed[row][col];
    }

    public int getSurroundingMines(int row, int col) {
        if (row < 0 || col < 0 || row >= height || col >= width) {
            return 0;
        }
        return board[row][col];
    }

    public boolean isMine(int row, int col) {
        if (row < 0 || col < 0 || row >= height || col >= width) {
            return false;
        }
        return board[row][col] == -1;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

}