package com.jogogpt.hadeslike;

import java.awt.Color;
import java.awt.Graphics2D;

public class Player {
    private double x;
    private double y;
    private final int radius = 14;

    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;

    private double speed = 3.2;
    private double dashMultiplier = 3.4;
    private int maxHealth = 100;
    private int health = maxHealth;
    private int damage = 16;

    private int invulFrames = 0;
    private int shotCooldownMs = 340;
    private int shotTimerMs = 0;

    private int dashCooldownMs = 1250;
    private int dashTimerMs = 0;

    public Player(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void updateMovement(int width, int height) {
        double dx = (right ? 1 : 0) - (left ? 1 : 0);
        double dy = (down ? 1 : 0) - (up ? 1 : 0);

        if (dx != 0 || dy != 0) {
            double len = Math.hypot(dx, dy);
            dx = dx / len;
            dy = dy / len;
            x += dx * speed;
            y += dy * speed;
        }

        x = Math.max(radius + 15, Math.min(width - radius - 15, x));
        y = Math.max(radius + 15, Math.min(height - radius - 15, y));
    }

    public void tickCooldowns() {
        if (invulFrames > 0) {
            invulFrames--;
        }
        if (shotTimerMs > 0) {
            shotTimerMs -= 16;
        }
        if (dashTimerMs > 0) {
            dashTimerMs -= 16;
        }
    }

    public Projectile tryShoot(int targetX, int targetY) {
        if (shotTimerMs > 0) {
            return null;
        }

        double dx = targetX - x;
        double dy = targetY - y;
        double len = Math.hypot(dx, dy);
        if (len == 0) {
            return null;
        }

        shotTimerMs = shotCooldownMs;
        double speedShot = 8.2;
        return new Projectile(x, y, dx / len * speedShot, dy / len * speedShot, damage);
    }

    public void tryDash() {
        if (dashTimerMs > 0) {
            return;
        }

        double dx = (right ? 1 : 0) - (left ? 1 : 0);
        double dy = (down ? 1 : 0) - (up ? 1 : 0);

        if (dx == 0 && dy == 0) {
            return;
        }

        double len = Math.hypot(dx, dy);
        x += (dx / len) * speed * dashMultiplier * 12;
        y += (dy / len) * speed * dashMultiplier * 12;
        invulFrames = 15;
        dashTimerMs = dashCooldownMs;
    }

    public boolean takeHit(int damage) {
        if (invulFrames > 0) {
            return true;
        }
        health -= damage;
        invulFrames = 18;
        return health > 0;
    }

    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    public void increaseDamage(int amount) {
        damage += amount;
    }

    public void increaseSpeed(double amount) {
        speed += amount;
    }

    public void increaseMaxHealth(int amount) {
        maxHealth += amount;
        health += amount;
    }

    public void reduceShotCooldown(int amountMs) {
        shotCooldownMs = Math.max(100, shotCooldownMs - amountMs);
    }

    public void increaseDashPower(double ratio) {
        dashMultiplier *= (1 + ratio);
    }

    public void draw(Graphics2D g2) {
        Color color = invulFrames > 0 && invulFrames % 4 < 2 ? new Color(255, 241, 155) : new Color(127, 228, 255);
        g2.setColor(color);
        g2.fillOval((int) (x - radius), (int) (y - radius), radius * 2, radius * 2);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getRadius() {
        return radius;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setUp(boolean up) {
        this.up = up;
    }

    public void setDown(boolean down) {
        this.down = down;
    }

    public void setLeft(boolean left) {
        this.left = left;
    }

    public void setRight(boolean right) {
        this.right = right;
    }
}
