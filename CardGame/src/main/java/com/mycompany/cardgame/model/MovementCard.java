/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.model;

/**
 *
 * @author unnud
 */
public class MovementCard extends Card {
    private final int relX; // Relative lateral offset (positive = right, negative = left)
    private final int relY; // Relative longitudinal offset (negative = forward, positive = backward)

    public MovementCard(String name, int relX, int relY) {
        super(name, String.format("Move shape [%+d, %+d] rotated in chosen direction.", relX, relY), relX);
        this.relX = relX;
        this.relY = relY;
    }

    public int getRelX() { return relX; }
    public int getRelY() { return relY; }

    /**
     * Calculates grid (deltaX, deltaY) coordinates by rotating the movement shape 
     * into the target cardinal direction.
     * @param direction
     * @return actual rotation
     */
    public int[] getDeltaForDirection(Direction direction) {
        if (direction == null) return new int[]{0, 0};

        return switch (direction) {
            case UP    -> new int[]{ relX,  relY}; // Base orientation
            case RIGHT -> new int[]{-relY,  relX}; // 90° Clockwise
            case DOWN  -> new int[]{-relX, -relY}; // 180°
            case LEFT  -> new int[]{ relY, -relX}; // 270° Clockwise
        };
    }
}