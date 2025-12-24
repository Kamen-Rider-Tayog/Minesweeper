package com.mycompany.minesweeper;

/**
 *
 * @author tayog
 */

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font; //Made with ♡ by Kagame
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

public class Minesweeper {
    private JFrame frame;
    private CardLayout cardLayout;//Made with ♡ by Kagame
    private JPanel cardPanel;
    private JButton[][] buttons;
    private int[][] board;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private int SIZE;
    private int WIDTH;
    private int HEIGHT;
    private int MINES;
    private int flagsPlaced = 0;
    private int tilesRevealed = 0;
    private boolean gameOver = false;
    private boolean gamePaused = false;
    private long startTime;
    private long pausedTime;
    private long totalPausedDuration = 0;
    private Timer gameTimer;//Made with ♡ by Kagame
    private JLabel flagsLabel;
    private JLabel timerLabel;
    private JButton pauseButton;
    
    // Sound clips
    private Clip clickSound;
    private Clip flagSound;
    private Clip winSound;
    private Clip loseSound;
    
    // Colors
    private final Color BG_COLOR = new Color(240, 240, 240);//Made with ♡ by Kagame
    private final Color BOARD_COLOR = new Color(220, 220, 220);
    private final Color[] NUMBER_COLORS = {
        Color.BLUE, Color.GREEN, Color.RED, 
        new Color(0, 0, 128), new Color(128, 0, 0),
        new Color(0, 128, 128), Color.BLACK, Color.GRAY
    };
    private final Color FLAG_COLOR = new Color(200, 0, 0);
    private final Color MINE_COLOR = new Color(50, 50, 50);

    public Minesweeper() {
        // Load sounds
        loadSounds();
        
        frame = new JFrame("Minesweeper");//Made with ♡ by Kagame
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 550);
        frame.setLocationRelativeTo(null);
        
        // Create card layout for screens
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        // Create screens
        createNewHomeScreen();
        createDifficultyScreen();
        
        frame.add(cardPanel);
        frame.setVisible(true);
    }//Made with ♡ by Kagame

    private void loadSounds() {
        try {
            // Load sound files from assets folder
            clickSound = AudioSystem.getClip();
            clickSound.open(AudioSystem.getAudioInputStream(getClass().getResource("/assets/click.mp3")));
            
            flagSound = AudioSystem.getClip();
            flagSound.open(AudioSystem.getAudioInputStream(getClass().getResource("/assets/flag.mp3")));
            
            winSound = AudioSystem.getClip();
            winSound.open(AudioSystem.getAudioInputStream(getClass().getResource("/assets/win.mp3")));
            
            loseSound = AudioSystem.getClip();
            loseSound.open(AudioSystem.getAudioInputStream(getClass().getResource("/assets/lose.mp3")));
            System.out.println("Attempting to load sounds from:");//Made with ♡ by Kagame
            System.out.println("click.mp3: " + getClass().getResource("/assets/click.mp3"));
            System.out.println("flag.mp3: " + getClass().getResource("/assets/flag.mp3"));
            System.out.println("win.mp3: " + getClass().getResource("/assets/win.mp3"));
            System.out.println("lose.mp3: " + getClass().getResource("/assets/lose.mp3"));
        } catch (Exception e) {
            System.err.println("Error loading sounds: " + e.getMessage());
            // If sounds fail to load, the game will still work without them
            e.printStackTrace();//Made with ♡ by Kagame
        }
    }

    private void playSound(Clip sound) {
        if (sound != null) {
            sound.setFramePosition(0);
            sound.start();
        }
    }

    private void createNewHomeScreen() {
        JPanel homePanel = new JPanel(new BorderLayout());
        homePanel.setBackground(new Color(230, 230, 250));//Made with ♡ by Kagame
        
        // Title with mine emoji
        JLabel titleLabel = new JLabel("Minesweeper", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SegoeUI", Font.BOLD, 48));
        titleLabel.setForeground(new Color(70, 70, 70));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(100, 0, 100, 0));
        homePanel.add(titleLabel, BorderLayout.CENTER);
        
        // Play button
        JButton playButton = new JButton("PLAY");//Made with ♡ by Kagame
        styleButton(playButton, new Color(0, 150, 136), 24);
        playButton.addActionListener(e -> cardLayout.show(cardPanel, "difficulty"));
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 100, 50, 100));
        buttonPanel.add(playButton);
        homePanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Info button
        JButton infoButton = new JButton("\uD83D\uDEC8"); // Info emoji
        infoButton.setFont(new Font("SegoeUI", Font.PLAIN, 24));
        infoButton.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        infoButton.setContentAreaFilled(false);
        infoButton.setFocusPainted(false);
        infoButton.addActionListener(e -> showInstructions());
        
        JPanel topRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topRightPanel.setOpaque(false);
        topRightPanel.add(infoButton);//Made with ♡ by Kagame
        homePanel.add(topRightPanel, BorderLayout.NORTH);
        
        cardPanel.add(homePanel, "newhome");
    }

    private void createDifficultyScreen() {
        JPanel difficultyPanel = new JPanel(new BorderLayout());
        difficultyPanel.setBackground(new Color(230, 230, 250));//Made with ♡ by Kagame
        
        // Title
        JLabel titleLabel = new JLabel("Choose Difficulty", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SegoeUI", Font.BOLD, 36));
        titleLabel.setForeground(new Color(70, 70, 70));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 30, 0));
        difficultyPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Difficulty buttons
        JPanel buttonsPanel = new JPanel(new GridLayout(3, 1, 0, 15));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        buttonsPanel.setOpaque(false);
        
        JButton beginnerButton = new JButton("Beginner (8×8, 10 mines)");//Made with ♡ by Kagame
        styleButton(beginnerButton, new Color(9, 35, 39), 18);
        beginnerButton.addActionListener(e -> {
            SIZE = 8;
            WIDTH = 8;
            HEIGHT = 8;
            MINES = 10;//Made with ♡ by Kagame
            createGameScreen();
            cardLayout.show(cardPanel, "game");
            startGame();
        });
        
        JButton intermediateButton = new JButton("Intermediate (16×16, 50 mines)");
        styleButton(intermediateButton, new Color(11, 83, 81), 18);
        intermediateButton.addActionListener(e -> {
            SIZE = 16;
            WIDTH = 16;
            HEIGHT = 16;//Made with ♡ by Kagame
            MINES = 50;
            createGameScreen();
            cardLayout.show(cardPanel, "game");
            startGame();
        });
        
        JButton expertButton = new JButton("Expert (16×32, 99 mines)");
        styleButton(expertButton, new Color(0, 169, 165), 18);
        expertButton.addActionListener(e -> {
            SIZE = 16;
            WIDTH = 32;
            HEIGHT = 16;
            MINES = 99;
            createGameScreen();//Made with ♡ by Kagame
            cardLayout.show(cardPanel, "game");
            startGame();
        });
        
        buttonsPanel.add(beginnerButton);
        buttonsPanel.add(intermediateButton);
        buttonsPanel.add(expertButton);//Made with ♡ by Kagame
        difficultyPanel.add(buttonsPanel, BorderLayout.CENTER);
        
        // Back button
        JButton backButton = new JButton("Back");
        styleButton(backButton, new Color(150, 150, 150), 16);
        backButton.addActionListener(e -> cardLayout.show(cardPanel, "newhome"));
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);//Made with ♡ by Kagame
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        bottomPanel.add(backButton);
        difficultyPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        cardPanel.add(difficultyPanel, "difficulty");
    }//Made with ♡ by Kagame

    private void createGameScreen() {
        // Remove existing game screen if it exists
        Component[] components = cardPanel.getComponents();
        for (Component component : components) {//Made with ♡ by Kagame
            if (component.getName() != null && component.getName().equals("game")) {
                cardPanel.remove(component);
                break;
            }
        }
        
        JPanel gamePanel = new JPanel(new BorderLayout());//Made with ♡ by Kagame
        gamePanel.setBackground(BOARD_COLOR);
        gamePanel.setName("game");
        
        // Top control panel
        JPanel controlPanel = new JPanel(new GridLayout(1, 3));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        controlPanel.setBackground(BOARD_COLOR);//Made with ♡ by Kagame
        
        // Flags counter
        flagsLabel = new JLabel("Flags: " + (MINES - flagsPlaced), SwingConstants.CENTER);
        flagsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        controlPanel.add(flagsLabel);
        
        // Pause button
        pauseButton = new JButton("\u23F8"); // Pause emoji
        styleButton(pauseButton, new Color(46, 139, 87), 16);
        pauseButton.addActionListener(e -> togglePause());//Made with ♡ by Kagame
        controlPanel.add(pauseButton);
        
        // Timer
        timerLabel = new JLabel("Time: 0", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        controlPanel.add(timerLabel);
        
        gamePanel.add(controlPanel, BorderLayout.NORTH);//Made with ♡ by Kagame
        
        // Game board
        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(HEIGHT, WIDTH));
        boardPanel.setBackground(BOARD_COLOR);
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        buttons = new JButton[HEIGHT][WIDTH];
        board = new int[HEIGHT][WIDTH];
        revealed = new boolean[HEIGHT][WIDTH];//Made with ♡ by Kagame
        flagged = new boolean[HEIGHT][WIDTH];

        initializeBoard();
        placeMines();
        calculateNumbers();

        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                JButton button = createButton();//Made with ♡ by Kagame
                final int row = i;
                final int col = j;
                
                button.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        if (gameOver || gamePaused) return;
                        
                        if (SwingUtilities.isRightMouseButton(e)) {//Made with ♡ by Kagame
                            toggleFlag(row, col);
                        } else {
                            playSound(clickSound);
                            revealTile(row, col);//Made with ♡ by Kagame
                        }
                    }
                });
                
                buttons[i][j] = button;
                boardPanel.add(button);
            }//Made with ♡ by Kagame
        }

        // Add scroll pane for larger boards
        JScrollPane scrollPane = new JScrollPane(boardPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);//Made with ♡ by Kagame
        
        gamePanel.add(scrollPane, BorderLayout.CENTER);
        cardPanel.add(gamePanel, "game");//Made with ♡ by Kagame
        
        // Adjust frame size based on difficulty
        int frameWidth = Math.min(800, WIDTH * 40 + 50);
        int frameHeight = Math.min(800, HEIGHT * 40 + 150);
        frame.setSize(frameWidth, frameHeight);
        frame.setLocationRelativeTo(null);
    }

    private void styleButton(JButton button, Color bgColor, int fontSize) {
        button.setFont(new Font("SegoeUI", Font.BOLD, fontSize));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }//Made with ♡ by Kagame
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }

    private JButton createButton() {
        JButton button = new JButton() {
            @Override
            public void paintComponent(Graphics g) {//Made with ♡ by Kagame
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                super.paintComponent(g2);
            }
        };

        button.setPreferredSize(new Dimension(40, 40));
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        button.setFocusPainted(false);//Made with ♡ by Kagame
        button.setBackground(BG_COLOR);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        return button;
    }

    private void initializeBoard() {
        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                board[i][j] = 0;
                revealed[i][j] = false;
                flagged[i][j] = false;//Made with ♡ by Kagame
            }
        }
    }

    private void placeMines() {
        Random rand = new Random();
        int minesPlaced = 0;
        
        while (minesPlaced < MINES) {
            int x = rand.nextInt(HEIGHT);
            int y = rand.nextInt(WIDTH);
            
            if (board[x][y] != -1) {//Made with ♡ by Kagame
                board[x][y] = -1;
                minesPlaced++;
            }
        }
    }

    private void calculateNumbers() {
        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                if (board[i][j] == -1) continue;
                
                int count = 0;
                for (int x = Math.max(0, i-1); x <= Math.min(HEIGHT-1, i+1); x++) {
                    for (int y = Math.max(0, j-1); y <= Math.min(WIDTH-1, j+1); y++) {
                        if (board[x][y] == -1) count++;//Made with ♡ by Kagame
                    }
                }
                board[i][j] = count;
            }
        }
    }

    private void toggleFlag(int row, int col) {
        if (revealed[row][col]) return;

        if (!flagged[row][col] && flagsPlaced >= MINES) {
            // Custom UI settings
            UIManager.put("Button.background", new Color(100, 150, 255));//Made with ♡ by Kagame
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
            UIManager.put("Button.border", BorderFactory.createEmptyBorder(10, 20, 10, 20));
            UIManager.put("Button.focus", new Color(0, 0, 0, 0)); // Remove focus border

            // Create message content
            String message = "<html><div style='width:200px;padding:15px;text-align:center;font-family:Segoe UI;'>" +
                "<h3 style='margin-top:0;color:#c62828;'>Flag Limit</h3>" +
                "<p style='font-size:14px;'>You can only place " + MINES + " flags!</p>" +//Made with ♡ by Kagame
                "</div></html>";

            // Create OK button
            JButton okButton = new JButton("OK");
            okButton.setBackground(new Color(100, 150, 255));
            okButton.setForeground(Color.WHITE);
            okButton.setFont(new Font("Segoe UI", Font.BOLD, 14));//Made with ♡ by Kagame
            okButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            okButton.setFocusPainted(false);

            // Create button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.setBackground(new Color(240, 240, 240));
            buttonPanel.add(okButton);

            // Create main content panel
            JPanel contentPanel = new JPanel(new BorderLayout(0, 0));
            contentPanel.setBackground(new Color(240, 240, 240));
            contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            contentPanel.add(new JLabel(message), BorderLayout.CENTER);//Made with ♡ by Kagame
            contentPanel.add(buttonPanel, BorderLayout.SOUTH);

            // Create border wrapper panel
            JPanel borderPanel = new JPanel(new BorderLayout());
            borderPanel.setBackground(Color.BLACK); // Border color
            borderPanel.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1)); // 1px border
            borderPanel.add(contentPanel, BorderLayout.CENTER);

            // Create custom dialog
            JDialog dialog = new JDialog(frame, "Flag Limit", true);
            dialog.setUndecorated(true); // Removes title bar and close button
            dialog.setContentPane(borderPanel);//Made with ♡ by Kagame
            dialog.pack();
            dialog.setLocationRelativeTo(frame); // Center relative to main window

            // Add button action
            okButton.addActionListener(e -> dialog.dispose());

            // Display the dialog
            dialog.setVisible(true);

            // Reset UI defaults
            UIManager.put("Button.background", UIManager.get("Panel.background"));
            UIManager.put("Button.foreground", UIManager.get("Label.foreground"));
            return;
        }//Made with ♡ by Kagame

        flagged[row][col] = !flagged[row][col];
        if (flagged[row][col]) {
            flagsPlaced++;
            buttons[row][col].setText("\uD83D\uDEA9"); // Flag emoji
            buttons[row][col].setForeground(FLAG_COLOR);
            playSound(flagSound);
        } else {
            flagsPlaced--;
            buttons[row][col].setText("");
        }
        flagsLabel.setText("Flags: " + (MINES - flagsPlaced));
    }

    private void revealTile(int row, int col) {
        if (revealed[row][col] || flagged[row][col] || gameOver || gamePaused) return;
        
        revealed[row][col] = true;
        tilesRevealed++;//Made with ♡ by Kagame
        
        if (board[row][col] == -1) {
            playSound(loseSound);
            gameOver(false);
            return;
        }
        
        if (board[row][col] > 0) {
            buttons[row][col].setText(String.valueOf(board[row][col]));
            buttons[row][col].setForeground(NUMBER_COLORS[board[row][col]-1]);
            buttons[row][col].setBackground(BG_COLOR);//Made with ♡ by Kagame
            buttons[row][col].setBorder(BorderFactory.createLoweredBevelBorder());
        } else {
            buttons[row][col].setBackground(BG_COLOR);
            buttons[row][col].setBorder(BorderFactory.createLoweredBevelBorder());
            
            for (int x = Math.max(0, row-1); x <= Math.min(HEIGHT-1, row+1); x++) {
                for (int y = Math.max(0, col-1); y <= Math.min(WIDTH-1, col+1); y++) {
                    if (!revealed[x][y] && !flagged[x][y]) {
                        revealTile(x, y);
                    }
                }
            }
        }
        
        if (tilesRevealed == (HEIGHT * WIDTH - MINES)) {
            playSound(winSound);
            gameOver(true);
        }
    }

    private void gameOver(boolean won) {
        gameOver = true;
        stopTimer();

        // Reveal all mines
        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                if (board[i][j] == -1) {
                    buttons[i][j].setText("\uD83D\uDCA3");
                    buttons[i][j].setBackground(won ? new Color(144, 238, 144) : new Color(255, 182, 193));
                    buttons[i][j].setOpaque(true);
                }
            }
        }

        // Custom UI settings
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("Button.background", new Color(100, 150, 255));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("SegoeUI", Font.BOLD, 14));
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Create the message
        String message = "<html><div style='width:300px;text-align:center;font-family:Segoe UI;'>" +
            "<div style='background:" + (won ? "#e8f5e9" : "#ffebee") + ";padding:15px;border-radius:10px;'>" +
            "<h2 style='color:" + (won ? "#2e7d32" : "#c62828") + ";margin:0 0 10px 0;'>" +
            (won ? "🎉 You Won!" : "❌ Game Over") + "</h2>" +
            "<div style='background:white;padding:12px;border-radius:8px;margin-bottom:15px;box-shadow:0 2px 4px rgba(0,0,0,0.1);'>" +
            "<p style='font-size:16px;margin:8px 0;'><b>Time:</b> " + getElapsedTime() + " seconds</p>" +
            "<p style='font-size:14px;margin:8px 0;color:#555;'>" + 
            (won ? "You cleared all mines!" : "You hit a mine!") + "</p>" +
            "</div>" +
            "</div></div></html>";

        // Create buttons
        JButton playAgainButton = new JButton("🔁 Play Again");
        JButton homeButton = new JButton("🏠 Home");

        // Style buttons
        for (JButton button : new JButton[]{playAgainButton, homeButton}) {
            button.setBackground(new Color(100, 150, 255));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("SegoeUI", Font.BOLD, 14));
            button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            button.setFocusPainted(false);
        }

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.add(playAgainButton);
        buttonPanel.add(homeButton);

        // Create main content panel
        JPanel contentPanel = new JPanel(new BorderLayout(0, 0));
        contentPanel.setBackground(new Color(240, 240, 240));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.add(new JLabel(message), BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Create border wrapper panel
        JPanel borderPanel = new JPanel(new BorderLayout());
        borderPanel.setBackground(Color.BLACK); // Border color
        borderPanel.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1)); // Border thickness
        borderPanel.add(contentPanel, BorderLayout.CENTER);

        // Create custom dialog
        JDialog dialog = new JDialog(frame, won ? "Victory!" : "Game Over", true);
        dialog.setUndecorated(true);
        dialog.setContentPane(borderPanel); // Use the bordered panel
        dialog.pack();
        dialog.setLocationRelativeTo(frame);

        // Add button actions
        playAgainButton.addActionListener(e -> {
            dialog.dispose();
            resetGame();
            startGame();
        });

        homeButton.addActionListener(e -> {
            dialog.dispose();
            cardLayout.show(cardPanel, "newhome");
        });

        // Display the dialog
        dialog.setVisible(true);

        // Reset UI defaults
        UIManager.put("Button.background", UIManager.get("Panel.background"));
        UIManager.put("Button.foreground", UIManager.get("Label.foreground"));
    }

    private void startGame() {
        gameOver = false;
        gamePaused = false;
        tilesRevealed = 0;
        flagsPlaced = 0;
        flagsLabel.setText("Flags: " + (MINES - flagsPlaced));
        startTime = System.currentTimeMillis();
        totalPausedDuration = 0;
        startTimer();
    }

    private void startTimer() {
        gameTimer = new Timer(1000, e -> {
            timerLabel.setText("Time: " + getElapsedTime());
        });
        gameTimer.start();
    }

    private void stopTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }

    private int getElapsedTime() {
        long currentTime = gamePaused ? pausedTime : System.currentTimeMillis();
        return (int)((currentTime - startTime - totalPausedDuration) / 1000);
    }

    private void togglePause() {
        gamePaused = !gamePaused;

        if (gamePaused) {
            pausedTime = System.currentTimeMillis();
            stopTimer();
            pauseButton.setText("\u23F5"); // Play icon

            // Custom UI settings
            UIManager.put("Button.focus", new Color(0, 0, 0, 0)); // Remove focus border
            UIManager.put("Button.background", new Color(100, 150, 255));
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.font", new Font("SegoeUI", Font.BOLD, 14));

            // Create the message
            String message = "<html><div style='width:300px;text-align:center;font-family:Segoe UI;'>" +
                "<h2 style='color:#e65100;margin:0 0 15px 0;'>⏸ Game Paused</h2>" +
                "<div style='background:white;padding:15px;border-radius:8px;margin-bottom:15px;'>" +
                "<p style='font-size:16px;margin:8px 0;'><b>Time:</b> " + getElapsedTime() + " seconds</p>" +
                "<p style='font-size:14px;margin:8px 0;color:#555;'>What would you like to do?</p>" +
                "</div></div></html>";

            // Create buttons
            JButton resumeButton = new JButton("▶ Resume");
            JButton restartButton = new JButton("🔁 Restart");
            JButton homeButton = new JButton("🏠 Home");

            // Style buttons
            for (JButton button : new JButton[]{resumeButton, restartButton, homeButton}) {
                button.setBackground(new Color(80, 200, 120));
                button.setForeground(Color.WHITE);
                button.setFont(new Font("SegoeUI", Font.BOLD, 14));
                button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
                button.setFocusPainted(false);
            }

            // Create button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            buttonPanel.setBackground(new Color(240, 240, 240));
            buttonPanel.add(resumeButton);
            buttonPanel.add(restartButton);
            buttonPanel.add(homeButton);

            // Create main content panel
            JPanel contentPanel = new JPanel(new BorderLayout(0, 0));
            contentPanel.setBackground(new Color(240, 240, 240));
            contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            contentPanel.add(new JLabel(message), BorderLayout.CENTER);
            contentPanel.add(buttonPanel, BorderLayout.SOUTH);

            // Create border wrapper panel
            JPanel borderPanel = new JPanel(new BorderLayout());
            borderPanel.setBackground(Color.BLACK); // Border color
            borderPanel.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1)); // Border thickness
            borderPanel.add(contentPanel, BorderLayout.CENTER);

            // Create custom dialog
            JDialog dialog = new JDialog(frame, "Pause Menu", true);
            dialog.setUndecorated(true); // Removes title bar and close button
            dialog.setContentPane(borderPanel);
            dialog.pack();
            dialog.setLocationRelativeTo(frame); // Center relative to main window

            // Add button actions
            resumeButton.addActionListener(e -> {
                dialog.dispose();
                gamePaused = false;
                totalPausedDuration += System.currentTimeMillis() - pausedTime;
                pauseButton.setText("\u23F8");
                startTimer();
            });

            restartButton.addActionListener(e -> {
                dialog.dispose();
                resetGame();
                startGame();
            });

            homeButton.addActionListener(e -> {
                dialog.dispose();
                cardLayout.show(cardPanel, "newhome");
                gamePaused = false;
                pauseButton.setText("\u23F8");
            });

            // Display the dialog
            dialog.setVisible(true);

            // Reset UI defaults
            UIManager.put("Button.background", UIManager.get("Panel.background"));
            UIManager.put("Button.foreground", UIManager.get("Label.foreground"));
        } else {
            totalPausedDuration += System.currentTimeMillis() - pausedTime;
            pauseButton.setText("\u23F8");
            startTimer();
        }
    }

    private void resetGame() {
        initializeBoard();
        placeMines();
        calculateNumbers();
        
        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                buttons[i][j].setText("");
                buttons[i][j].setBackground(BG_COLOR);
                buttons[i][j].setBorder(BorderFactory.createRaisedBevelBorder());
                revealed[i][j] = false;
                flagged[i][j] = false;
            }
        }
    }

    private void showInstructions() {
        // Custom UI settings
        UIManager.put("Button.background", new Color(100, 150, 255));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(10, 20, 10, 20));
        UIManager.put("Button.focus", new Color(0, 0, 0, 0)); // Remove focus border

        // Create instructions content
        String instructions = "<html><div style='width:350px;padding:15px;font-family:Segoe UI;'>" +
            "<h1 style='color:#333;text-align:center;margin-top:0;'>How to Play</h1>" +
            "<div style='background:#f5f5f5;padding:15px;border-radius:10px;margin-bottom:15px;box-shadow:0 2px 4px rgba(0,0,0,0.1);'>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'><b>Left-click:</b> Reveal a tile</p>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'><b>Right-click:</b> Place/remove flag</p>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'><b>Goal:</b> Reveal all tiles without mines</p>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'>Numbers show adjacent mines count</p>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'>You have flags equal to number of mines</p>" +
            "</div>" +
            "<div style='text-align:center;color:#666;font-size:13px;'>Made with <span style='color:red;'>♡</span> by Kagame</div>" +
            "</div></html>";

        // Create OK button
        JButton okButton = new JButton("OK");
        okButton.setBackground(new Color(100, 150, 255));
        okButton.setForeground(Color.WHITE);
        okButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        okButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        okButton.setFocusPainted(false);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.add(okButton);

        // Create main content panel
        JPanel contentPanel = new JPanel(new BorderLayout(0, 0));
        contentPanel.setBackground(new Color(240, 240, 240));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.add(new JLabel(instructions), BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Create border wrapper panel
        JPanel borderPanel = new JPanel(new BorderLayout());
        borderPanel.setBackground(Color.BLACK); // Border color
        borderPanel.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1)); // 1px border
        borderPanel.add(contentPanel, BorderLayout.CENTER);

        // Create custom dialog
        JDialog dialog = new JDialog(frame, "Instructions", true);
        dialog.setUndecorated(true); // Removes title bar and close button
        dialog.setContentPane(borderPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(frame); // Center relative to main window

        // Add button action
        okButton.addActionListener(e -> dialog.dispose());

        // Display the dialog
        dialog.setVisible(true);

        // Reset UI defaults
        UIManager.put("Button.background", UIManager.get("Panel.background"));
        UIManager.put("Button.foreground", UIManager.get("Label.foreground"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Minesweeper());
    }
}