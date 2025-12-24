package com.mycompany.minesweeper;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class UIComponents {
    
    public static final Color BG_COLOR = new Color(240, 240, 240);
    public static final Color BOARD_COLOR = new Color(220, 220, 220);
    public static final Color FLAG_COLOR = new Color(200, 0, 0);
    public static final Color MINE_COLOR = new Color(50, 50, 50);
    
    public static final Color[] NUMBER_COLORS = {
        Color.BLUE, Color.GREEN, Color.RED, 
        new Color(0, 0, 128), new Color(128, 0, 0),
        new Color(0, 128, 128), Color.BLACK, Color.GRAY
    };
    
    public static void styleButton(JButton button, Color bgColor, int fontSize) {
        button.setFont(new Font("SegoeUI", Font.BOLD, fontSize));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }
    
    public static JButton createGameButton() {
        JButton button = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                super.paintComponent(g2);
            }
        };
        
        button.setPreferredSize(new Dimension(40, 40));
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        button.setFocusPainted(false);
        button.setBackground(BG_COLOR);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        return button;
    }
}