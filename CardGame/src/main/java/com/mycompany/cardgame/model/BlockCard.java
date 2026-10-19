/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.model;

/**
 *
 * @author unnud
 */
public class BlockCard extends Card {
    public BlockCard(String name, int blockAmount) {
        super(name, "Gains " + blockAmount + " block defense for this turn.", blockAmount);
    }
}
