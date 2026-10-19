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
import com.mycompany.cardgame.model.Tile;
import com.mycompany.cardgame.model.TileType;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;

public class MapPanel extends JPanel {
    private final GameManager gameManager;

    public MapPanel(GameManager gameManager) {
        this.gameManager = gameManager;
        this.setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Tile[][] map = gameManager.getMap();

        // Calculate dynamic tile size and offsets based on current screen panel dimensions
        int tileSize = Math.max(1, Math.min(getWidth(), getHeight()) / 50);
        int offsetX = (getWidth() - (tileSize * 50)) / 2;
        int offsetY = (getHeight() - (tileSize * 50)) / 2;

        // 1. Render Map Grid Spaces (REQ-1 3.2.3)
        for (int x = 0; x < 50; x++) {
            for (int y = 0; y < 50; y++) {
                Tile tile = map[x][y];
                if (tile.getType() == TileType.LAND) {
                    g.setColor(new Color(220, 220, 220));
                } else if (tile.getType() == TileType.TREASURE) {
                    g.setColor(new Color(255, 215, 0));
                } else if (tile.getType() == TileType.TRAP) {
                    g.setColor(new Color(220, 20, 60));
                }
                g.fillRect(offsetX + (x * tileSize), offsetY + (y * tileSize), tileSize - 1, tileSize - 1);
            }
        }

        // 2. Render Enemies
        g.setColor(new Color(139, 0, 0));
        for (Enemy enemy : gameManager.getEnemies()) {
            g.fillOval(offsetX + (enemy.getX() * tileSize), offsetY + (enemy.getY() * tileSize), tileSize, tileSize);
        }

        // 3. Render Player Character
        g.setColor(new Color(30, 144, 255));
        int px = gameManager.getPlayer().getX();
        int py = gameManager.getPlayer().getY();
        g.fillOval(offsetX + (px * tileSize), offsetY + (py * tileSize), tileSize, tileSize);
    }
}