/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.model;

/**
 *
 * @author unnud
 */
public enum TileType {
    LAND(0.90),
    TREASURE(0.05),
    TRAP(0.05);

    private final double pickRate;

    TileType(double pickRate) {
        this.pickRate = pickRate;
    }

    public double getPickRate() {
        return pickRate;
    }
}