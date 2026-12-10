/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.cardgame.ui;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author unnud
 */
public class MainFrameTest {
    
    public MainFrameTest() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    @Test
    public void testSetBorderlessWindowed() {
        System.out.println("setBorderlessWindowed");
        boolean borderless = false;
        MainFrame instance = new MainFrame();
        instance.setBorderlessWindowed(borderless);
        fail("The test case is a prototype.");
    }

    @Test
    public void testIsBorderless() {
        System.out.println("isBorderless");
        MainFrame instance = new MainFrame();
        boolean expResult = false;
        boolean result = instance.isBorderless();
        assertEquals(expResult, result);
        fail("The test case is a prototype.");
    }

    @Test
    public void testMain() {
        System.out.println("main");
        String[] args = null;
        MainFrame.main(args);
        fail("The test case is a prototype.");
    }
    
}
