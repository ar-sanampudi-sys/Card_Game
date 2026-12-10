/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.engine;

import com.mycompany.cardgame.model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class EngineModelIntegrationTest {

    @BeforeEach
    void resetBalanceDefaults() {
        GameManager.setEnemySpawnCount(2);
        GameManager.setPlayerMaxHealth(20);
        GameManager.setEnemyMaxHealth(15);
        GameManager.setPlayerDamageBonus(0);
        GameManager.setEnemyDamageBonus(0);
        GameManager.setPlayerTrapDamage(3);
        GameManager.setEnemyTrapDamage(3);
    }

    @AfterEach
    void restoreBalanceDefaults() {
        resetBalanceDefaults();
    }

    @Test
    void testMovementThroughTrapAndTreasureUpdatesPlayerTileAndCardOffer() {
        GameManager gm = new GameManager();
        Player player = gm.getPlayer();
        player.setHealth(14);

        AtomicReference<Card> offeredCard = new AtomicReference<>();
        gm.setOnTreasureCardOffer(offeredCard::set);

        int tx = player.getX();
        int ty = player.getY() - 1;
        gm.getMap()[tx][ty] = new Tile(tx, ty, TileType.TREASURE);

        MovementCard stepUp = new MovementCard("Forward Step", 0, -1);
        player.getHand().clear();
        player.getHand().add(stepUp);

        assertTrue(gm.playMovementCard(stepUp, Direction.UP));
        assertEquals(tx, player.getX());
        assertEquals(ty, player.getY());
        assertEquals(17, player.getHealth());
        assertNotNull(offeredCard.get());
        assertEquals(TileType.LAND, gm.getMap()[tx][ty].getType());
    }

    @Test
    void testPlayerDamageCardWithBonusHitsEnemyAndRemovesDefeatedEnemy() {
        GameManager.setPlayerDamageBonus(4);
        GameManager gm = new GameManager();
        Player player = gm.getPlayer();

        gm.getEnemies().clear();
        Enemy targetEnemy = new Enemy(10, player.getX(), player.getY() - 1);
        targetEnemy.addBlock(2);
        gm.getEnemies().add(targetEnemy);

        // 5 base + 4 bonus = 9 total damage -> 2 block absorbed, 7 HP damage -> 3 HP left
        DamageCard thrust = new DamageCard("Forward Thrust", 5, 0, -1);
        player.getHand().clear();
        player.getHand().add(thrust);

        assertTrue(gm.playDamageCard(thrust, Direction.UP));
        assertEquals(1, gm.getEnemies().size());
        assertEquals(0, targetEnemy.getBlock());
        assertEquals(3, targetEnemy.getHealth());

        // Second hit of 9 damage defeats remaining 3 HP and removes enemy from list
        DamageCard secondThrust = new DamageCard("Forward Thrust", 5, 0, -1);
        player.getHand().clear();
        player.getHand().add(secondThrust);

        assertTrue(gm.playDamageCard(secondThrust, Direction.UP));
        assertTrue(gm.getEnemies().isEmpty());
    }

    @Test
    void testEnemyTurnClearsBlockAndAppliesEnemyDamageBonusWhenPlayerInRange() {
        GameManager.setEnemyDamageBonus(3);
        GameManager gm = new GameManager();
        Player player = gm.getPlayer();

        gm.getEnemies().clear();
        Enemy attacker = new Enemy(15, player.getX(), player.getY() - 1);
        attacker.addBlock(5);
        DamageCard claw = new DamageCard("Claw Strike", 4, 0, -1);
        attacker.queueAttack(claw, Direction.DOWN, 0); // Ready to strike this enemy turn
        gm.getEnemies().add(attacker);

        BlockCard waitCard = new BlockCard("Shield Card", 2);
        player.getHand().clear();
        player.getHand().add(waitCard);

        int hpBefore = player.getHealth();
        gm.playBlockCard(waitCard);

        // Enemy's old block cleared at turn start, and player took (4 + 3 - 2 block) = 5 damage
        assertEquals(0, attacker.getBlock());
        assertEquals(hpBefore - 5, player.getHealth());
    }

    @Test
    void testDeckAndDiscardCycleAcrossMultipleTurns() {
        GameManager gm = new GameManager();
        Player player = gm.getPlayer();

        assertEquals(3, player.getHand().size());
        assertEquals(3, gm.getDrawPileCount());
        assertEquals(0, gm.getDiscardPileCount());

        // Play 1 card on turn 1: 3 cards move to discard, drawPile drops from 3 -> 0 when drawing 3
        Card turn1Card = player.getHand().get(0);
        assertTrue(playCardInTest(gm, turn1Card));
        assertEquals(3, player.getHand().size());
        assertEquals(0, gm.getDrawPileCount());
        assertEquals(3, gm.getDiscardPileCount());

        // After Turn 2: 3 + 3 = 6 cards reshuffled into drawPile, 3 drawn -> 3 left in drawPile
        Card turn2Card = player.getHand().get(0);
        assertTrue(playCardInTest(gm, turn2Card));
        assertEquals(3, player.getHand().size());
        assertEquals(3, gm.getDrawPileCount());
        assertEquals(0, gm.getDiscardPileCount());

        // After Turn 3: remaining 3 cards drawn -> drawPile reaches 0 again
        Card turn3Card = player.getHand().get(0);
        assertTrue(playCardInTest(gm, turn3Card));
        assertEquals(3, player.getHand().size());
        assertEquals(0, gm.getDrawPileCount());
        assertEquals(3, gm.getDiscardPileCount());
    }

    private boolean playCardInTest(GameManager gm, Card card) {
        if (card instanceof MovementCard mc) {
            for (Direction dir : Direction.values()) {
                int[] d = mc.getDeltaForDirection(dir);
                int nx = gm.getPlayer().getX() + d[0];
                int ny = gm.getPlayer().getY() + d[1];
                if (nx >= 0 && nx < MapGenerator.GRID_SIZE && ny >= 0 && ny < MapGenerator.GRID_SIZE) {
                    return gm.playMovementCard(mc, dir);
                }
            }
            return false;
        }
        if (card instanceof DamageCard dc) {
            for (Direction dir : Direction.values()) {
                if (gm.playDamageCard(dc, dir)) {
                    return true;
                }
            }
            return false;
        }
        if (card instanceof BlockCard bc) {
            gm.playBlockCard(bc);
            return true;
        }
        return false;
    }
}