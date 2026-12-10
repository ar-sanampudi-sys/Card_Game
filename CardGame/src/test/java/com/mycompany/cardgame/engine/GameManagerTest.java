/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.mycompany.cardgame.engine;

import com.mycompany.cardgame.model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameManagerTest {

    private GameManager gameManager;

    @BeforeEach
    void setUp() {
        resetDefaults();
        gameManager = new GameManager();
    }

    @AfterEach
    void tearDown() {
        resetDefaults();
    }

    private void resetDefaults() {
        GameManager.setEnemySpawnCount(2);
        GameManager.setPlayerMaxHealth(20);
        GameManager.setEnemyMaxHealth(15);
        GameManager.setPlayerDamageBonus(0);
        GameManager.setEnemyDamageBonus(0);
        GameManager.setPlayerTrapDamage(3);
        GameManager.setEnemyTrapDamage(3);
    }

    @Test
    void testInitialStateHasTwoEnemiesThreeHandCardsAndExitTile() {
        assertEquals(2, gameManager.getEnemies().size());
        assertEquals(3, gameManager.getPlayer().getHand().size());
        assertEquals(3, gameManager.getDrawPileCount());
        assertEquals(0, gameManager.getDiscardPileCount());
        assertFalse(gameManager.isGameOver());
        assertEquals(TileType.EXIT, gameManager.getMap()[gameManager.getExitX()][gameManager.getExitY()].getType());
    }

    @Test
    void testBalancingSettersEnforceMinimumBounds() {
        GameManager.setEnemySpawnCount(-3);
        GameManager.setPlayerMaxHealth(0);
        GameManager.setEnemyMaxHealth(-5);
        GameManager.setPlayerTrapDamage(-2);
        GameManager.setEnemyTrapDamage(-1);

        assertEquals(0, GameManager.getEnemySpawnCount());
        assertEquals(1, GameManager.getPlayerMaxHealth());
        assertEquals(1, GameManager.getEnemyMaxHealth());
        assertEquals(0, GameManager.getPlayerTrapDamage());
        assertEquals(0, GameManager.getEnemyTrapDamage());
    }

    @Test
    void testPlayMovementCardRejectsNullOrUnownedCardOrOutOfBounds() {
        Player player = gameManager.getPlayer();
        assertFalse(gameManager.playMovementCard(null, Direction.UP));

        MovementCard unowned = new MovementCard("Forward Step", 0, -1);
        assertFalse(gameManager.playMovementCard(unowned, Direction.UP));

        player.setPosition(0, 0);
        player.getHand().clear();
        player.getHand().add(unowned);
        assertFalse(gameManager.playMovementCard(unowned, Direction.UP));
        assertEquals(0, player.getX());
        assertEquals(0, player.getY());
        assertEquals(1, player.getHand().size());
    }

    @Test
    void testPlayBlockCardAppliesBlockAndCyclesHand() {
        Player player = gameManager.getPlayer();
        BlockCard block = new BlockCard("Shield Card", 4);
        player.getHand().clear();
        player.getHand().addAll(List.of(
                block,
                new DamageCard("Forward Thrust", 5, 0, -1),
                new MovementCard("Forward Step", 0, -1)
        ));

        gameManager.playBlockCard(block);
        assertEquals(4, player.getBlock());
        assertEquals(3, player.getHand().size());
    }

    @Test
    void testExchangeDeckCardSwapsCardInDeck() {
        Card oldCard = gameManager.getPlayer().getHand().get(0);
        Card newCard = new BlockCard("Shield Card", 3);

        assertTrue(gameManager.exchangeDeckCard(oldCard, newCard));
        assertTrue(gameManager.getAllDeckCards().contains(newCard));
        assertFalse(gameManager.getAllDeckCards().contains(oldCard));
        assertFalse(gameManager.exchangeDeckCard(null, newCard));
    }
}