package com.mycompany.minesweeper;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;

public class GameScreen {
    private JPanel panel;
    private Minesweeper game;
    private GameBoard board;
    private JButton[][] buttons;
    private JLabel flagsLabel;
    private JLabel timerLabel;
    private JButton pauseButton;
    private Timer gameTimer;
    
    public GameScreen(Minesweeper game, int width, int height, int mines) {
        this.game = game;
        this.board = new GameBoard(width, height, mines);
        createPanel();
        setupGame();
    }
    
    private void createPanel() {
        panel = new JPanel(new BorderLayout());
        panel.setBackground(UIComponents.BOARD_COLOR);
        panel.setName("game");
        
        createControlPanel();
        createBoard();
        adjustFrameSize();
    }
    
    private void createControlPanel() {
        JPanel controlPanel = new JPanel(new GridLayout(1, 3));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        controlPanel.setBackground(UIComponents.BOARD_COLOR);
        
        flagsLabel = new JLabel("Flags: " + board.getMines(), SwingConstants.CENTER);
        flagsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        controlPanel.add(flagsLabel);
        
        pauseButton = new JButton("\u23F8");
        UIComponents.styleButton(pauseButton, new Color(46, 139, 87), 16);
        pauseButton.addActionListener(e -> togglePause());
        controlPanel.add(pauseButton);
        
        timerLabel = new JLabel("Time: 0", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        controlPanel.add(timerLabel);
        
        panel.add(controlPanel, BorderLayout.NORTH);
    }
    
    private void createBoard() {
        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(board.getHeight(), board.getWidth()));
        boardPanel.setBackground(UIComponents.BOARD_COLOR);
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        buttons = new JButton[board.getHeight()][board.getWidth()];
        
        board.placeMines();
        board.calculateNumbers();
        
        for (int i = 0; i < board.getHeight(); i++) {
            for (int j = 0; j < board.getWidth(); j++) {
                JButton button = UIComponents.createGameButton();
                final int row = i;
                final int col = j;
                
                button.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        if (game.getGameController().isGameOver() || 
                            game.getGameController().isGamePaused()) return;
                        
                        if (SwingUtilities.isRightMouseButton(e)) {
                            toggleFlag(row, col);
                        } else {
                            game.getSoundManager().playSound(game.getSoundManager().getClickSound());
                            revealTile(row, col);
                        }
                    }
                });
                
                buttons[i][j] = button;
                boardPanel.add(button);
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(boardPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        
        panel.add(scrollPane, BorderLayout.CENTER);
    }
    
    private void setupGame() {
        game.getGameController().reset();
        startTimer();
    }
    
    private void toggleFlag(int row, int col) {
        if (board.isRevealed(row, col)) return;
        
        GameController controller = game.getGameController();
        
        if (!board.isFlagged(row, col) && controller.getFlagsPlaced() >= board.getMines()) {
            DialogHelper.showFlagLimitDialog(game.getFrame(), board.getMines());
            return;
        }
        
        board.setFlagged(row, col, !board.isFlagged(row, col));
        
        if (board.isFlagged(row, col)) {
            controller.incrementFlags();
            buttons[row][col].setText("\uD83D\uDEA9");
            buttons[row][col].setForeground(UIComponents.FLAG_COLOR);
            game.getSoundManager().playSound(game.getSoundManager().getFlagSound());
        } else {
            controller.decrementFlags();
            buttons[row][col].setText("");
        }
        
        flagsLabel.setText("Flags: " + (board.getMines() - controller.getFlagsPlaced()));
    }
    
    private void revealTile(int row, int col) {
        if (board.isRevealed(row, col) || board.isFlagged(row, col) || 
            game.getGameController().isGameOver() || game.getGameController().isGamePaused()) return;
        
        board.setRevealed(row, col, true);
        game.getGameController().incrementTilesRevealed();
        
        if (board.getCell(row, col) == -1) {
            game.getSoundManager().playSound(game.getSoundManager().getLoseSound());
            gameOver(false);
            return;
        }
        
        if (board.getCell(row, col) > 0) {
            buttons[row][col].setText(String.valueOf(board.getCell(row, col)));
            buttons[row][col].setForeground(UIComponents.NUMBER_COLORS[board.getCell(row, col)-1]);
            buttons[row][col].setBackground(UIComponents.BG_COLOR);
            buttons[row][col].setBorder(BorderFactory.createLoweredBevelBorder());
        } else {
            buttons[row][col].setBackground(UIComponents.BG_COLOR);
            buttons[row][col].setBorder(BorderFactory.createLoweredBevelBorder());
            
            for (int x = Math.max(0, row-1); x <= Math.min(board.getHeight()-1, row+1); x++) {
                for (int y = Math.max(0, col-1); y <= Math.min(board.getWidth()-1, col+1); y++) {
                    if (!board.isRevealed(x, y) && !board.isFlagged(x, y)) {
                        revealTile(x, y);
                    }
                }
            }
        }
        
        if (game.getGameController().getTilesRevealed() == 
            (board.getTotalTiles() - board.getMines())) {
            game.getSoundManager().playSound(game.getSoundManager().getWinSound());
            gameOver(true);
        }
    }
    
    private void gameOver(boolean won) {
        game.getGameController().setGameOver(true);
        stopTimer();
        
        for (int i = 0; i < board.getHeight(); i++) {
            for (int j = 0; j < board.getWidth(); j++) {
                if (board.getCell(i, j) == -1) {
                    buttons[i][j].setText("\uD83D\uDCA3");
                    buttons[i][j].setBackground(won ? new Color(144, 238, 144) : new Color(255, 182, 193));
                    buttons[i][j].setOpaque(true);
                }
            }
        }
        
        DialogHelper.showGameOverDialog(game.getFrame(), won, 
            game.getGameController().getElapsedTime(), game, board);
    }
    
    private void startTimer() {
        gameTimer = new Timer(1000, e -> {
            timerLabel.setText("Time: " + game.getGameController().getElapsedTime());
        });
        gameTimer.start();
    }
    
    private void stopTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }
    
    private void togglePause() {
        GameController controller = game.getGameController();
        controller.setGamePaused(!controller.isGamePaused());
        
        if (controller.isGamePaused()) {
            controller.setPausedTime(System.currentTimeMillis());
            stopTimer();
            pauseButton.setText("\u23F5");
            DialogHelper.showPauseDialog(game.getFrame(), controller, game, board);
        } else {
            controller.addToPausedDuration(System.currentTimeMillis() - controller.getPausedTime());
            pauseButton.setText("\u23F8");
            startTimer();
        }
    }
    
    private void adjustFrameSize() {
        int frameWidth = Math.min(800, board.getWidth() * 40 + 50);
        int frameHeight = Math.min(800, board.getHeight() * 40 + 150);
        game.getFrame().setSize(frameWidth, frameHeight);
        game.getFrame().setLocationRelativeTo(null);
    }
    
    public JPanel getPanel() {
        return panel;
    }
    
    public GameBoard getBoard() {
        return board;
    }
}