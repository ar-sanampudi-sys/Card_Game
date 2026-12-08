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
    private DamageCard pendingAttack;
    private Direction pendingAttackDirection;
    private int movePauseTurns;
    private int attackCooldownTurns;

    public Enemy(int health, int x, int y) {
        this.health = health;
        this.block = 0;
        this.x = x;
        this.y = y;
        this.hand = new ArrayList<>();
        this.pendingAttack = null;
        this.pendingAttackDirection = null;
        this.movePauseTurns = 0;
        this.attackCooldownTurns = 0;
    }

    public int getHealth() { return health; }
    public int getBlock() { return block; }
    public int getX() { return x; }
    public int getY() { return y; }
    public List<Card> getHand() { return hand; }
    public DamageCard getPendingAttack() { return pendingAttack; }
    public Direction getPendingAttackDirection() { return pendingAttackDirection; }
    public int getMovePauseTurns() { return movePauseTurns; }
    public int getAttackCooldownTurns() { return attackCooldownTurns; }

    public void queueAttack(DamageCard attack, Direction direction, int pauseTurns) {
        this.pendingAttack = attack;
        this.pendingAttackDirection = direction;
        this.movePauseTurns = Math.max(0, pauseTurns);
    }

    public void clearPendingAttack() {
        this.pendingAttack = null;
        this.pendingAttackDirection = null;
        this.movePauseTurns = 0;
    }

    public void decrementMovePauseTurns() {
        if (this.movePauseTurns > 0) {
            this.movePauseTurns--;
        }
    }

    public void setAttackCooldownTurns(int turns) {
        this.attackCooldownTurns = Math.max(0, turns);
    }

    public void decrementAttackCooldownTurns() {
        if (this.attackCooldownTurns > 0) {
            this.attackCooldownTurns--;
        }
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void heal(int amount) {
        this.health += Math.max(0, amount);
    }

    public void addBlock(int amount) {
        this.block += Math.max(0, amount);
    }

    public void takeDamage(int amount) {
        int remaining = Math.max(0, amount);
        if (this.block > 0) {
            int absorbed = Math.min(this.block, remaining);
            this.block -= absorbed;
            remaining -= absorbed;
        }
        this.health = Math.max(0, this.health - remaining);
    }
}