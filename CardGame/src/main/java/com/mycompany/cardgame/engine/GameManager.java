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
    private static final int ENEMY_ATTACK_PAUSE_TURNS = 2;
    private static final int ENEMY_POST_ATTACK_MOVE_COOLDOWN = 1;
    private static int playerTrapDamage = 3;
    private static int enemyTrapDamage = 3;

    private final Tile[][] map;
    private final Player player;
    private final List<Enemy> enemies;
    private final Random random = new Random();
    private boolean gameOver = false;
    private List<int[]> lastAttackTargets = new ArrayList<>();

    public GameManager() {
        MapGenerator generator = new MapGenerator();
        this.map = generator.generateMap();

        int startX = MapGenerator.GRID_SIZE / 2;
        int startY = MapGenerator.GRID_SIZE / 2;
        this.player = new Player(startX, startY);
        this.map[startX][startY] = new Tile(startX, startY, TileType.LAND);

        assignStartingCards(this.player.getHand());

        this.enemies = new ArrayList<>();
        spawnEnemies(2, startX, startY);
        refreshEnemyIntents();
    }

    public static int getPlayerTrapDamage() { return playerTrapDamage; }
    public static void setPlayerTrapDamage(int damage) { playerTrapDamage = Math.max(1, damage); }

    public static int getEnemyTrapDamage() { return enemyTrapDamage; }
    public static void setEnemyTrapDamage(int damage) { enemyTrapDamage = Math.max(1, damage); }

    public List<int[]> getLastAttackTargets() {
        return lastAttackTargets;
    }

    private void assignStartingCards(List<Card> hand) {
        hand.add(new MovementCard("Forward Step", 0, -1));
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

            if (Math.abs(ex - playerX) + Math.abs(ey - playerY) >= 3) {
                Enemy enemy = new Enemy(15, ex, ey);
                assignStartingCards(enemy.getHand());
                enemies.add(enemy);

                map[ex][ey] = new Tile(ex, ey, TileType.LAND);
                created++;
            }
        }
    }

    public boolean playMovementCard(MovementCard card, Direction direction) {
        if (gameOver || card == null || direction == null) return false;

        int[] delta = card.getDeltaForDirection(direction);
        int newX = player.getX() + delta[0];
        int newY = player.getY() + delta[1];

        if (newX >= 0 && newX < MapGenerator.GRID_SIZE && newY >= 0 && newY < MapGenerator.GRID_SIZE) {
            player.setPosition(newX, newY);
            evaluateTileEffects(player, newX, newY);
            map[newX][newY] = new Tile(newX, newY, TileType.LAND);

            updateEnemyTurns();
            return true;
        }
        return false;
    }

    public boolean playDamageCard(DamageCard card, Direction direction) {
        if (gameOver || card == null || direction == null) return false;

        List<int[]> deltas = card.getDeltasForDirection(direction);
        List<int[]> validTargets = new ArrayList<>();

        for (int[] delta : deltas) {
            int targetX = player.getX() + delta[0];
            int targetY = player.getY() + delta[1];
            if (targetX >= 0 && targetX < MapGenerator.GRID_SIZE && targetY >= 0 && targetY < MapGenerator.GRID_SIZE) {
                validTargets.add(new int[]{targetX, targetY});
            }
        }

        if (validTargets.isEmpty()) {
            return false;
        }

        this.lastAttackTargets = validTargets;

        List<Enemy> defeatedEnemies = new ArrayList<>();
        for (int[] target : validTargets) {
            for (Enemy enemy : enemies) {
                if (enemy.getX() == target[0] && enemy.getY() == target[1] && !defeatedEnemies.contains(enemy)) {
                    enemy.takeDamage(card.getValue());
                    if (enemy.getHealth() <= 0) {
                        defeatedEnemies.add(enemy);
                    }
                }
            }
        }

        if (!defeatedEnemies.isEmpty()) {
            enemies.removeAll(defeatedEnemies);
            checkVictoryCondition();
        }

        updateEnemyTurns();
        return true;
    }

    public void playBlockCard(BlockCard card) {
        if (!gameOver) {
            player.addBlock(card.getValue());
            updateEnemyTurns();
        }
    }

    public List<int[]> getEnemyTargetedTiles(Enemy enemy) {
        List<int[]> targets = new ArrayList<>();
        if (enemy == null || enemy.getPendingAttack() == null || enemy.getPendingAttackDirection() == null) {
            return targets;
        }

        for (int[] delta : enemy.getPendingAttack().getDeltasForDirection(enemy.getPendingAttackDirection())) {
            int tx = enemy.getX() + delta[0];
            int ty = enemy.getY() + delta[1];
            if (tx >= 0 && tx < MapGenerator.GRID_SIZE && ty >= 0 && ty < MapGenerator.GRID_SIZE) {
                targets.add(new int[]{tx, ty});
            }
        }
        return targets;
    }

    private DamageCard pickAttackCardForEnemy(Enemy enemy) {
        for (Card card : enemy.getHand()) {
            if (card instanceof DamageCard dmgCard) {
                return dmgCard;
            }
        }
        return new DamageCard("Claw Strike", 3, 0, -1);
    }

    private Direction chooseAttackDirection(Enemy enemy, DamageCard attack) {
        Direction[] dirs = Direction.values();
        for (Direction dir : dirs) {
            for (int[] delta : attack.getDeltasForDirection(dir)) {
                if (enemy.getX() + delta[0] == player.getX() && enemy.getY() + delta[1] == player.getY()) {
                    return dir;
                }
            }
        }
        return dirs[random.nextInt(dirs.length)];
    }

    private boolean isNearPlayer(Enemy enemy) {
        int diffX = Math.abs(enemy.getX() - player.getX());
        int diffY = Math.abs(enemy.getY() - player.getY());
        return diffX <= 2 && diffY <= 2;
    }

    private void performEnemyMoveStep(Enemy enemy) {
        Tile targetTile = findClosestSpecialTile(enemy.getX(), enemy.getY());
        if (targetTile != null) {
            int dx = Integer.compare(targetTile.getX(), enemy.getX());
            int dy = Integer.compare(targetTile.getY(), enemy.getY());
            moveEnemy(enemy, dx, dy);
        } else {
            Direction[] dirs = Direction.values();
            Direction dir = dirs[random.nextInt(dirs.length)];
            int dx = switch (dir) {
                case UP, DOWN -> 0;
                case LEFT -> -1;
                case RIGHT -> 1;
            };
            int dy = switch (dir) {
                case LEFT, RIGHT -> 0;
                case UP -> -1;
                case DOWN -> 1;
            };
            moveEnemy(enemy, dx, dy);
        }
    }

    private void queueNewAttackIfNear(Enemy enemy) {
        if (enemy.getAttackCooldownTurns() == 0 && enemy.getPendingAttack() == null && isNearPlayer(enemy)) {
            DamageCard attack = pickAttackCardForEnemy(enemy);
            Direction dir = chooseAttackDirection(enemy, attack);
            enemy.queueAttack(attack, dir, ENEMY_ATTACK_PAUSE_TURNS);
        }
    }

    private void refreshEnemyIntents() {
        for (Enemy enemy : enemies) {
            if (enemy.getAttackCooldownTurns() == 0 && enemy.getPendingAttack() == null) {
                queueNewAttackIfNear(enemy);
            }
        }
    }

    private void updateEnemyTurns() {
        if (gameOver) return;

        for (Enemy enemy : new ArrayList<>(enemies)) {
            if (!enemies.contains(enemy)) continue;

            if (enemy.getPendingAttack() != null) {
                if (enemy.getMovePauseTurns() > 0) {
                    // Hold position while telegraphing the queued attack so the player can dodge
                    enemy.decrementMovePauseTurns();
                } else {
                    // Pause finished: execute queued attack, clear it, and enter 1-turn move cooldown
                    executeEnemyTurn(enemy);
                    enemy.clearPendingAttack();
                    enemy.setAttackCooldownTurns(ENEMY_POST_ATTACK_MOVE_COOLDOWN);
                }
            } else if (enemy.getAttackCooldownTurns() > 0) {
                // On cooldown after attacking: move instead of queuing a new attack
                enemy.decrementAttackCooldownTurns();
                performEnemyMoveStep(enemy);
                if (!gameOver && enemies.contains(enemy) && enemy.getAttackCooldownTurns() == 0) {
                    queueNewAttackIfNear(enemy);
                }
            } else {
                queueNewAttackIfNear(enemy);

                if (enemy.getPendingAttack() == null && random.nextBoolean()) {
                    performEnemyMoveStep(enemy);
                }

                if (!gameOver && enemies.contains(enemy)
                        && enemy.getPendingAttack() == null
                        && enemy.getAttackCooldownTurns() == 0
                        && !isNearPlayer(enemy)) {
                    enemy.addBlock(0);
                }
            }
        }

        if (!gameOver) {
            refreshEnemyIntents();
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

        DamageCard attack = enemy.getPendingAttack() != null
            ? enemy.getPendingAttack()
            : pickAttackCardForEnemy(enemy);

        List<int[]> targetedTiles = getEnemyTargetedTiles(enemy);
        if (!targetedTiles.isEmpty()) {
            this.lastAttackTargets = targetedTiles;
        }

        for (int[] tilePos : targetedTiles) {
            if (player.getX() == tilePos[0] && player.getY() == tilePos[1]) {
                player.takeDamage(attack.getValue());
                checkDefeatCondition();
                return;
            }
        }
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
        int type = random.nextInt(4);
        return switch (type) {
            case 0 -> new MovementCard("Straight Dash", 0, -2);
            case 1 -> new MovementCard("Diagonal Leap", 1, -1);
            case 2 -> new MovementCard("Knight Step",   1, -2);
            default-> new MovementCard("Forward Step",  0, -1);
        };
    }

    private DamageCard generateRandomDamageCard() {
        int type = random.nextInt(5);
        return switch (type) {
            case 0 -> new DamageCard(
                "Cleave",
                "Sweeps a 3-tile wide arc in front of you for 4 damage.",
                4,
                List.of(new int[]{0, -1}, new int[]{-1, -1}, new int[]{1, -1})
            );
            case 1 -> new DamageCard(
                "Piercing Lunge",
                "Strikes 2 tiles in a straight line ahead for 5 damage.",
                5,
                List.of(new int[]{0, -1}, new int[]{0, -2})
            );
            case 2 -> new DamageCard(
                "Whirlwind",
                "Hits all 4 adjacent cardinal tiles around you for 3 damage.",
                3,
                List.of(new int[]{0, -1}, new int[]{0, 1}, new int[]{-1, 0}, new int[]{1, 0})
            );
            case 3 -> new DamageCard(
                "Diagonal Slash",
                "Strikes 1 tile diagonally forward-right for 6 damage.",
                6,
                List.of(new int[]{1, -1})
            );
            default -> new DamageCard(
                "Forward Thrust",
                "Strikes 1 tile directly ahead for 7 damage.",
                7,
                List.of(new int[]{0, -1})
            );
        };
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