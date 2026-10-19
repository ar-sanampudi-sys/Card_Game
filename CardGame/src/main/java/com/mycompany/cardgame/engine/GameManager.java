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
        // Force spawn tile to LAND
        this.map[startX][startY] = new Tile(startX, startY, TileType.LAND);

        // Assign player initial cards
        assignStartingCards(this.player.getHand());

        // Spawn 3 enemies
        this.enemies = new ArrayList<>();
        spawnEnemies(3, startX, startY);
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
            
            // Check distance is >= 4 tiles
            if (Math.abs(ex - playerX) + Math.abs(ey - playerY) >= 4) {
                Enemy enemy = new Enemy(15, ex, ey);
                assignStartingCards(enemy.getHand());
                enemies.add(enemy);
                created++;
            }
        }
    }

    public boolean playMovementCard(MovementCard card) {
        if (gameOver) return false;

        int newX = player.getX() + card.getDeltaX();
        int newY = player.getY() + card.getDeltaY();

        // Enforce 50x50 boundary limits
        if (newX >= 0 && newX < MapGenerator.GRID_SIZE && newY >= 0 && newY < MapGenerator.GRID_SIZE) {
            player.setPosition(newX, newY);
            evaluateTileEffects(player.getX(), player.getY());
            checkCombatTriggers();
            return true;
        }
        return false; // Out of bounds move
    }

    public boolean playDamageCard(DamageCard card, Enemy target) {
        if (gameOver || !enemies.contains(target)) return false;

        // Verify enemy is within attack range X and range Y
        int diffX = Math.abs(player.getX() - target.getX());
        int diffY = Math.abs(player.getY() - target.getY());

        if (diffX <= card.getRangeX() && diffY <= card.getRangeY()) {
            target.takeDamage(card.getValue());
            if (target.getHealth() <= 0) {
                enemies.remove(target);
                checkVictoryCondition();
            }
            return true;
        }
        return false; // Enemy out of range
    }

    public void playBlockCard(BlockCard card) {
        if (!gameOver) {
            player.addBlock(card.getValue());
        }
    }

    private void evaluateTileEffects(int x, int y) {
        Tile tile = map[x][y];
        if (tile.getType() == TileType.TRAP) {
            player.takeDamage(3); // Damage penalty from trap
            checkDefeatCondition();
        } else if (tile.getType() == TileType.TREASURE) {
            player.setHealth(Math.min(20, player.getHealth() + 3)); // Heal benefit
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

        // Simple enemy AI: play first damage card if within reach, else gain block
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

    // Generic card generators
    private MovementCard generateRandomMovementCard() {
        int dx = random.nextInt(3) - 1; // -1, 0, or 1
        int dy = random.nextInt(3) - 1;
        if (dx == 0 && dy == 0) dx = 1;
        return new MovementCard("Step Card", dx, dy);
    }

    private DamageCard generateRandomDamageCard() {
        int damage = random.nextInt(4) + 3; // 3 to 6 damage
        return new DamageCard("Strike Card", damage, 1, 1);
    }

    private BlockCard generateRandomBlockCard() {
        int block = random.nextInt(3) + 2; // 2 to 4 block
        return new BlockCard("Shield Card", block);
    }

    // Getters
    public Tile[][] getMap() { return map; }
    public Player getPlayer() { return player; }
    public List<Enemy> getEnemies() { return enemies; }
    public boolean isGameOver() { return gameOver; }
}