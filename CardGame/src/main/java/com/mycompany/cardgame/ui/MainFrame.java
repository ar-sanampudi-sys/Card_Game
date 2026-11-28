/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.ui;

/**
 *
 * @author unnud
 */
import com.mycompany.cardgame.engine.*;
import com.mycompany.cardgame.model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    private GameManager gameManager;
    private MapPanel mapPanel;
    private HandPanel handPanel;
    private JLabel statusLabel;
    private boolean isBorderless = false;
    private boolean gameOverPromptShown = false;

    public MainFrame() {
        this.setTitle("Card-playing Dungeon Crawler");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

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
        this.gameOverPromptShown = false;

        JPanel gamePanel = new JPanel(new BorderLayout());

        // Status Header
        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        updateStatus();
        gamePanel.add(statusLabel, BorderLayout.NORTH);

        // Grid Map Panel
        mapPanel = new MapPanel(gameManager);
        gamePanel.add(mapPanel, BorderLayout.CENTER);

        // Hand Panel (with MapPanel reference for hover highlights)
        handPanel = new HandPanel(gameManager, mapPanel, this::refreshGameUI);
        gamePanel.add(handPanel, BorderLayout.SOUTH);

        mainContainer.add(gamePanel, "GAME");
        cardLayout.show(mainContainer, "GAME");
    }

    private void refreshGameUI() {
        updateStatus();
        mapPanel.repaint();
        handPanel.refreshHandView();

        if (gameManager != null && gameManager.isGameOver() && !gameOverPromptShown) {
            gameOverPromptShown = true;

            if (gameManager.getPlayer().getHealth() <= 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "DEFEAT! Your health reached 0.",
                    "Game Over",
                    JOptionPane.ERROR_MESSAGE
                );
            } else if (gameManager.getEnemies().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "VICTORY! All dungeon enemies have been defeated!",
                    "Victory",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }

    private void updateStatus() {
        if (gameManager != null && statusLabel != null) {
            List<String> intents = new ArrayList<>();
            for (Enemy enemy : gameManager.getEnemies()) {
                if (enemy.getPendingAttack() != null) {
                    intents.add(String.format(
                        "%s (%d dmg, pause:%d)",
                        enemy.getPendingAttack().getName(),
                        enemy.getPendingAttack().getValue(),
                        enemy.getMovePauseTurns()
                    ));
                }
            }

            String intentSummary = intents.isEmpty()
                ? "None"
                : String.join(", ", intents);

            statusLabel.setText(String.format(
                " Player Health: %d | Block: %d | Active Enemies: %d | Incoming Attacks: %s",
                gameManager.getPlayer().getHealth(),
                gameManager.getPlayer().getBlock(),
                gameManager.getEnemies().size(),
                intentSummary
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