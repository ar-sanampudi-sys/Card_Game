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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MapPanel extends JPanel {
    private final GameManager gameManager;
    private Consumer<Tile> onTileHover;
    private MovementCard hoveredMovementCard = null;
    private DamageCard hoveredDamageCard = null;
    private List<int[]> activeAttackTiles = new ArrayList<>();
    private final Timer attackFlashTimer;

    public MapPanel(GameManager gameManager) {
        this.gameManager = gameManager;
        this.setBackground(Color.BLACK);

        this.attackFlashTimer = new Timer(400, e -> {
            activeAttackTiles.clear();
            repaint();
        });
        this.attackFlashTimer.setRepeats(false);

        MouseAdapter hoverAdapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHoveredTile(e.getX(), e.getY());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (onTileHover != null) {
                    onTileHover.accept(null);
                }
            }
        };
        this.addMouseMotionListener(hoverAdapter);
        this.addMouseListener(hoverAdapter);
    }

    public void setOnTileHover(Consumer<Tile> onTileHover) {
        this.onTileHover = onTileHover;
    }

    private void updateHoveredTile(int mouseX, int mouseY) {
        if (onTileHover == null || gameManager == null) return;

        int gridCount = MapGenerator.GRID_SIZE;
        int tileSize = Math.min(getWidth(), getHeight()) / gridCount;
        if (tileSize < 1) {
            onTileHover.accept(null);
            return;
        }

        int offsetX = (getWidth() - (tileSize * gridCount)) / 2;
        int offsetY = (getHeight() - (tileSize * gridCount)) / 2;

        int gx = (mouseX - offsetX) / tileSize;
        int gy = (mouseY - offsetY) / tileSize;

        boolean withinGrid = mouseX >= offsetX && mouseX < offsetX + (tileSize * gridCount)
                && mouseY >= offsetY && mouseY < offsetY + (tileSize * gridCount)
                && gx >= 0 && gx < gridCount && gy >= 0 && gy < gridCount;

        if (withinGrid) {
            onTileHover.accept(gameManager.getMap()[gx][gy]);
        } else {
            onTileHover.accept(null);
        }
    }

    public void setHoveredMovementCard(MovementCard card) {
        this.hoveredMovementCard = card;
        this.hoveredDamageCard = null;
        repaint();
    }

    public void setHoveredDamageCard(DamageCard card) {
        this.hoveredDamageCard = card;
        this.hoveredMovementCard = null;
        repaint();
    }

    public void showAttackEffect(List<int[]> targetTiles) {
        this.activeAttackTiles = new ArrayList<>(targetTiles);
        repaint();
        attackFlashTimer.restart();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (gameManager == null) return;

        Graphics2D g2d = (Graphics2D) g;
        int gridCount = MapGenerator.GRID_SIZE;
        int tileSize = Math.min(getWidth(), getHeight()) / gridCount;
        if (tileSize < 1) tileSize = 1;

        int offsetX = (getWidth() - (tileSize * gridCount)) / 2;
        int offsetY = (getHeight() - (tileSize * gridCount)) / 2;

        Tile[][] map = gameManager.getMap();

        // 1. Render Map Tiles
        for (int x = 0; x < gridCount; x++) {
            for (int y = 0; y < gridCount; y++) {
                Tile tile = map[x][y];
                int px = offsetX + (x * tileSize);
                int py = offsetY + (y * tileSize);

                if (tile.getType() == TileType.LAND) {
                    g2d.setColor(new Color(40, 40, 40));
                } else if (tile.getType() == TileType.TREASURE) {
                    g2d.setColor(new Color(218, 165, 32)); // Gold
                } else if (tile.getType() == TileType.TRAP) {
                    g2d.setColor(new Color(178, 34, 34));  // Crimson Trap
                } else if (tile.getType() == TileType.EXIT) {
                    g2d.setColor(new Color(0, 180, 70));  // Green Exit
                }

                g2d.fillRect(px, py, tileSize - 1, tileSize - 1);
            }
        }

        // 2. Render Telegraphed Enemy Attack Target Tiles
        for (Enemy enemy : gameManager.getEnemies()) {
            for (int[] target : gameManager.getEnemyTargetedTiles(enemy)) {
                int tx = offsetX + (target[0] * tileSize);
                int ty = offsetY + (target[1] * tileSize);

                g2d.setColor(new Color(220, 20, 60, 145));
                g2d.fillRect(tx, ty, tileSize - 1, tileSize - 1);

                g2d.setColor(Color.MAGENTA);
                g2d.drawRect(tx, ty, tileSize - 1, tileSize - 1);
            }
        }

        Player player = gameManager.getPlayer();

        // 3. Render Hover Movement Indicators (Cyan)
        if (hoveredMovementCard != null && player != null) {
            for (Direction dir : Direction.values()) {
                int[] delta = hoveredMovementCard.getDeltaForDirection(dir);
                int targetX = player.getX() + delta[0];
                int targetY = player.getY() + delta[1];

                if (targetX >= 0 && targetX < gridCount && targetY >= 0 && targetY < gridCount) {
                    int hx = offsetX + (targetX * tileSize);
                    int hy = offsetY + (targetY * tileSize);

                    g2d.setColor(new Color(0, 230, 255, 160));
                    g2d.fillRect(hx, hy, tileSize - 1, tileSize - 1);

                    g2d.setColor(Color.CYAN);
                    g2d.drawRect(hx, hy, tileSize - 1, tileSize - 1);

                    drawArrow(g2d, dir, hx, hy, tileSize);
                }
            }
        }

        // 4. Render Hover Damage Attack Indicators (High-Contrast Amber/Yellow)
        if (hoveredDamageCard != null && player != null) {
            for (Direction dir : Direction.values()) {
                List<int[]> deltas = hoveredDamageCard.getDeltasForDirection(dir);
                for (int i = 0; i < deltas.size(); i++) {
                    int[] delta = deltas.get(i);
                    int targetX = player.getX() + delta[0];
                    int targetY = player.getY() + delta[1];

                    if (targetX >= 0 && targetX < gridCount && targetY >= 0 && targetY < gridCount) {
                        int hx = offsetX + (targetX * tileSize);
                        int hy = offsetY + (targetY * tileSize);

                        g2d.setColor(new Color(255, 140, 0, 175));
                        g2d.fillRect(hx, hy, tileSize - 1, tileSize - 1);

                        g2d.setColor(Color.YELLOW);
                        g2d.drawRect(hx, hy, tileSize - 1, tileSize - 1);

                        if (i == 0) {
                            drawArrow(g2d, dir, hx, hy, tileSize);
                        }
                    }
                }
            }
        }

        // 5. Render Active Attack Slash Effect (400ms Flash on Play)
        if (!activeAttackTiles.isEmpty()) {
            Stroke oldStroke = g2d.getStroke();
            g2d.setStroke(new BasicStroke(2.5f));

            for (int[] target : activeAttackTiles) {
                int ax = offsetX + (target[0] * tileSize);
                int ay = offsetY + (target[1] * tileSize);

                g2d.setColor(new Color(255, 40, 40, 200));
                g2d.fillRect(ax, ay, tileSize - 1, tileSize - 1);

                g2d.setColor(Color.WHITE);
                g2d.drawLine(ax + 2, ay + 2, ax + tileSize - 3, ay + tileSize - 3);
                g2d.drawLine(ax + tileSize - 3, ay + 2, ax + 2, ay + tileSize - 3);
            }
            g2d.setStroke(oldStroke);
        }

        // 6. Render Enemies (Red Circles)
        for (Enemy enemy : gameManager.getEnemies()) {
            int ex = offsetX + (enemy.getX() * tileSize);
            int ey = offsetY + (enemy.getY() * tileSize);

            g2d.setColor(Color.RED);
            g2d.fillOval(ex, ey, tileSize - 1, tileSize - 1);

            if (enemy.getPendingAttack() != null) {
                g2d.setColor(Color.MAGENTA);
                g2d.drawOval(ex - 1, ey - 1, tileSize + 1, tileSize + 1);
            }
        }

        // 7. Render Player (Bright Lime Circle)
        if (player != null) {
            g2d.setColor(new Color(140, 255, 120));
            int px = offsetX + (player.getX() * tileSize);
            int py = offsetY + (player.getY() * tileSize);
            g2d.fillOval(px, py, tileSize - 1, tileSize - 1);
        }
    }

    private void drawArrow(Graphics2D g2d, Direction dir, int hx, int hy, int tileSize) {
        String arrow = switch (dir) {
            case UP -> "▲";
            case DOWN -> "▼";
            case LEFT -> "◀";
            case RIGHT -> "▶";
        };
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, tileSize - 2)));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = hx + (tileSize - fm.stringWidth(arrow)) / 2;
        int textY = hy + ((tileSize + fm.getAscent()) / 2) - 2;
        g2d.drawString(arrow, textX, textY);
    }
}