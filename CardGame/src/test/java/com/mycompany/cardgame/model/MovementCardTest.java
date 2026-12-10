/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.cardgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MovementCardTest {

    @Test
    void testDirectionalDeltasForUpDownLeftRight() {
        MovementCard step = new MovementCard("Forward Step", 0, -1);

        assertArrayEquals(new int[]{0, -1}, step.getDeltaForDirection(Direction.UP));
        assertArrayEquals(new int[]{0, 1}, step.getDeltaForDirection(Direction.DOWN));
        assertArrayEquals(new int[]{-1, 0}, step.getDeltaForDirection(Direction.LEFT));
        assertArrayEquals(new int[]{1, 0}, step.getDeltaForDirection(Direction.RIGHT));
    }
}