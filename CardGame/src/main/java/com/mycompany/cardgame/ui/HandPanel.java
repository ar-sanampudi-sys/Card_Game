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

public class HandPanel extends JPanel {
    private final GameManager gameManager;
    private final JLabel descriptionLabel;
    private final JPanel cardsContainer;
    private final Runnable refreshCallback;

    public HandPanel(GameManager gameManager, Runnable refreshCallback) {
        this.gameManager = gameManager;
        this.refreshCallback = refreshCallback;
        this.setLayout(new BorderLayout());
        this.setPreferredSize(new Dimension(600, 200)); // Bottom 1/3 area allocation
        this.setBorder(BorderFactory.createTitledBorder("Player Hand & Card Details"));

        // Description panel for mouseover card inspection (REQ-4 3.3.3)
        descriptionLabel = new JLabel("Hover over a card to inspect its effect.", SwingConstants.CENTER);
        descriptionLabel.setPreferredSize(new Dimension(600, 30));
        descriptionLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        this.add(descriptionLabel, BorderLayout.NORTH);

        cardsContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        this.add(cardsContainer, BorderLayout.CENTER);

        refreshHandView();
    }

    public void refreshHandView() {
        cardsContainer.removeAll();
        Player player = gameManager.getPlayer();

        for (Card card : player.getHand()) {
            JButton cardButton = new JButton(card.getName());
            cardButton.setPreferredSize(new Dimension(110, 80));

            // Set visual colors according to card subclass (REQ-3 3.3.3)
            if (card instanceof MovementCard) cardButton.setBackground(new Color(173, 216, 230));
            else if (card instanceof DamageCard) cardButton.setBackground(new Color(255, 182, 193));
            else if (card instanceof BlockCard) cardButton.setBackground(new Color(144, 238, 144));

            // Mouse hover listener displaying effect text (REQ-4 3.3.3)
            cardButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    descriptionLabel.setText(card.getDescription());
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    descriptionLabel.setText("Hover over a card to inspect its effect.");
                }
            });

            // Card click action handler
            cardButton.addActionListener(e -> {
                if (card instanceof MovementCard mCard) {
                    gameManager.playMovementCard(mCard);
                } else if (card instanceof BlockCard bCard) {
                    gameManager.playBlockCard(bCard);
                } else if (card instanceof DamageCard dCard) {
                    if (!gameManager.getEnemies().isEmpty()) {
                        // Attacks closest enemy target
                        gameManager.playDamageCard(dCard, gameManager.getEnemies().get(0));
                    }
                }
                refreshCallback.run(); // Redraw UI state
            });

            cardsContainer.add(cardButton);
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }
}