/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.cardgame.ui;

import com.mycompany.cardgame.model.DamageCard;
import com.mycompany.cardgame.model.MovementCard;
import com.mycompany.cardgame.model.Tile;
import java.awt.Graphics;
import java.util.List;
import java.util.function.Consumer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author unnud
 */
public class MapPanelTest {
    
    public MapPanelTest() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    @Test
    public void testSetOnTileHover() {
        System.out.println("setOnTileHover");
        Consumer<Tile> onTileHover = null;
        MapPanel instance = null;
        instance.setOnTileHover(onTileHover);
        fail("The test case is a prototype.");
    }

    @Test
    public void testSetHoveredMovementCard() {
        System.out.println("setHoveredMovementCard");
        MovementCard card = null;
        MapPanel instance = null;
        instance.setHoveredMovementCard(card);
        fail("The test case is a prototype.");
    }

    @Test
    public void testSetHoveredDamageCard() {
        System.out.println("setHoveredDamageCard");
        DamageCard card = null;
        MapPanel instance = null;
        instance.setHoveredDamageCard(card);
        fail("The test case is a prototype.");
    }

    @Test
    public void testShowAttackEffect() {
        System.out.println("showAttackEffect");
        List targetTiles = null;
        MapPanel instance = null;
        instance.showAttackEffect(targetTiles);
        fail("The test case is a prototype.");
    }

    @Test
    public void testPaintComponent() {
        System.out.println("paintComponent");
        Graphics g = null;
        MapPanel instance = null;
        instance.paintComponent(g);
        fail("The test case is a prototype.");
    }
    
}
