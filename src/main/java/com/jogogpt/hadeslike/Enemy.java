package com.jogogpt.hadeslike;

import java.awt.Color;
import java.awt.Graphics2D;

public class Enemy {
    private double x;
    private double y;
    private final int radius = 13;
    private final int contactDamage = 7;
    private final double speed;
    private double health;

    public Enemy(double x, double y, double baseHealth) {
        this.x = x;
        this.y = y;
        this.health = baseHealth;
        this.speed = 1.2 + Math.random() * 0.7;
    }

    public void update(Player player) {
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double len = Math.hypot(dx, dy);
        if (len > 0) {
            x += (dx / len) * speed;
            y += (dy / len) * speed;
        }
    }

    public boolean collides(double px, double py, int pr) {
        return Math.hypot(px - x, py - y) < radius + pr;
    }

    public void takeDamage(int amount) {
        health -= amount;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public int getContactDamage() {
        return contactDamage;
    }

    public void draw(Graphics2D g2) {
        g2.setColor(new Color(255, 112, 112));
        g2.fillOval((int) (x - radius), (int) (y - radius), radius * 2, radius * 2);
        g2.setColor(new Color(60, 24, 24));
        g2.drawOval((int) (x - radius), (int) (y - radius), radius * 2, radius * 2);
    }
}
