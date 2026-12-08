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
import com.mycompany.cardgame.model.Enemy;
import com.mycompany.cardgame.model.Player;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class StatusSidePanels {

    /**
     * Left-side panel displaying the player's health bar and block stat.
     */
    public static class PlayerStatusPanel extends JPanel {
        private final GameManager gameManager;
        private final JProgressBar hpBar;
        private final JLabel blockLabel;

        public PlayerStatusPanel(GameManager gameManager) {
            this.gameManager = gameManager;
            this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            this.setPreferredSize(new Dimension(210, 0));
            this.setBackground(new Color(26, 28, 34));
            this.setBorder(new EmptyBorder(16, 14, 16, 14));

            JLabel titleLabel = new JLabel("PLAYER STATUS");
            titleLabel.setForeground(new Color(120, 220, 140));
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
            titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            this.add(titleLabel);
            this.add(Box.createVerticalStrut(14));

            JLabel hpTitle = new JLabel("Health");
            hpTitle.setForeground(Color.LIGHT_GRAY);
            hpTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
            hpTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            this.add(hpTitle);
            this.add(Box.createVerticalStrut(6));

            hpBar = new JProgressBar(0, 20);
            hpBar.setStringPainted(true);
            hpBar.setPreferredSize(new Dimension(180, 24));
            hpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
            hpBar.setAlignmentX(Component.LEFT_ALIGNMENT);
            hpBar.setBackground(new Color(55, 55, 62));
            hpBar.setForeground(new Color(46, 184, 92));
            this.add(hpBar);
            this.add(Box.createVerticalStrut(14));

            blockLabel = new JLabel("Block: 0");
            blockLabel.setForeground(new Color(110, 195, 255));
            blockLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
            blockLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            this.add(blockLabel);

            refresh();
        }
        
        public void refresh() {
            if (gameManager == null || gameManager.getPlayer() == null) return;

            Player player = gameManager.getPlayer();
            int currentHp = Math.max(0, player.getHealth());
            int maxHp = Math.max(20, currentHp);

            hpBar.setMaximum(maxHp);
            hpBar.setValue(currentHp);
            hpBar.setString(currentHp + " / " + maxHp);

            if (currentHp <= maxHp * 0.3) {
                hpBar.setForeground(new Color(210, 55, 55));
            } else if (currentHp <= maxHp * 0.6) {
                hpBar.setForeground(new Color(225, 165, 35));
            } else {
                hpBar.setForeground(new Color(46, 184, 92));
            }

            blockLabel.setText("Block: " + player.getBlock());
            revalidate();
            repaint();
        }
    }

    /**
     * Right-side panel displaying health bars and queued attack details for every active enemy.
     */
    public static class EnemyStatusPanel extends JPanel {
        private final GameManager gameManager;
        private final JPanel listContainer;

        public EnemyStatusPanel(GameManager gameManager) {
            this.gameManager = gameManager;
            this.setLayout(new BorderLayout());
            this.setPreferredSize(new Dimension(230, 0));
            this.setBackground(new Color(26, 28, 34));
            this.setBorder(new EmptyBorder(16, 14, 16, 14));

            JLabel titleLabel = new JLabel("ENEMIES");
            titleLabel.setForeground(new Color(240, 110, 110));
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
            titleLabel.setBorder(new EmptyBorder(0, 0, 12, 0));
            this.add(titleLabel, BorderLayout.NORTH);

            listContainer = new JPanel();
            listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
            listContainer.setBackground(new Color(26, 28, 34));
            this.add(listContainer, BorderLayout.CENTER);

            refresh();
        }

        public void refresh() {
            listContainer.removeAll();

            if (gameManager != null) {
                List<Enemy> enemies = gameManager.getEnemies();
                if (enemies.isEmpty()) {
                    JLabel clearedLabel = new JLabel("All enemies defeated");
                    clearedLabel.setForeground(Color.LIGHT_GRAY);
                    clearedLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
                    clearedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                    listContainer.add(clearedLabel);
                } else {
                    for (int i = 0; i < enemies.size(); i++) {
                        Enemy enemy = enemies.get(i);
                        listContainer.add(createEnemyRow(enemy, i + 1));
                        listContainer.add(Box.createVerticalStrut(14));
                    }
                }
            }

            listContainer.revalidate();
            listContainer.repaint();
        }

        private JPanel createEnemyRow(Enemy enemy, int index) {
            boolean hasAttack = enemy.getPendingAttack() != null;

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(new Color(38, 41, 50));
            card.setBorder(new EmptyBorder(10, 10, 10, 10));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, hasAttack ? 104 : 84));

            String headerText = "Enemy #" + index + "  (" + enemy.getX() + "," + enemy.getY() + ")";
            JLabel nameLabel = new JLabel(headerText);
            nameLabel.setForeground(hasAttack ? Color.YELLOW : Color.WHITE);
            nameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
            nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(nameLabel);
            card.add(Box.createVerticalStrut(6));

            int hp = Math.max(0, enemy.getHealth());
            int maxHp = Math.max(15, hp);

            JProgressBar bar = new JProgressBar(0, maxHp);
            bar.setValue(hp);
            bar.setStringPainted(true);
            bar.setString(hp + " / " + maxHp + " HP");
            bar.setPreferredSize(new Dimension(180, 20));
            bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
            bar.setAlignmentX(Component.LEFT_ALIGNMENT);
            bar.setBackground(new Color(60, 60, 68));
            bar.setForeground(new Color(215, 60, 60));
            card.add(bar);

            if (hasAttack) {
                card.add(Box.createVerticalStrut(6));
                JLabel attackLabel = new JLabel(String.format(
                    "Attack: %d DMG | Pause: %d turn(s)",
                    enemy.getPendingAttack().getValue(),
                    enemy.getMovePauseTurns()
                ));
                attackLabel.setForeground(Color.YELLOW);
                attackLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
                attackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.add(attackLabel);
            }

            if (enemy.getBlock() > 0) {
                card.add(Box.createVerticalStrut(4));
                JLabel blk = new JLabel("Block: " + enemy.getBlock());
                blk.setForeground(new Color(110, 195, 255));
                blk.setFont(new Font("SansSerif", Font.PLAIN, 11));
                blk.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.add(blk);
            }

            return card;
        }
    }
}