/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.mycompany.cardgame.engine;

import com.mycompany.cardgame.model.Tile;
import com.mycompany.cardgame.model.TileType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapGeneratorTest {

    @Test
    void testGenerateMapReturnsValidSquareGridWithTiles() {
        MapGenerator mapGenerator = new MapGenerator();
        Tile[][] grid = mapGenerator.generateMap();

        assertNotNull(grid);
        assertEquals(MapGenerator.GRID_SIZE, grid.length);

        for (int x = 0; x < MapGenerator.GRID_SIZE; x++) {
            assertNotNull(grid[x]);
            assertEquals(MapGenerator.GRID_SIZE, grid[x].length);
            for (int y = 0; y < MapGenerator.GRID_SIZE; y++) {
                assertNotNull(grid[x][y]);
                assertNotNull(grid[x][y].getType());
                assertTrue(
                        grid[x][y].getType() == TileType.LAND
                                || grid[x][y].getType() == TileType.TREASURE
                                || grid[x][y].getType() == TileType.TRAP
                                || grid[x][y].getType() == TileType.EXIT
                );
            }
        }
    }
}