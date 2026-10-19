/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.model;

/**
 *
 * @author unnud
 */
public class DamageCard extends Card {
    private final int rangeX;
    private final int rangeY;

    public DamageCard(String name, int damage, int rangeX, int rangeY) {
        super(
            name, 
            String.format("Deals %d damage to targets within range (X: %d, Y: %d).", damage, rangeX, rangeY), 
            damage
        );
        this.rangeX = rangeX;
        this.rangeY = rangeY;
    }

    public int getRangeX() { return rangeX; }
    public int getRangeY() { return rangeY; }
}