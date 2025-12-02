import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class CarGame extends JPanel implements ActionListener, KeyListener {

    // Window
    public static final int WIDTH = 400;
    public static final int HEIGHT = 600;

    // Road / lanes
    private static final int ROAD_MARGIN = 50;
    private static final int LANE_COUNT = 3;

    // Player (car)
    private Rectangle player;
    private int playerSpeed = 8;

    // Enemy cars
    private static class Enemy {
        Rectangle rect;
        int speed;

        Enemy(Rectangle rect, int speed) {
            this.rect = rect;
            this.speed = speed;
        }
    }

    private java.util.List<Enemy> enemies = new ArrayList<>();
    private int enemySpawnTimer = 0;
    private int enemySpawnInterval = 60; // frames

    private Timer timer;
    private boolean leftPressed, rightPressed;
    private boolean gameOver = false;
    private int score = 0;
    private int framesSurvived = 0;

    private Random random = new Random();

    public CarGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(30, 120, 30)); // green grass

        // Player car
        int carWidth = 40;
        int carHeight = 70;
        int startX = WIDTH / 2 - carWidth / 2;
        int startY = HEIGHT - carHeight - 30;
        player = new Rectangle(startX, startY, carWidth, carHeight);

        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(16, this); // ~60 FPS
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            updateGame();
        }
        repaint();
    }

    private void updateGame() {
        framesSurvived++;
        score = framesSurvived / 10;

        // Move player
        if (leftPressed) {
            player.x -= playerSpeed;
        }
        if (rightPressed) {
            player.x += playerSpeed;
        }

        // Prevent going off-road
        int roadLeft = ROAD_MARGIN;
        int roadRight = WIDTH - ROAD_MARGIN;
        if (player.x < roadLeft) player.x = roadLeft;
        if (player.x + player.width > roadRight) player.x = roadRight - player.width;

        // Spawn enemies
        enemySpawnTimer++;
        if (enemySpawnTimer >= enemySpawnInterval) {
            enemySpawnTimer = 0;
            spawnEnemy();

            // Slightly increase difficulty over time
            if (enemySpawnInterval > 25) {
                enemySpawnInterval--;
            }
        }

        // Move enemies
        Iterator<Enemy> it = enemies.iterator();
        while (it.hasNext()) {
            Enemy enemy = it.next();
            enemy.rect.y += enemy.speed;

            // Remove enemy if off-screen
            if (enemy.rect.y > HEIGHT) {
                it.remove();
                continue;
            }

            // Collision
            if (enemy.rect.intersects(player)) {
                gameOver = true;
            }
        }
    }

    private void spawnEnemy() {
        int laneWidth = (WIDTH - 2 * ROAD_MARGIN) / LANE_COUNT;

        // Choose random lane 0..LANE_COUNT-1
        int lane = random.nextInt(LANE_COUNT);
        int carWidth = 40;
        int carHeight = 70;

        int x = ROAD_MARGIN + lane * laneWidth + (laneWidth - carWidth) / 2;
        int y = -carHeight;

        int speed = 4 + random.nextInt(4); // between 4 and 7

        Rectangle rect = new Rectangle(x, y, carWidth, carHeight);
        enemies.add(new Enemy(rect, speed));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw road
        int roadLeft = ROAD_MARGIN;
        int roadRight = WIDTH - ROAD_MARGIN;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(roadLeft, 0, roadRight - roadLeft, HEIGHT);

        // Road borders
        g.setColor(Color.WHITE);
        g.fillRect(roadLeft - 4, 0, 4, HEIGHT);
        g.fillRect(roadRight, 0, 4, HEIGHT);

        // Lane lines (dashed)
        g.setColor(Color.YELLOW);
        int laneWidth = (WIDTH - 2 * ROAD_MARGIN) / LANE_COUNT;
        for (int i = 1; i < LANE_COUNT; i++) {
            int x = roadLeft + i * laneWidth;
            for (int y = 0; y < HEIGHT; y += 40) {
                g.fillRect(x - 2, y, 4, 20);
            }
        }

        // Draw enemies
        for (Enemy enemy : enemies) {
            g.setColor(new Color(180, 0, 0));
            g.fillRect(enemy.rect.x, enemy.rect.y, enemy.rect.width, enemy.rect.height);
            g.setColor(Color.BLACK);
            g.drawRect(enemy.rect.x, enemy.rect.y, enemy.rect.width, enemy.rect.height);
        }

        // Draw player
        g.setColor(new Color(0, 120, 255));
        g.fillRect(player.x, player.y, player.width, player.height);
        g.setColor(Color.BLACK);
        g.drawRect(player.x, player.y, player.width, player.height);

        // Simple "windows" on player car
        g.setColor(Color.CYAN);
        g.fillRect(player.x + 8, player.y + 10, player.width - 16, 20);

        // HUD
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + score, 10, 20);

        if (gameOver) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 32));
            drawCenteredString(g, "GAME OVER", new Rectangle(0, 0, WIDTH, HEIGHT - 50));

            g.setFont(new Font("Arial", Font.PLAIN, 20));
            drawCenteredString(g, "Score: " + score, new Rectangle(0, 40, WIDTH, HEIGHT));
            drawCenteredString(g, "Press R to restart", new Rectangle(0, 80, WIDTH, HEIGHT));
        }
    }

    private void drawCenteredString(Graphics g, String text, Rectangle rect) {
        FontMetrics fm = g.getFontMetrics();
        int x = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int y = rect.y + (rect.height - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(text, x, y);
    }

    // ============== KEY HANDLING ==============
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (!gameOver) {
            if (code == KeyEvent.VK_LEFT) leftPressed = true;
            if (code == KeyEvent.VK_RIGHT) rightPressed = true;
        }

        if (gameOver && code == KeyEvent.VK_R) {
            restartGame();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_LEFT) leftPressed = false;
        if (code == KeyEvent.VK_RIGHT) rightPressed = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    private void restartGame() {
        enemies.clear();
        enemySpawnTimer = 0;
        enemySpawnInterval = 60;
        framesSurvived = 0;
        score = 0;
        gameOver = false;

        int carWidth = 40;
        int carHeight = 70;
        int startX = WIDTH / 2 - carWidth / 2;
        int startY = HEIGHT - carHeight - 30;
        player = new Rectangle(startX, startY, carWidth, carHeight);
    }

    // ============== MAIN ==============
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Java Car Game");
            CarGame game = new CarGame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(game);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
