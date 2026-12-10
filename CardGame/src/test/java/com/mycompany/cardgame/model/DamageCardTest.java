/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.cardgame.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DamageCardTest {

    @Test
    void testDamageValueAndDirectionalDeltas() {
        DamageCard card = new DamageCard(
                "Piercing Lunge",
                "Strikes 2 tiles ahead.",
                5,
                List.of(new int[]{0, -1}, new int[]{0, -2})
        );

        assertEquals("Piercing Lunge", card.getName());
        assertEquals(5, card.getValue());
        assertEquals(2, card.getDeltasForDirection(Direction.UP).size());
        assertArrayEquals(new int[]{0, -1}, card.getDeltasForDirection(Direction.UP).get(0));
        assertArrayEquals(new int[]{0, -2}, card.getDeltasForDirection(Direction.UP).get(1));
    }
}