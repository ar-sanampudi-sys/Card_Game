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
    private final int deltaX;
    private final int deltaY;

    public MovementCard(String name, int deltaX, int deltaY) {
        super(
            name, 
            String.format("Move character X: %+d, Y: %+d on the map.", deltaX, deltaY), 
            Math.max(Math.abs(deltaX), Math.abs(deltaY)) // Stores max grid displacement
        );
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    public int getDeltaX() { return deltaX; }
    public int getDeltaY() { return deltaY; }
}