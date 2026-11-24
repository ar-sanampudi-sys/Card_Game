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
import com.mycompany.cardgame.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class HandPanel extends JPanel {
    private final GameManager gameManager;
    private final MapPanel mapPanel;
    private final Runnable onTurnPlayed;
    private final JLabel tooltipLabel;
    private final JPanel cardsContainer;

    public HandPanel(GameManager gameManager, MapPanel mapPanel, Runnable onTurnPlayed) {
        this.gameManager = gameManager;
        this.mapPanel = mapPanel;
        this.onTurnPlayed = onTurnPlayed;

        this.setLayout(new BorderLayout());
        this.setPreferredSize(new Dimension(800, 220));
        this.setBackground(new Color(30, 30, 30));

        tooltipLabel = new JLabel(" Hover over a card to view details", SwingConstants.CENTER);
        tooltipLabel.setForeground(Color.WHITE);
        tooltipLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
        tooltipLabel.setPreferredSize(new Dimension(800, 30));
        this.add(tooltipLabel, BorderLayout.NORTH);

        cardsContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        cardsContainer.setBackground(new Color(30, 30, 30));
        this.add(cardsContainer, BorderLayout.CENTER);

        refreshHandView();
    }

    public void refreshHandView() {
        cardsContainer.removeAll();

        if (gameManager != null && gameManager.getPlayer() != null) {
            List<Card> hand = gameManager.getPlayer().getHand();
            for (Card card : hand) {
                JButton cardBtn = createCardButton(card);
                cardsContainer.add(cardBtn);
            }
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    private JButton createCardButton(Card card) {
        JButton btn = new JButton(card.getName());
        btn.setPreferredSize(new Dimension(130, 140));
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);

        // Color coding by card category
        if (card instanceof MovementCard) {
            btn.setBackground(new Color(70, 130, 180)); // Steel Blue
            btn.setForeground(Color.WHITE);
        } else if (card instanceof DamageCard) {
            btn.setBackground(new Color(178, 34, 34));  // Crimson
            btn.setForeground(Color.WHITE);
        } else if (card instanceof BlockCard) {
            btn.setBackground(new Color(46, 139, 87));  // Sea Green
            btn.setForeground(Color.WHITE);
        }

        // Mouse Hover Listeners for Tooltips & Map Preview
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                tooltipLabel.setText(card.getDescription());
                if (card instanceof MovementCard moveCard) {
                    mapPanel.setHoveredMovementCard(moveCard);
                }
                if (card instanceof DamageCard damCard) {
                    mapPanel.setHoveredDamageCard(damCard);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tooltipLabel.setText(" Hover over a card to view details");
                if (card instanceof MovementCard) {
                    mapPanel.setHoveredMovementCard(null);
                }
                if (card instanceof DamageCard) {
                    mapPanel.setHoveredDamageCard(null);
                }
            }
        });

        // Click Event Listeners
        btn.addActionListener(e -> {
            if (gameManager.isGameOver()) return;

            if (card instanceof MovementCard moveCard) {
                promptAndPlayMovementCard(moveCard);
            } else if (card instanceof DamageCard dmgCard) {
                promptAndPlayDamageCard(dmgCard);
            } else if (card instanceof BlockCard blockCard) {
                gameManager.playBlockCard(blockCard);
                onTurnPlayed.run();
            }
        });

        return btn;
    }

    private void promptAndPlayMovementCard(MovementCard moveCard) {
        String[] options = {"UP (▲)", "DOWN (▼)", "LEFT (◀)", "RIGHT (▶)", "Cancel"};
        int choice = JOptionPane.showOptionDialog(
            this,
            "Select direction to play " + moveCard.getName() + ":",
            "Movement Direction",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        Direction direction = switch (choice) {
            case 0 -> Direction.UP;
            case 1 -> Direction.DOWN;
            case 2 -> Direction.LEFT;
            case 3 -> Direction.RIGHT;
            default -> null;
        };

        if (direction != null) {
            mapPanel.setHoveredMovementCard(null);
            boolean moved = gameManager.playMovementCard(moveCard, direction);
            if (!moved) {
                JOptionPane.showMessageDialog(this, "Cannot move out of map boundaries!", "Invalid Move", JOptionPane.WARNING_MESSAGE);
            } else {
                onTurnPlayed.run();
            }
        }
    }

    private void promptAndPlayDamageCard(DamageCard dmgCard) {
        String[] options = {"UP (▲)", "DOWN (▼)", "LEFT (◀)", "RIGHT (▶)", "Cancel"};
        int choice = JOptionPane.showOptionDialog(
            this,
            "Select direction to attack with " + dmgCard.getName() + ":",
            "Attack Direction",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        Direction direction = switch (choice) {
            case 0 -> Direction.UP;
            case 1 -> Direction.DOWN;
            case 2 -> Direction.LEFT;
            case 3 -> Direction.RIGHT;
            default -> null;
        };

        if (direction != null) {
            mapPanel.setHoveredDamageCard(null);
            boolean executed = gameManager.playDamageCard(dmgCard, direction);
            if (!executed) {
                JOptionPane.showMessageDialog(this, "Attack target is out of map boundaries!", "Invalid Attack", JOptionPane.WARNING_MESSAGE);
            } else {
                mapPanel.showAttackEffect(gameManager.getLastAttackTargets());
                onTurnPlayed.run();
            }
        }
    }
}