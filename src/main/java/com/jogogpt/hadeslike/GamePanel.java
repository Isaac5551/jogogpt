package com.jogogpt.hadeslike;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener {
    private static final int WIDTH = 960;
    private static final int HEIGHT = 540;
    private static final int FPS = 60;

    private final Timer timer = new Timer(1000 / FPS, this);
    private final Random random = new Random();

    private final Player player = new Player(WIDTH / 2.0, HEIGHT / 2.0);
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();

    private int wave = 1;
    private int score = 0;
    private boolean gameOver = false;

    private BoonChoice boonChoice = null;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(17, 14, 22));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);

        spawnWave();
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver) {
            repaint();
            return;
        }

        if (boonChoice != null) {
            player.tickCooldowns();
            repaint();
            return;
        }

        player.updateMovement(WIDTH, HEIGHT);
        player.tickCooldowns();

        for (Enemy enemy : enemies) {
            enemy.update(player);
        }

        for (Projectile projectile : projectiles) {
            projectile.update();
        }

        handleCollisions();
        cleanupObjects();

        if (enemies.isEmpty()) {
            wave++;
            player.heal(14);
            boonChoice = BoonChoice.random(random);
        }

        repaint();
    }

    private void handleCollisions() {
        for (Enemy enemy : enemies) {
            if (enemy.collides(player.getX(), player.getY(), player.getRadius())) {
                if (!player.takeHit(enemy.getContactDamage())) {
                    gameOver = true;
                    timer.stop();
                }
            }
        }

        for (Projectile projectile : projectiles) {
            if (!projectile.isAlive()) {
                continue;
            }
            for (Enemy enemy : enemies) {
                if (enemy.isAlive() && enemy.collides(projectile.getX(), projectile.getY(), projectile.getRadius())) {
                    enemy.takeDamage(projectile.getDamage());
                    projectile.kill();
                    if (!enemy.isAlive()) {
                        score += 10;
                    }
                    break;
                }
            }
        }
    }

    private void cleanupObjects() {
        Iterator<Enemy> enemyIterator = enemies.iterator();
        while (enemyIterator.hasNext()) {
            if (!enemyIterator.next().isAlive()) {
                enemyIterator.remove();
            }
        }

        Iterator<Projectile> projectileIterator = projectiles.iterator();
        while (projectileIterator.hasNext()) {
            Projectile projectile = projectileIterator.next();
            boolean outside = projectile.getX() < 0 || projectile.getX() > WIDTH || projectile.getY() < 0 || projectile.getY() > HEIGHT;
            if (!projectile.isAlive() || outside) {
                projectileIterator.remove();
            }
        }
    }

    private void spawnWave() {
        enemies.clear();
        int count = 3 + wave * 2;
        double hpBase = 36 + wave * 6;

        for (int i = 0; i < count; i++) {
            double x;
            double y;
            do {
                x = random.nextInt(WIDTH - 60) + 30;
                y = random.nextInt(HEIGHT - 60) + 30;
            } while (Math.hypot(x - player.getX(), y - player.getY()) < 150);
            enemies.add(new Enemy(x, y, hpBase));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(39, 28, 51));
        g2.fillRoundRect(14, 14, WIDTH - 28, HEIGHT - 28, 30, 30);

        player.draw(g2);
        for (Enemy enemy : enemies) {
            enemy.draw(g2);
        }
        for (Projectile projectile : projectiles) {
            projectile.draw(g2);
        }

        drawHud(g2);

        if (boonChoice != null) {
            drawBoonOverlay(g2);
        }

        if (gameOver) {
            drawGameOver(g2);
        }
    }

    private void drawHud(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.drawString("Vida: " + player.getHealth() + "/" + player.getMaxHealth(), 24, 34);
        g2.drawString("Wave: " + wave, 24, 58);
        g2.drawString("Score: " + score, 24, 82);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString("WASD move | Espaço dash | Clique atira", 24, HEIGHT - 22);
    }

    private void drawBoonOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 185));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setColor(new Color(255, 208, 112));
        g2.setFont(new Font("SansSerif", Font.BOLD, 34));
        g2.drawString("Escolha seu Boon", WIDTH / 2 - 170, 110);

        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        for (int i = 0; i < boonChoice.options.length; i++) {
            int y = 190 + i * 90;
            g2.setColor(new Color(60, 40, 85));
            g2.fillRoundRect(220, y - 30, 520, 58, 18, 18);
            g2.setColor(Color.WHITE);
            g2.drawString((i + 1) + ") " + boonChoice.options[i].title, 250, y);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g2.drawString(boonChoice.options[i].description, 250, y + 24);
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.drawString("Pressione 1, 2 ou 3 para escolher", WIDTH / 2 - 130, HEIGHT - 72);
    }

    private void drawGameOver(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(0, 0, WIDTH, HEIGHT);
        g2.setColor(new Color(255, 104, 104));
        g2.setFont(new Font("SansSerif", Font.BOLD, 52));
        g2.drawString("GAME OVER", WIDTH / 2 - 175, HEIGHT / 2 - 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 26));
        g2.drawString("Score final: " + score, WIDTH / 2 - 85, HEIGHT / 2 + 28);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (boonChoice != null) {
            int idx = keyCode - KeyEvent.VK_1;
            if (idx >= 0 && idx < boonChoice.options.length) {
                boonChoice.options[idx].apply(player);
                boonChoice = null;
                spawnWave();
            }
            return;
        }

        if (keyCode == KeyEvent.VK_W) {
            player.setUp(true);
        }
        if (keyCode == KeyEvent.VK_S) {
            player.setDown(true);
        }
        if (keyCode == KeyEvent.VK_A) {
            player.setLeft(true);
        }
        if (keyCode == KeyEvent.VK_D) {
            player.setRight(true);
        }
        if (keyCode == KeyEvent.VK_SPACE) {
            player.tryDash();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (keyCode == KeyEvent.VK_W) {
            player.setUp(false);
        }
        if (keyCode == KeyEvent.VK_S) {
            player.setDown(false);
        }
        if (keyCode == KeyEvent.VK_A) {
            player.setLeft(false);
        }
        if (keyCode == KeyEvent.VK_D) {
            player.setRight(false);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // unused
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (gameOver || boonChoice != null) {
            return;
        }

        Projectile shot = player.tryShoot(e.getX(), e.getY());
        if (shot != null) {
            projectiles.add(shot);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        // unused
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        // unused
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        // unused
    }

    @Override
    public void mouseExited(MouseEvent e) {
        // unused
    }

    private interface BoonEffect {
        void apply(Player p);
    }

    private record BoonOption(String title, String description, BoonEffect effect) {
        void apply(Player p) {
            effect.apply(p);
        }
    }

    private static class BoonChoice {
        private final BoonOption[] options;

        private BoonChoice(BoonOption[] options) {
            this.options = options;
        }

        static BoonChoice random(Random random) {
            List<BoonOption> pool = List.of(
                new BoonOption("Golpe de Ares", "+6 dano por disparo", p -> p.increaseDamage(6)),
                new BoonOption("Pés de Hermes", "+0.55 velocidade", p -> p.increaseSpeed(0.55)),
                new BoonOption("Sangue de Dionísio", "+20 vida máxima e cura 20", p -> {
                    p.increaseMaxHealth(20);
                    p.heal(20);
                }),
                new BoonOption("Vontade de Atena", "-120ms recarga do tiro", p -> p.reduceShotCooldown(120)),
                new BoonOption("Benção de Posêidon", "Dash +70% distância", p -> p.increaseDashPower(0.7))
            );

            List<BoonOption> picks = new ArrayList<>(pool);
            java.util.Collections.shuffle(picks, random);
            return new BoonChoice(new BoonOption[] {picks.get(0), picks.get(1), picks.get(2)});
        }
    }
}
