/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.model;

/**
 *
 * @author unnud
 */

import com.mycompany.cardgame.engine.GameManager;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private int health;
    private int block;
    private int x;
    private int y;
    private final List<Card> hand;

    public Player(int startX, int startY) {
        this.health = GameManager.getPlayerMaxHealth();
        this.block = 0;
        this.x = startX;
        this.y = startY;
        this.hand = new ArrayList<>();
    }

    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }

    public int getBlock() { return block; }
    public void addBlock(int block) { this.block += block; }
    public void resetBlock() { this.block = 0; }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }

    public List<Card> getHand() { return hand; }
    public void addCard(Card card) { this.hand.add(card); }

    public void takeDamage(int amount) {
        int damageAfterBlock = Math.max(0, amount - this.block);
        this.block = Math.max(0, this.block - amount);
        this.health -= damageAfterBlock;
    }
}
