package com.mycompany.minesweeper;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DifficultyScreen {
    private JPanel panel;
    private Minesweeper game;
    
    public DifficultyScreen(Minesweeper game) {
        this.game = game;
        createPanel();
    }
    
    private void createPanel() {
        panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(230, 230, 250));
        
        createTitle();
        createDifficultyButtons();
        createBackButton();
    }
    
    private void createTitle() {
        JLabel titleLabel = new JLabel("Choose Difficulty", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SegoeUI", Font.BOLD, 36));
        titleLabel.setForeground(new Color(70, 70, 70));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 30, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
    }
    
    private void createDifficultyButtons() {
        JPanel buttonsPanel = new JPanel(new GridLayout(3, 1, 0, 15));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        buttonsPanel.setOpaque(false);
        
        JButton beginnerButton = new JButton("Beginner (8×8, 10 mines)");
        UIComponents.styleButton(beginnerButton, new Color(9, 35, 39), 18);
        beginnerButton.addActionListener(e -> game.startGame(8, 8, 10));
        
        JButton intermediateButton = new JButton("Intermediate (16×16, 50 mines)");
        UIComponents.styleButton(intermediateButton, new Color(11, 83, 81), 18);
        intermediateButton.addActionListener(e -> game.startGame(16, 16, 50));
        
        JButton expertButton = new JButton("Expert (16×32, 99 mines)");
        UIComponents.styleButton(expertButton, new Color(0, 169, 165), 18);
        expertButton.addActionListener(e -> game.startGame(32, 16, 99));
        
        buttonsPanel.add(beginnerButton);
        buttonsPanel.add(intermediateButton);
        buttonsPanel.add(expertButton);
        panel.add(buttonsPanel, BorderLayout.CENTER);
    }
    
    private void createBackButton() {
        JButton backButton = new JButton("Back");
        UIComponents.styleButton(backButton, new Color(150, 150, 150), 16);
        backButton.addActionListener(e -> game.showScreen("home"));
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        bottomPanel.add(backButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);
    }
    
    public JPanel getPanel() {
        return panel;
    }
}