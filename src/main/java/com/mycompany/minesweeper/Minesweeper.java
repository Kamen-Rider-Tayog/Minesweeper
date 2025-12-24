package com.mycompany.minesweeper;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class Minesweeper {
    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private GameController gameController;
    private SoundManager soundManager;
    
    public Minesweeper() {
        initialize();
    }
    
    private void initialize() {
        soundManager = new SoundManager();
        gameController = new GameController(); // Fixed: No parameter needed
        
        frame = new JFrame("Minesweeper");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 550);
        frame.setLocationRelativeTo(null);
        frame.setUndecorated(false);
        
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        createScreens();
        
        frame.add(cardPanel);
        frame.setVisible(true);
    }
    
    private void createScreens() {
        HomeScreen homeScreen = new HomeScreen(this);
        DifficultyScreen difficultyScreen = new DifficultyScreen(this);
        
        cardPanel.add(homeScreen.getPanel(), "home");
        cardPanel.add(difficultyScreen.getPanel(), "difficulty");
    }
    
    public void showScreen(String screenName) {
        cardLayout.show(cardPanel, screenName);
    }
    
    public void startGame(int width, int height, int mines) {
        GameScreen gameScreen = new GameScreen(this, width, height, mines);
        cardPanel.add(gameScreen.getPanel(), "game");
        showScreen("game");
    }
    
    public JFrame getFrame() {
        return frame;
    }
    
    public SoundManager getSoundManager() {
        return soundManager;
    }
    
    public GameController getGameController() {
        return gameController;
    }
}