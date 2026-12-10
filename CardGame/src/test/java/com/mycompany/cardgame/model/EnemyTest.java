/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.cardgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnemyTest {

    @Test
    void testHealCapsAtMaxHealthAndIgnoresNonPositive() {
        Enemy enemy = new Enemy(15, 3, 3);
        enemy.takeDamage(7);
        assertEquals(8, enemy.getHealth());

        enemy.heal(0);
        enemy.heal(-4);
        assertEquals(8, enemy.getHealth());

        enemy.heal(100);
        assertEquals(15, enemy.getHealth());
    }

    @Test
    void testAddBlockCapsAtMaxBlockAndClearBlockResetsToZero() {
        Enemy enemy = new Enemy(15, 3, 3);
        enemy.addBlock(999);
        assertEquals(enemy.getMaxBlock(), enemy.getBlock());

        enemy.clearBlock();
        assertEquals(0, enemy.getBlock());
    }

    @Test
    void testTakeDamageAbsorbsBlockBeforeHealthAndFloorsAtZero() {
        Enemy enemy = new Enemy(15, 3, 3);
        enemy.addBlock(4);

        enemy.takeDamage(6); // 4 block absorbed, 2 health lost
        assertEquals(0, enemy.getBlock());
        assertEquals(13, enemy.getHealth());

        enemy.takeDamage(100);
        assertEquals(0, enemy.getHealth());
    }

    @Test
    void testPendingAttackQueuePauseAndClear() {
        Enemy enemy = new Enemy(15, 4, 4);
        DamageCard strike = new DamageCard("Claw Strike", 3, 0, -1);

        enemy.queueAttack(strike, Direction.UP, 2);
        assertEquals(strike, enemy.getPendingAttack());
        assertEquals(Direction.UP, enemy.getPendingAttackDirection());
        assertEquals(2, enemy.getMovePauseTurns());

        enemy.decrementMovePauseTurns();
        assertEquals(1, enemy.getMovePauseTurns());

        enemy.clearPendingAttack();
        assertNull(enemy.getPendingAttack());
        assertNull(enemy.getPendingAttackDirection());
        assertEquals(0, enemy.getMovePauseTurns());
    }
}