package com.mycompany.minesweeper;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

public class DialogHelper {
    
    public static void showInstructions(java.awt.Frame parent) {
        String instructions = "<html><div style='width:350px;padding:15px;font-family:Segoe UI;'>" +
            "<h1 style='color:#333;text-align:center;margin-top:0;'>How to Play</h1>" +
            "<div style='background:#f5f5f5;padding:15px;border-radius:10px;margin-bottom:15px;box-shadow:0 2px 4px rgba(0,0,0,0.1);'>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'><b>Left-click:</b> Reveal a tile</p>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'><b>Right-click:</b> Place/remove flag</p>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'><b>Goal:</b> Reveal all tiles without mines</p>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'>Numbers show adjacent mines count</p>" +
            "<p style='font-size:15px;margin:8px 0;color:#333;'>You have flags equal to number of mines</p>" +
            "</div>" +
            "<div style='text-align:center;color:#666;font-size:13px;'>Made with <span style='color:red;'>♡</span> by Tayog</div>" +
            "</div></html>";
        
        createDialog(parent, "Instructions", instructions, new String[]{"OK"}, 
            new Runnable[]{null}, false);
    }
    
    public static void showFlagLimitDialog(java.awt.Frame parent, int mines) {
        String message = "<html><div style='width:200px;padding:15px;text-align:center;font-family:Segoe UI;'>" +
            "<h3 style='margin-top:0;color:#c62828;'>Flag Limit</h3>" +
            "<p style='font-size:14px;'>You can only place " + mines + " flags!</p>" +
            "</div></html>";
        
        createDialog(parent, "Flag Limit", message, new String[]{"OK"}, 
            new Runnable[]{null}, false);
    }
    
    public static void showGameOverDialog(java.awt.Frame parent, boolean won, int elapsedTime, 
                                        Minesweeper game, GameBoard board) {
        String message = "<html><div style='width:300px;text-align:center;font-family:Segoe UI;'>" +
            "<div style='background:" + (won ? "#e8f5e9" : "#ffebee") + ";padding:15px;border-radius:10px;'>" +
            "<h2 style='color:" + (won ? "#2e7d32" : "#c62828") + ";margin:0 0 10px 0;'>" +
            (won ? "🎉 You Won!" : "❌ Game Over") + "</h2>" +
            "<div style='background:white;padding:12px;border-radius:8px;margin-bottom:15px;box-shadow:0 2px 4px rgba(0,0,0,0.1);'>" +
            "<p style='font-size:16px;margin:8px 0;'><b>Time:</b> " + elapsedTime + " seconds</p>" +
            "<p style='font-size:14px;margin:8px 0;color:#555;'>" + 
            (won ? "You cleared all mines!" : "You hit a mine!") + "</p>" +
            "</div>" +
            "</div></div></html>";
        
        createDialog(parent, won ? "Victory!" : "Game Over", message, 
            new String[]{"🔁 Play Again", "🏠 Home"}, 
            new Runnable[]{
                () -> {
                    game.startGame(board.getWidth(), board.getHeight(), board.getMines());
                },
                () -> {
                    game.showScreen("home");
                }
            }, true);
    }
    
    public static void showPauseDialog(java.awt.Frame parent, GameController controller, 
                                     Minesweeper game, GameBoard board) {
        String message = "<html><div style='width:300px;text-align:center;font-family:Segoe UI;'>" +
            "<h2 style='color:#e65100;margin:0 0 15px 0;'>⏸ Game Paused</h2>" +
            "<div style='background:white;padding:15px;border-radius:8px;margin-bottom:15px;'>" +
            "<p style='font-size:16px;margin:8px 0;'><b>Time:</b> " + controller.getElapsedTime() + " seconds</p>" +
            "<p style='font-size:14px;margin:8px 0;color:#555;'>What would you like to do?</p>" +
            "</div></div></html>";
        
        createDialog(parent, "Pause Menu", message, 
            new String[]{"▶ Resume", "🔁 Restart", "🏠 Home"}, 
            new Runnable[]{
                () -> {
                    controller.setGamePaused(false);
                },
                () -> {
                    game.startGame(board.getWidth(), board.getHeight(), board.getMines());
                },
                () -> {
                    game.showScreen("home");
                    controller.setGamePaused(false);
                }
            }, true);
    }
    
    private static void createDialog(java.awt.Frame parent, String title, String message, 
                                   String[] buttonTexts, Runnable[] actions, boolean hasBorder) {
        setupUIStyles();
        
        JButton[] buttons = new JButton[buttonTexts.length];
        for (int i = 0; i < buttonTexts.length; i++) {
            buttons[i] = createStyledButton(buttonTexts[i]);
        }
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(new Color(240, 240, 240));
        for (JButton button : buttons) {
            buttonPanel.add(button);
        }
        
        JPanel contentPanel = new JPanel(new BorderLayout(0, 0));
        contentPanel.setBackground(new Color(240, 240, 240));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.add(new JLabel(message), BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        JPanel mainPanel = contentPanel;
        if (hasBorder) {
            JPanel borderPanel = new JPanel(new BorderLayout());
            borderPanel.setBackground(Color.BLACK);
            borderPanel.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
            borderPanel.add(contentPanel, BorderLayout.CENTER);
            mainPanel = borderPanel;
        }
        
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setUndecorated(true);
        dialog.setContentPane(mainPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        
        for (int i = 0; i < buttons.length; i++) {
            final int index = i;
            buttons[i].addActionListener(e -> {
                dialog.dispose();
                if (actions[index] != null) {
                    actions[index].run();
                }
            });
        }
        
        dialog.setVisible(true);
        resetUIStyles();
    }
    
    private static void setupUIStyles() {
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("Button.background", new Color(100, 150, 255));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("SegoeUI", Font.BOLD, 14));
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }
    
    private static JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(100, 150, 255));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SegoeUI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        return button;
    }
    
    private static void resetUIStyles() {
        UIManager.put("Button.background", UIManager.get("Panel.background"));
        UIManager.put("Button.foreground", UIManager.get("Label.foreground"));
    }
}