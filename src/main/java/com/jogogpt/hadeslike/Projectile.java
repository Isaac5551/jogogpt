package com.jogogpt.hadeslike;

import java.awt.Color;
import java.awt.Graphics2D;

public class Projectile {
    private double x;
    private double y;
    private final double vx;
    private final double vy;
    private final int damage;
    private final int radius = 5;
    private boolean alive = true;

    public Projectile(double x, double y, double vx, double vy, int damage) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
    }

    public void update() {
        x += vx;
        y += vy;
    }

    public void draw(Graphics2D g2) {
        g2.setColor(new Color(180, 255, 173));
        g2.fillOval((int) (x - radius), (int) (y - radius), radius * 2, radius * 2);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getDamage() {
        return damage;
    }

    public int getRadius() {
        return radius;
    }

    public boolean isAlive() {
        return alive;
    }

    public void kill() {
        alive = false;
    }
}
