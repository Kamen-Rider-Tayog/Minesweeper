package com.mycompany.minesweeper;

public class GameController {
    private int flagsPlaced = 0;
    private int tilesRevealed = 0;
    private boolean gameOver = false;
    private boolean gamePaused = false;
    private long startTime;
    private long pausedTime;
    private long totalPausedDuration = 0;
    
    public void reset() {
        flagsPlaced = 0;
        tilesRevealed = 0;
        gameOver = false;
        gamePaused = false;
        totalPausedDuration = 0;
        startTime = System.currentTimeMillis();
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }
    
    public boolean isGamePaused() {
        return gamePaused;
    }
    
    public void setGamePaused(boolean gamePaused) {
        this.gamePaused = gamePaused;
    }
    
    public void incrementFlags() {
        flagsPlaced++;
    }
    
    public void decrementFlags() {
        flagsPlaced--;
    }
    
    public int getFlagsPlaced() {
        return flagsPlaced;
    }
    
    public void incrementTilesRevealed() {
        tilesRevealed++;
    }
    
    public int getTilesRevealed() {
        return tilesRevealed;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public long getPausedTime() {
        return pausedTime;
    }
    
    public void setPausedTime(long pausedTime) {
        this.pausedTime = pausedTime;
    }
    
    public long getTotalPausedDuration() {
        return totalPausedDuration;
    }
    
    public void addToPausedDuration(long duration) {
        totalPausedDuration += duration;
    }
    
    public int getElapsedTime() {
        long currentTime = gamePaused ? pausedTime : System.currentTimeMillis();
        return (int)((currentTime - startTime - totalPausedDuration) / 1000);
    }
}