/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.engine;

import com.mycompany.cardgame.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Consumer;
/**
 *
 * @author unnud
 */

public class GameManager {
    private static final int ENEMY_ATTACK_PAUSE_TURNS = 2;
    private static final int ENEMY_POST_ATTACK_MOVE_COOLDOWN = 1;
    private static final int CARDS_DRAWN_PER_TURN = 3;

    private static int enemySpawnCount = 2;
    private static int playerMaxHealth = 20;
    private static int enemyMaxHealth = 15;
    private static int playerDamageBonus = 0;
    private static int enemyDamageBonus = 0;
    private static int playerTrapDamage = 3;
    private static int enemyTrapDamage = 3;

    private final Tile[][] map;
    private final Player player;
    private final List<Enemy> enemies;
    private final List<Card> drawPile = new ArrayList<>();
    private final List<Card> discardPile = new ArrayList<>();
    private final Random random = new Random();

    private Consumer<Card> onTreasureCardOffer;
    private boolean gameOver = false;
    private boolean turnActionUsed = false;
    private int exitX;
    private int exitY;
    private List<int[]> lastAttackTargets = new ArrayList<>();

    public GameManager() {
        MapGenerator generator = new MapGenerator();
        this.map = generator.generateMap();

        int startX = MapGenerator.GRID_SIZE / 2;
        int startY = MapGenerator.GRID_SIZE / 2;
        this.player = new Player(startX, startY);
        this.map[startX][startY] = new Tile(startX, startY, TileType.LAND);

        initializeDeck();
        drawCardsForTurn(CARDS_DRAWN_PER_TURN);

        this.enemies = new ArrayList<>();
        spawnEnemies(enemySpawnCount, startX, startY);
        placeExitTile(startX, startY);
        refreshEnemyIntents();
    }

    public static int getEnemySpawnCount() { return enemySpawnCount; }
    public static void setEnemySpawnCount(int count) { enemySpawnCount = Math.max(0, count); }

    public static int getPlayerMaxHealth() { return playerMaxHealth; }
    public static void setPlayerMaxHealth(int maxHp) { playerMaxHealth = Math.max(1, maxHp); }

    public static int getEnemyMaxHealth() { return enemyMaxHealth; }
    public static void setEnemyMaxHealth(int maxHp) { enemyMaxHealth = Math.max(1, maxHp); }

    public static int getPlayerDamageBonus() { return playerDamageBonus; }
    public static void setPlayerDamageBonus(int bonus) { playerDamageBonus = bonus; }

    public static int getEnemyDamageBonus() { return enemyDamageBonus; }
    public static void setEnemyDamageBonus(int bonus) { enemyDamageBonus = bonus; }

    public static int getPlayerTrapDamage() { return playerTrapDamage; }
    public static void setPlayerTrapDamage(int damage) { playerTrapDamage = Math.max(0, damage); }

    public static int getEnemyTrapDamage() { return enemyTrapDamage; }
    public static void setEnemyTrapDamage(int damage) { enemyTrapDamage = Math.max(0, damage); }

    public void setOnTreasureCardOffer(Consumer<Card> onTreasureCardOffer) {
        this.onTreasureCardOffer = onTreasureCardOffer;
    }

    public List<int[]> getLastAttackTargets() {
        return lastAttackTargets;
    }

    public int getExitX() { return exitX; }
    public int getExitY() { return exitY; }
    public int getDrawPileCount() { return drawPile.size(); }
    public int getDiscardPileCount() { return discardPile.size(); }

    private void initializeDeck() {
        drawPile.clear();
        discardPile.clear();
        player.getHand().clear();

        drawPile.add(new MovementCard("Forward Step", 0, -1));
        drawPile.add(generateRandomMovementCard());

        drawPile.add(generateRandomDamageCard());
        drawPile.add(generateRandomDamageCard());

        drawPile.add(generateRandomBlockCard());
        drawPile.add(generateRandomBlockCard());

        Collections.shuffle(drawPile, random);
    }

    public List<Card> getAllDeckCards() {
        List<Card> all = new ArrayList<>(drawPile.size() + player.getHand().size() + discardPile.size());
        all.addAll(player.getHand());
        all.addAll(drawPile);
        all.addAll(discardPile);
        return all;
    }

    public boolean exchangeDeckCard(Card cardToRemove, Card offeredCard) {
        if (cardToRemove == null || offeredCard == null) return false;

        if (player.getHand().remove(cardToRemove)) {
            player.getHand().add(offeredCard);
            return true;
        }
        if (drawPile.remove(cardToRemove)) {
            drawPile.add(offeredCard);
            Collections.shuffle(drawPile, random);
            return true;
        }
        if (discardPile.remove(cardToRemove)) {
            discardPile.add(offeredCard);
            return true;
        }
        return false;
    }

    private void drawCardsForTurn(int count) {
        player.getHand().clear();
        for (int i = 0; i < count; i++) {
            if (drawPile.isEmpty()) {
                if (discardPile.isEmpty()) {
                    break;
                }
                drawPile.addAll(discardPile);
                discardPile.clear();
                Collections.shuffle(drawPile, random);
            }
            if (!drawPile.isEmpty()) {
                player.getHand().add(drawPile.remove(0));
            }
        }
        turnActionUsed = false;
    }

    private void finishPlayerCardPlay(Card playedCard) {
        if (playedCard != null) {
            player.getHand().remove(playedCard);
            discardPile.add(playedCard);
        }
        discardPile.addAll(player.getHand());
        player.getHand().clear();
        turnActionUsed = true;

        if (!gameOver) {
            updateEnemyTurns();
        }
        if (!gameOver) {
            drawCardsForTurn(CARDS_DRAWN_PER_TURN);
        }
    }

    private void spawnEnemies(int count, int playerX, int playerY) {
        int maxAttempts = MapGenerator.GRID_SIZE * MapGenerator.GRID_SIZE * 4;
        int attempts = 0;
        int created = 0;

        while (created < count && attempts < maxAttempts) {
            attempts++;
            int ex = random.nextInt(MapGenerator.GRID_SIZE);
            int ey = random.nextInt(MapGenerator.GRID_SIZE);

            if (Math.abs(ex - playerX) + Math.abs(ey - playerY) >= 3) {
                Enemy enemy = new Enemy(enemyMaxHealth, ex, ey);
                assignStartingCards(enemy.getHand());
                enemies.add(enemy);

                map[ex][ey] = new Tile(ex, ey, TileType.LAND);
                created++;
            }
        }
    }

    private void assignStartingCards(List<Card> hand) {
        hand.add(generateRandomDamageCard());
        hand.add(generateRandomBlockCard());
    }

    private void placeExitTile(int playerStartX, int playerStartY) {
        while (true) {
            int x = random.nextInt(MapGenerator.GRID_SIZE);
            int y = random.nextInt(MapGenerator.GRID_SIZE);

            boolean isStart = (x == playerStartX && y == playerStartY);
            boolean hasEnemy = enemies.stream().anyMatch(e -> e.getX() == x && e.getY() == y);
            int distFromStart = Math.abs(x - playerStartX) + Math.abs(y - playerStartY);

            if (!isStart && !hasEnemy && distFromStart >= 5) {
                this.exitX = x;
                this.exitY = y;
                this.map[x][y] = new Tile(x, y, TileType.EXIT);
                return;
            }
        }
    }

    public boolean playMovementCard(MovementCard card, Direction direction) {
        if (gameOver || turnActionUsed || card == null || direction == null) return false;
        if (!player.getHand().contains(card)) return false;

        int[] delta = card.getDeltaForDirection(direction);
        int newX = player.getX() + delta[0];
        int newY = player.getY() + delta[1];

        if (newX >= 0 && newX < MapGenerator.GRID_SIZE && newY >= 0 && newY < MapGenerator.GRID_SIZE) {
            player.setPosition(newX, newY);
            evaluateTileEffects(player, newX, newY);
            if (map[newX][newY].getType() != TileType.EXIT) {
                map[newX][newY] = new Tile(newX, newY, TileType.LAND);
            }

            checkVictoryCondition();
            finishPlayerCardPlay(card);
            return true;
        }
        return false;
    }

    public boolean playDamageCard(DamageCard card, Direction direction) {
        if (gameOver || turnActionUsed || card == null || direction == null) return false;
        if (!player.getHand().contains(card)) return false;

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
        int totalDamage = Math.max(0, card.getValue() + playerDamageBonus);

        List<Enemy> defeatedEnemies = new ArrayList<>();
        for (int[] target : validTargets) {
            for (Enemy enemy : enemies) {
                if (enemy.getX() == target[0] && enemy.getY() == target[1] && !defeatedEnemies.contains(enemy)) {
                    enemy.takeDamage(totalDamage);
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

        finishPlayerCardPlay(card);
        return true;
    }

    public void playBlockCard(BlockCard card) {
        if (gameOver || turnActionUsed || card == null) return;
        if (!player.getHand().contains(card)) return;

        player.addBlock(card.getValue());
        finishPlayerCardPlay(card);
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

            enemy.clearBlock();

            if (enemy.getPendingAttack() != null) {
                if (enemy.getMovePauseTurns() > 0) {
                    enemy.decrementMovePauseTurns();
                } else {
                    executeEnemyTurn(enemy);
                    enemy.clearPendingAttack();
                    enemy.setAttackCooldownTurns(ENEMY_POST_ATTACK_MOVE_COOLDOWN);
                }
            } else if (enemy.getAttackCooldownTurns() > 0) {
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
                    enemy.addBlock(2);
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
            if (map[newX][newY].getType() != TileType.EXIT) {
                map[newX][newY] = new Tile(newX, newY, TileType.LAND);
            }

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
            player.setHealth(Math.min(playerMaxHealth, player.getHealth() + 3));
            if (!gameOver && onTreasureCardOffer != null) {
                onTreasureCardOffer.accept(generateRandomCardAcrossAllTypes());
            }
        }
    }

    private void evaluateTileEffects(Enemy enemy, int x, int y) {
        Tile tile = map[x][y];
        if (tile.getType() == TileType.TRAP) {
            enemy.takeDamage(enemyTrapDamage);
            if (enemy.getHealth() <= 0) {
                enemies.remove(enemy);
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

        int totalEnemyDamage = Math.max(0, attack.getValue() + enemyDamageBonus);

        List<int[]> targetedTiles = getEnemyTargetedTiles(enemy);
        if (!targetedTiles.isEmpty()) {
            this.lastAttackTargets = targetedTiles;
        }

        for (int[] tilePos : targetedTiles) {
            if (player.getX() == tilePos[0] && player.getY() == tilePos[1]) {
                player.takeDamage(totalEnemyDamage);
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
        if (enemies.isEmpty() && !gameOver
                && player.getX() == exitX && player.getY() == exitY) {
            gameOver = true;
            System.out.println("VICTORY! All enemies defeated and exit reached.");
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

    private Card generateRandomCardAcrossAllTypes() {
        return switch (random.nextInt(3)) {
            case 0 -> generateRandomMovementCard();
            case 1 -> generateRandomDamageCard();
            default -> generateRandomBlockCard();
        };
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