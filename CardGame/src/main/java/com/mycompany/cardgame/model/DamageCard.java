/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.model;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author unnud
 */
public class DamageCard extends Card {
    private final List<int[]> shapeOffsets; // List of {relX, relY} pairs relative to UP

    public DamageCard(String name, String description, int value, List<int[]> shapeOffsets) {
        super(name, description, value);
        this.shapeOffsets = List.copyOf(shapeOffsets);
    }

    public DamageCard(String name, int value, int relX, int relY) {
        this(
            name,
            String.format("Deals %d damage to tile [%+d, %+d] rotated in chosen direction.", value, relX, relY),
            value,
            List.of(new int[]{relX, relY})
        );
    }

    public List<int[]> getShapeOffsets() {
        return shapeOffsets;
    }

    /**
     * Rotates every tile offset in the card's attack shape into the target cardinal direction.
     */
    public List<int[]> getDeltasForDirection(Direction direction) {
        List<int[]> rotated = new ArrayList<>(shapeOffsets.size());
        if (direction == null) return rotated;

        for (int[] offset : shapeOffsets) {
            int relX = offset[0];
            int relY = offset[1];

            int[] delta = switch (direction) {
                case UP    -> new int[]{ relX,  relY}; // Base orientation
                case RIGHT -> new int[]{-relY,  relX}; // 90° Clockwise
                case DOWN  -> new int[]{-relX, -relY}; // 180°
                case LEFT  -> new int[]{ relY, -relX}; // 270° Clockwise
            };
            rotated.add(delta);
        }
        return rotated;
    }
}