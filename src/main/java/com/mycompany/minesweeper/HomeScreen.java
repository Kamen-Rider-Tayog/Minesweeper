package com.mycompany.minesweeper;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class HomeScreen {
    private JPanel panel;
    private Minesweeper game;
    
    public HomeScreen(Minesweeper game) {
        this.game = game;
        createPanel();
    }
    
    private void createPanel() {
        panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(230, 230, 250));
        
        createTitle();
        createPlayButton();
        createInfoButton();
    }
    
    private void createTitle() {
        JLabel titleLabel = new JLabel("Minesweeper", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SegoeUI", Font.BOLD, 48));
        titleLabel.setForeground(new Color(70, 70, 70));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(100, 0, 100, 0));
        panel.add(titleLabel, BorderLayout.CENTER);
    }
    
    private void createPlayButton() {
        JButton playButton = new JButton("PLAY");
        UIComponents.styleButton(playButton, new Color(0, 150, 136), 24);
        playButton.addActionListener(e -> game.showScreen("difficulty"));
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 100, 50, 100));
        buttonPanel.add(playButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void createInfoButton() {
        JButton infoButton = new JButton("\uD83D\uDEC8");
        infoButton.setFont(new Font("SegoeUI", Font.PLAIN, 24));
        infoButton.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        infoButton.setContentAreaFilled(false);
        infoButton.setFocusPainted(false);
        infoButton.addActionListener(e -> showInstructions());
        
        JPanel topRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topRightPanel.setOpaque(false);
        topRightPanel.add(infoButton);
        panel.add(topRightPanel, BorderLayout.NORTH);
    }
    
    private void showInstructions() {
        DialogHelper.showInstructions(game.getFrame());
    }
    
    public JPanel getPanel() {
        return panel;
    }
}