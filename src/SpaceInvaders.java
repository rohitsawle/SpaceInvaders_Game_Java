import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Random;

public class SpaceInvaders extends JPanel implements ActionListener, KeyListener {

    static class Block {
        int x;
        int y;
        int width;
        int height;
        Image img;
        boolean alive = true; // used for aliens
        boolean used = false; // used for bullets

        Block(int x, int y, int width, int height, Image img) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;
        }
    }

    // board
    final int tileSize = 32;
    final int rows = 16;
    final int columns = 16;
    final int boardWidth = tileSize * columns; // 512
    final int boardHeight = tileSize * rows;   // 512

    // images (maybe null; fallbacks used)
    Image shipImg;
    Image alienImg;
    Image alienCyanImg;
    Image alienMagentaImg;
    Image alienYellowImg;
    ArrayList<Image> alienImgArray;

    // ship
    final int shipWidth = tileSize * 2; // 64px
    final int shipHeight = tileSize;    // 32px
    final int shipXInit = (columns * tileSize) / 2 - (shipWidth / 2);
    final int shipYInit = boardHeight - tileSize * 2;
    final int shipVelocityX = tileSize; // move per key-press unit (we use continuous velocity per tick)
    Block ship;

    // aliens
    ArrayList<Block> alienArray;
    int alienWidth = tileSize * 2;
    int alienHeight = tileSize;
    int alienX = tileSize;
    int alienY = tileSize;

    int alienRows = 2;
    int alienColumns = 3;
    int alienCount = 0; // number of aliens remaining
    int alienVelocityX = 1; // alien moving speed (pixels per tick)

    // bullets
    LinkedList<Block> bulletArray;
    int bulletWidth = Math.max(2, tileSize / 8);
    int bulletHeight = tileSize / 2;
    int bulletVelocityY = -10; // bullet moving speed (pixels per tick)

    // input flags
    boolean leftPressed = false;
    boolean rightPressed = false;

    Timer gameLoop;
    int score = 0;
    boolean gameOver = false;

    SpaceInvaders() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        // Load images - try a few resource path options; if missing, leave null and we draw fallbacks
        shipImg = loadImage("/ship.png");
        alienImg = loadImage("/alien.png");
        alienCyanImg = loadImage("/alien-cyan.png");
        alienMagentaImg = loadImage("/alien-magenta.png");
        alienYellowImg = loadImage("/alien-yellow.png");

        alienImgArray = new ArrayList<>();
        if (alienImg != null) alienImgArray.add(alienImg);
        if (alienCyanImg != null) alienImgArray.add(alienCyanImg);
        if (alienMagentaImg != null) alienImgArray.add(alienMagentaImg);
        if (alienYellowImg != null) alienImgArray.add(alienYellowImg);

        // If no alien images found, we'll add null entries to pick randomized fallback colors
        if (alienImgArray.isEmpty()) {
            alienImgArray.add(null);
            alienImgArray.add(null);
            alienImgArray.add(null);
        }

        ship = new Block(shipXInit, shipYInit, shipWidth, shipHeight, shipImg);
        alienArray = new ArrayList<>();
        bulletArray = new LinkedList<>();

        // Game timer ~60 FPS
        gameLoop = new Timer(1000 / 60, this);

        createAliens();
        gameLoop.start();
    }

    private Image loadImage(String path) {
        try {
            java.net.URL url = getClass().getResource(path);
            if (url != null) {
                return new ImageIcon(url).getImage();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw((Graphics2D) g);
    }

    private void draw(Graphics2D g) {
        // Draw ship (image or fallback)
        if (ship.img != null) {
            g.drawImage(ship.img, ship.x, ship.y, ship.width, ship.height, null);
        } else {
            g.setColor(Color.GREEN);
            g.fillRect(ship.x, ship.y, ship.width, ship.height);
            // small cockpit
            g.setColor(Color.BLACK);
            g.fillRect(ship.x + ship.width / 4, ship.y + ship.height / 4, ship.width / 2, ship.height / 2);
        }

        // Draw aliens
        for (Block alien : alienArray) {
            if (alien.alive) {
                if (alien.img != null) {
                    g.drawImage(alien.img, alien.x, alien.y, alien.width, alien.height, null);
                } else {
                    // fallback: random-ish colors by position
                    int c = (alien.x + alien.y) % 3;
                    switch (c) {
                        case 0 -> g.setColor(Color.CYAN);
                        case 1 -> g.setColor(Color.MAGENTA);
                        default -> g.setColor(Color.YELLOW);
                    }
                    g.fillRect(alien.x, alien.y, alien.width - 2, alien.height - 2);
                }
            }
        }

        // Draw bullets
        g.setColor(Color.WHITE);
        for (Block bullet : bulletArray) {
            if (!bullet.used) {
                g.fillRect(bullet.x, bullet.y, bullet.width, bullet.height);
            }
        }

        // Score & HUD
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Score: " + score, 10, 24);

        if (gameOver) {
            String msg = "GAME OVER";
            String sub = "Press SPACE to restart";
            Font big = new Font("Arial", Font.BOLD, 36);
            g.setColor(Color.RED);
            g.setFont(big);
            FontMetrics fm = g.getFontMetrics(big);
            int mx = (boardWidth - fm.stringWidth(msg)) / 2;
            int my = boardHeight / 2 - fm.getHeight();
            g.drawString(msg, mx, my);

            g.setFont(new Font("Arial", Font.PLAIN, 18));
            fm = g.getFontMetrics();
            int sx = (boardWidth - fm.stringWidth(sub)) / 2;
            g.drawString(sub, sx, my + 40);
        }
    }

    private void move() {
        // Ship movement (continuous while keys held)
        if (!gameOver) {
            if (leftPressed && ship.x - shipVelocityX >= 0) {
                ship.x -= shipVelocityX;
            }
            if (rightPressed && ship.x + ship.width + shipVelocityX <= boardWidth) {
                ship.x += shipVelocityX;
            }
        }

        // Aliens
        boolean touchedBorder = false;
        for (Block alien : alienArray) {
            if (alien.alive) {
                alien.x += alienVelocityX;

                // if any alien touches the borders -> reverse all and move down
                if (alien.x + alien.width >= boardWidth || alien.x <= 0) {
                    touchedBorder = true;
                }

                if (alien.y + alien.height >= ship.y) {
                    gameOver = true;
                }
            }
        }
        if (touchedBorder) {
            alienVelocityX *= -1;
            // move all aliens down one row
            for (Block b : alienArray) {
                b.y += alienHeight;
                // prevent stuck in border
                b.x += alienVelocityX * 2;
            }
        }

        // Bullets movement & collision
        for (Block bullet : bulletArray) {
            if (!bullet.used) {
                bullet.y += bulletVelocityY;
                // collision check with aliens
                for (Block alien : alienArray) {
                    if (!bullet.used && alien.alive && detectCollision(bullet, alien)) {
                        bullet.used = true;
                        alien.alive = false;
                        alienCount--;
                        score += 100;
                    }
                }
            }
        }

        // Remove used or off-screen bullets from front while any present
        while (!bulletArray.isEmpty() && (bulletArray.getFirst().used || bulletArray.getFirst().y + bulletHeight < 0)) {
            bulletArray.removeFirst();
        }

        // Next level check
        if (alienCount <= 0) {
            // level bonus
            score += alienColumns * alienRows * 50;
            // increase difficulty but capped
            alienColumns = Math.min(alienColumns + 1, columns / 2 - 2); // cap columns
            alienRows = Math.min(alienRows + 1, rows - 6); // cap rows
            alienArray.clear();
            bulletArray.clear();
            alienVelocityX = 1 + (alienRows / 3); // slightly faster each level
            createAliens();
        }
    }

    private void createAliens() {
        Random random = new Random();
        for (int r = 0; r < alienRows; r++) {
            for (int c = 0; c < alienColumns; c++) {
                Image img = alienImgArray.get(random.nextInt(alienImgArray.size()));
                Block alien = new Block(
                        alienX + c * alienWidth,
                        alienY + r * alienHeight,
                        alienWidth,
                        alienHeight,
                        img
                );
                alienArray.add(alien);
            }
        }
        alienCount = 0;
        for (Block a : alienArray) if (a.alive) alienCount++;
    }

    private boolean detectCollision(Block a, Block b) {
        return a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameOver) {
            gameLoop.stop();
        }
    }

    // KeyListener
    @Override
    public void keyTyped(KeyEvent e) {
        // not used
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameOver) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                restartGame();
            }
            return;
        }

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> leftPressed = true;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> rightPressed = true;
            case KeyEvent.VK_SPACE -> {
                // fire bullet (centered on ship)
                int bx = ship.x + ship.width / 2 - bulletWidth / 2;
                int by = ship.y - bulletHeight;
                Block bullet = new Block(bx, by, bulletWidth, bulletHeight, null);
                bulletArray.add(bullet);
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> leftPressed = false;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> rightPressed = false;
            case KeyEvent.VK_SPACE -> {
                // nothing on release — firing handled on press
            }
        }
    }

    private void restartGame() {
        ship.x = shipXInit;
        ship.y = shipYInit;
        alienArray.clear();
        bulletArray.clear();
        score = 0;
        alienVelocityX = 1;
        alienColumns = 3;
        alienRows = 2;
        gameOver = false;
        createAliens();
        gameLoop.start();
        requestFocusInWindow();
    }
}
