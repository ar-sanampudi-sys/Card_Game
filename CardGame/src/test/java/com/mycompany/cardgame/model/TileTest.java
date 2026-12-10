/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.cardgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TileTest {

    @Test
    void testTileCoordinatesAndTypes() {
        Tile exitTile = new Tile(7, 8, TileType.EXIT);
        assertEquals(7, exitTile.getX());
        assertEquals(8, exitTile.getY());
        assertEquals(TileType.EXIT, exitTile.getType());

        Tile trapTile = new Tile(1, 2, TileType.TRAP);
        assertEquals(TileType.TRAP, trapTile.getType());

        Tile treasureTile = new Tile(3, 4, TileType.TREASURE);
        assertEquals(TileType.TREASURE, treasureTile.getType());

        Tile landTile = new Tile(0, 0, TileType.LAND);
        assertEquals(TileType.LAND, landTile.getType());
    }

    @Test
    void testDirectionEnumValuesExist() {
        assertEquals(4, Direction.values().length);
        assertNotNull(Direction.valueOf("UP"));
        assertNotNull(Direction.valueOf("DOWN"));
        assertNotNull(Direction.valueOf("LEFT"));
        assertNotNull(Direction.valueOf("RIGHT"));
    }
}