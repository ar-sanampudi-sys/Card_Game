/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.cardgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void testPositionHealthAndBlockUpdates() {
        Player player = new Player(4, 4);
        assertEquals(4, player.getX());
        assertEquals(4, player.getY());
        assertEquals(0, player.getBlock());
        assertTrue(player.getHand().isEmpty());

        player.setPosition(2, 3);
        assertEquals(2, player.getX());
        assertEquals(3, player.getY());

        player.addBlock(5);
        assertEquals(5, player.getBlock());

        player.takeDamage(3);
        assertEquals(2, player.getBlock());

        int hpBefore = player.getHealth();
        player.takeDamage(5); // 2 block absorbed, 3 HP lost
        assertEquals(0, player.getBlock());
        assertEquals(hpBefore - 3, player.getHealth());
    }
}