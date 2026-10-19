/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.model;

/**
 *
 * @author unnud
 */
import java.util.ArrayList;
import java.util.List;

public class Enemy {
    private int health;
    private int block;
    private int x;
    private int y;
    private final List<Card> hand;

    public Enemy(int health, int x, int y) {
        this.health = health;
        this.block = 0;
        this.x = x;
        this.y = y;
        this.hand = new ArrayList<>();
    }

    public int getHealth() { return health; }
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

    public void heal(int amount) {
        this.health += amount;
    }
}