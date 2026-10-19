/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.engine;

import com.mycompany.cardgame.model.Tile;
import com.mycompany.cardgame.model.TileType;
import java.util.Random;

/**
 *
 * @author unnud
 */
public class MapGenerator {
    public static final int GRID_SIZE = 50;
    private final Tile[][] grid = new Tile[GRID_SIZE][GRID_SIZE];
    private final Random random = new Random();

    public Tile[][] generateMap() {
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                double chance = random.nextDouble();
                TileType type;
                if (chance < 0.90) { 
                    type = TileType.LAND;
                } else if (chance < 0.95) { 
                    type = TileType.TREASURE;
                } else { 
                    type = TileType.TRAP;
                }
                grid[x][y] = new Tile(x, y, type);
            }
        }
        return grid;
    }
}
