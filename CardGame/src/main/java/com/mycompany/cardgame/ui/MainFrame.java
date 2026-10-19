/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.ui;

/**
 *
 * @author unnud
 */
import com.mycompany.cardgame.engine.GameManager;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    private GameManager gameManager;
    private MapPanel mapPanel;
    private HandPanel handPanel;
    private JLabel statusLabel;
    private boolean isBorderless = false;

    public MainFrame() {
        this.setTitle("Card-playing Dungeon Crawler");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Pass game start callback, borderless toggler, and state getter to MainMenuPanel
        MainMenuPanel mainMenuPanel = new MainMenuPanel(
            this::startGame, 
            this::setBorderlessWindowed, 
            this::isBorderless
        );
        mainContainer.add(mainMenuPanel, "MENU");

        this.add(mainContainer);
        cardLayout.show(mainContainer, "MENU");
    }

    public void setBorderlessWindowed(boolean borderless) {
        if (this.isBorderless == borderless) return;

        this.isBorderless = borderless;

        // Dispose temporary native OS window resources to modify undecorated state
        this.dispose();
        this.setUndecorated(borderless);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.setVisible(true);
    }

    public boolean isBorderless() {
        return isBorderless;
    }

    private void startGame() {
        this.gameManager = new GameManager();

        JPanel gamePanel = new JPanel(new BorderLayout());

        // Status Bar
        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        updateStatus();
        gamePanel.add(statusLabel, BorderLayout.NORTH);

        // Map Display
        mapPanel = new MapPanel(gameManager);
        gamePanel.add(mapPanel, BorderLayout.CENTER);

        // Bottom Hand Display
        handPanel = new HandPanel(gameManager, this::refreshGameUI);
        gamePanel.add(handPanel, BorderLayout.SOUTH);

        mainContainer.add(gamePanel, "GAME");
        cardLayout.show(mainContainer, "GAME");
    }

    private void refreshGameUI() {
        updateStatus();
        mapPanel.repaint();
        handPanel.refreshHandView();
    }

    private void updateStatus() {
        if (gameManager != null && statusLabel != null) {
            statusLabel.setText(String.format(
                " Player Health: %d | Block: %d | Active Enemies: %d",
                gameManager.getPlayer().getHealth(),
                gameManager.getPlayer().getBlock(),
                gameManager.getEnemies().size()
            ));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}