/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.mycompany.cardgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockCardTest {

    @Test
    void testBlockCardNameAndValue() {
        BlockCard card = new BlockCard("Shield Card", 4);
        assertEquals("Shield Card", card.getName());
        assertEquals(4, card.getValue());
    }
}