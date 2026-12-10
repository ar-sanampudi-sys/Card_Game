/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.cardgame.ui;

import com.mycompany.cardgame.model.Card;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author unnud
 */
public class HandPanelTest {
    
    public HandPanelTest() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    @Test
    public void testRefreshHandView() {
        System.out.println("refreshHandView");
        HandPanel instance = null;
        instance.refreshHandView();
        fail("The test case is a prototype.");
    }

    @Test
    public void testOfferTreasureExchange() {
        System.out.println("offerTreasureExchange");
        Card offeredCard = null;
        HandPanel instance = null;
        instance.offerTreasureExchange(offeredCard);
        fail("The test case is a prototype.");
    }
    
}
