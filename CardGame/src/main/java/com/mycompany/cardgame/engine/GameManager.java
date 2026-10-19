/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.engine;

import com.mycompany.cardgame.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
/**
 *
 * @author unnud
 */

public class GameManager {
    // Configurable trap damage settings separated by entity type
    private static int playerTrapDamage = 3;
    private static int enemyTrapDamage = 3;

    private final Tile[][] map;
    private final Player player;
    private final List<Enemy> enemies;
    private final Random random = new Random();
    private boolean gameOver = false;

    public GameManager() {
        MapGenerator generator = new MapGenerator();
        this.map = generator.generateMap();
        
        // Spawn player in center of 50x50 grid
        int startX = 25;
        int startY = 25;
        this.player = new Player(startX, startY);
        this.map[startX][startY] = new Tile(startX, startY, TileType.LAND);

        // Assign player initial cards (2 of each class - REQ-2 3.3.3)
        assignStartingCards(this.player.getHand());

        // Spawn 3 enemies at least 4 tiles away (REQ-2 3.4.3)
        this.enemies = new ArrayList<>();
        spawnEnemies(3, startX, startY);
    }

    public static int getPlayerTrapDamage() {
        return playerTrapDamage;
    }

    public static void setPlayerTrapDamage(int damage) {
        playerTrapDamage = Math.max(1, damage);
    }

    public static int getEnemyTrapDamage() {
        return enemyTrapDamage;
    }

    public static void setEnemyTrapDamage(int damage) {
        enemyTrapDamage = Math.max(1, damage);
    }

    private void assignStartingCards(List<Card> hand) {
        hand.add(generateRandomMovementCard());
        hand.add(generateRandomMovementCard());
        hand.add(generateRandomDamageCard());
        hand.add(generateRandomDamageCard());
        hand.add(generateRandomBlockCard());
        hand.add(generateRandomBlockCard());
    }

    private void spawnEnemies(int count, int playerX, int playerY) {
        int created = 0;
        while (created < count) {
            int ex = random.nextInt(MapGenerator.GRID_SIZE);
            int ey = random.nextInt(MapGenerator.GRID_SIZE);
            
            if (Math.abs(ex - playerX) + Math.abs(ey - playerY) >= 4) {
                Enemy enemy = new Enemy(15, ex, ey);
                assignStartingCards(enemy.getHand());
                enemies.add(enemy);
                
                // Convert enemy spawn tile to LAND
                map[ex][ey] = new Tile(ex, ey, TileType.LAND);
                created++;
            }
        }
    }

    public boolean playMovementCard(MovementCard card) {
        if (gameOver) return false;

        int newX = player.getX() + card.getDeltaX();
        int newY = player.getY() + card.getDeltaY();

        if (newX >= 0 && newX < MapGenerator.GRID_SIZE && newY >= 0 && newY < MapGenerator.GRID_SIZE) {
            player.setPosition(newX, newY);
            evaluateTileEffects(player, newX, newY);
            map[newX][newY] = new Tile(newX, newY, TileType.LAND);
            
            updateEnemyTurns();
            return true;
        }
        return false;
    }

    public boolean playDamageCard(DamageCard card, Enemy target) {
        if (gameOver || !enemies.contains(target)) return false;

        int diffX = Math.abs(player.getX() - target.getX());
        int diffY = Math.abs(player.getY() - target.getY());

        if (diffX <= card.getRangeX() && diffY <= card.getRangeY()) {
            target.takeDamage(card.getValue());
            if (target.getHealth() <= 0) {
                enemies.remove(target);
                checkVictoryCondition();
            }
            updateEnemyTurns();
            return true;
        }
        return false;
    }

    public void playBlockCard(BlockCard card) {
        if (!gameOver) {
            player.addBlock(card.getValue());
            updateEnemyTurns();
        }
    }

    private void updateEnemyTurns() {
        if (gameOver) return;

        for (Enemy enemy : new ArrayList<>(enemies)) {
            if (!enemies.contains(enemy)) continue;

            Tile targetTile = findClosestSpecialTile(enemy.getX(), enemy.getY());

            if (targetTile != null) {
                int dx = Integer.compare(targetTile.getX(), enemy.getX());
                int dy = Integer.compare(targetTile.getY(), enemy.getY());
                moveEnemy(enemy, dx, dy);
            }

            if (enemies.contains(enemy)) {
                executeEnemyTurn(enemy);
            }
        }
    }

    private Tile findClosestSpecialTile(int startX, int startY) {
        Tile closest = null;
        int minDistance = Integer.MAX_VALUE;

        for (int x = 0; x < MapGenerator.GRID_SIZE; x++) {
            for (int y = 0; y < MapGenerator.GRID_SIZE; y++) {
                Tile tile = map[x][y];
                if (tile.getType() == TileType.TREASURE || tile.getType() == TileType.TRAP) {
                    int dist = Math.abs(x - startX) + Math.abs(y - startY);
                    if (dist < minDistance) {
                        minDistance = dist;
                        closest = tile;
                    }
                }
            }
        }
        return closest;
    }

    public void moveEnemy(Enemy enemy, int deltaX, int deltaY) {
        if (gameOver || !enemies.contains(enemy)) return;

        int newX = enemy.getX() + deltaX;
        int newY = enemy.getY() + deltaY;

        if (newX >= 0 && newX < MapGenerator.GRID_SIZE && newY >= 0 && newY < MapGenerator.GRID_SIZE) {
            enemy.setPosition(newX, newY);
            
            evaluateTileEffects(enemy, newX, newY);
            map[newX][newY] = new Tile(newX, newY, TileType.LAND);

            if (enemies.contains(enemy)) {
                checkCombatTriggers();
            }
        }
    }

    private void evaluateTileEffects(Player player, int x, int y) {
        Tile tile = map[x][y];
        if (tile.getType() == TileType.TRAP) {
            player.takeDamage(playerTrapDamage);
            checkDefeatCondition();
        } else if (tile.getType() == TileType.TREASURE) {
            player.setHealth(Math.min(20, player.getHealth() + 3));
        }
    }

    private void evaluateTileEffects(Enemy enemy, int x, int y) {
        Tile tile = map[x][y];
        if (tile.getType() == TileType.TRAP) {
            enemy.takeDamage(enemyTrapDamage);
            if (enemy.getHealth() <= 0) {
                enemies.remove(enemy);
                checkVictoryCondition();
            }
        } else if (tile.getType() == TileType.TREASURE) {
            enemy.heal(3);
        }
    }

    private void checkCombatTriggers() {
        for (Enemy enemy : enemies) {
            if (enemy.getX() == player.getX() && enemy.getY() == player.getY()) {
                executeEnemyTurn(enemy);
            }
        }
    }

    public void executeEnemyTurn(Enemy enemy) {
        if (gameOver) return;

        for (Card card : enemy.getHand()) {
            if (card instanceof DamageCard dmgCard) {
                int diffX = Math.abs(enemy.getX() - player.getX());
                int diffY = Math.abs(enemy.getY() - player.getY());
                if (diffX <= dmgCard.getRangeX() && diffY <= dmgCard.getRangeY()) {
                    player.takeDamage(dmgCard.getValue());
                    checkDefeatCondition();
                    return;
                }
            }
        }
        enemy.addBlock(2);
    }

    private void checkDefeatCondition() {
        if (player.getHealth() <= 0 && !gameOver) {
            gameOver = true;
            System.out.println("DEFEAT! Player health reached 0.");
            scheduleProgramExit();
        }
    }

    private void checkVictoryCondition() {
        if (enemies.isEmpty() && !gameOver) {
            gameOver = true;
            System.out.println("VICTORY! All enemies defeated.");
            scheduleProgramExit();
        }
    }

    private void scheduleProgramExit() {
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                System.exit(0);
            }
        }, 10000);
    }

    private MovementCard generateRandomMovementCard() {
        int dx = random.nextInt(3) - 1;
        int dy = random.nextInt(3) - 1;
        if (dx == 0 && dy == 0) dx = 1;
        return new MovementCard("Step Card", dx, dy);
    }

    private DamageCard generateRandomDamageCard() {
        int damage = random.nextInt(4) + 3;
        return new DamageCard("Strike Card", damage, 1, 1);
    }

    private BlockCard generateRandomBlockCard() {
        int block = random.nextInt(3) + 2;
        return new BlockCard("Shield Card", block);
    }

    public Tile[][] getMap() { return map; }
    public Player getPlayer() { return player; }
    public List<Enemy> getEnemies() { return enemies; }
    public boolean isGameOver() { return gameOver; }
}