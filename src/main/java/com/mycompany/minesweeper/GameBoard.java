package com.mycompany.minesweeper;

import java.util.Random;

public class GameBoard {
    private int[][] board;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private int width;
    private int height;
    private int mines;
    
    public GameBoard(int width, int height, int mines) {
        this.width = width;
        this.height = height;
        this.mines = mines;
        this.board = new int[height][width];
        this.revealed = new boolean[height][width];
        this.flagged = new boolean[height][width];
        initialize();
    }
    
    private void initialize() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                board[i][j] = 0;
                revealed[i][j] = false;
                flagged[i][j] = false;
            }
        }
    }
    
    public void placeMines() {
        Random rand = new Random();
        int minesPlaced = 0;
        
        while (minesPlaced < mines) {
            int x = rand.nextInt(height);
            int y = rand.nextInt(width);
            
            if (board[x][y] != -1) {
                board[x][y] = -1;
                minesPlaced++;
            }
        }
    }
    
    public void calculateNumbers() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (board[i][j] == -1) continue;
                
                int count = 0;
                for (int x = Math.max(0, i-1); x <= Math.min(height-1, i+1); x++) {
                    for (int y = Math.max(0, j-1); y <= Math.min(width-1, j+1); y++) {
                        if (board[x][y] == -1) count++;
                    }
                }
                board[i][j] = count;
            }
        }
    }
    
    public int getCell(int row, int col) {
        return board[row][col];
    }
    
    public boolean isRevealed(int row, int col) {
        return revealed[row][col];
    }
    
    public void setRevealed(int row, int col, boolean value) {
        revealed[row][col] = value;
    }
    
    public boolean isFlagged(int row, int col) {
        return flagged[row][col];
    }
    
    public void setFlagged(int row, int col, boolean value) {
        flagged[row][col] = value;
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public int getMines() {
        return mines;
    }
    
    public int getTotalTiles() {
        return width * height;
    }
}