package ui;

import enemy.Ghost;
import game.Board;
import game.EntityContainer;
import player.Player;

import game.GameEntity;

import utilities.Direction;
import utilities.Movable;
import utilities.Drawable;
import utilities.InvalidMoveException;

import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.JOptionPane;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.InputStream;

public class GamePanel extends JPanel implements KeyListener {

    public static BufferedImage imgPacman = null;
    public static BufferedImage imgGhost = null;
    public static BufferedImage imgWall = null;
    public static BufferedImage imgPellet = null;

    private final Board board;
    private final EntityContainer<GameEntity> entities;
    private final Player player;
    private final List<Ghost> ghosts;

    private static final int CELL_SIZE = 24;

    private final Map<Integer, Direction> keyMap = new HashMap<>();

    // game loop & state
    private Timer timer;
    private boolean deathCooldown = false;
    private boolean gameOver = false;

    public GamePanel(Board board,
                     EntityContainer<GameEntity> entities,
                     Player player,
                     List<Ghost> ghosts) {

        this.board = board;
        this.entities = entities;
        this.player = player;
        this.ghosts = ghosts;

        initializePlayerViews();

        setPreferredSize(new Dimension(board.width * CELL_SIZE, board.height * CELL_SIZE));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        keyMap.put(KeyEvent.VK_UP, Direction.UP);
        keyMap.put(KeyEvent.VK_DOWN, Direction.DOWN);
        keyMap.put(KeyEvent.VK_LEFT, Direction.LEFT);
        keyMap.put(KeyEvent.VK_RIGHT, Direction.RIGHT);

        loadImages();
        startLoop();
    }

    private void initializePlayerViews() {
        GameEntity entityView = player;
        Movable movableView = player;
        Drawable drawableView = player;

        // use references meaningfully
        entityView.update();

    }
    
    private void checkGhostCollision() {
        if (deathCooldown || gameOver) return;

        int px = player.getX();
        int py = player.getY();

        for (Ghost g : ghosts) {
            if (g.getX() == px && g.getY() == py) {
                // lose life
                player.hit();
                resetPositions();

                // small invincibility so we don't instantly die again
                deathCooldown = true;
                Timer t = new Timer(800, ev -> {
                    deathCooldown = false;
                    ((Timer) ev.getSource()).stop();
                });
                t.start();

                // game over check
                if (player.getLives().getLives() <= 0) {
                    gameOver = true;
                    if (timer != null) {
                        timer.stop();
                    }

                    JOptionPane.showMessageDialog(
                            this,
                            "Game Over\nClick OK to restart the game.",
                            "Game Over",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    // restart after OK
                    restartGame();
                }

                return; // handle only one collision per tick
            }
        }
    }

    // reset positions after hit or restart
    public void resetPositions() {
        // player spawn
        player.setX(1);
        player.setY(1);

        // ghosts spawn (center-ish)
        int gx = board.width / 2;
        int gy = board.height / 2;

        for (Ghost g : ghosts) {
            g.setX(gx);
            g.setY(gy);
        }
    }

    private void restartGame() {
        // reset lives (player.Lives.reset() must exist)
        player.getScore().reset();
        player.getLives().reset();
        board.resetPellets();
        // optional: reset score if player.Score has reset()
        // player.getScore().reset();

        resetPositions();
        gameOver = false;
        deathCooldown = false;

        if (timer != null) {
            timer.start();
        } else {
            startLoop();
        }
        repaint();
    }

    private void startLoop() {
        // use the field 'timer', not a local variable
        timer = new Timer(160, e -> {
            try {
                if (gameOver) return;

                for (GameEntity entity : entities.all()) {
                    entity.update();
                }
                // ✅ check win condition
                if (!board.hasAnyPellets()) {
                    gameOver = true;
                    timer.stop();

                    JOptionPane.showMessageDialog(
                            this,
                            "You Win!\nAll pellets collected.",
                            "Victory",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    restartGame();
                    return;
                }

                checkGhostCollision();
                repaint();
            } catch (InvalidMoveException ex) {
                System.err.println("Invalid move: " + ex.getMessage());
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // draw board
        for (int y = 0; y < board.height; y++) {
            for (int x = 0; x < board.width; x++) {
                int px = x * CELL_SIZE;
                int py = y * CELL_SIZE;

                if (board.isWall(x, y)) {
                    if (imgWall != null) {
                        g.drawImage(imgWall, px, py, CELL_SIZE, CELL_SIZE, null);
                    } else {
                        g.setColor(Color.BLUE);
                        g.fillRect(px, py, CELL_SIZE, CELL_SIZE);
                    }
                } else {
                    g.setColor(Color.BLACK);
                    g.fillRect(px, py, CELL_SIZE, CELL_SIZE);

                    if (board.hasPellet(x, y)) {
                        if (imgPellet != null) {
                            g.drawImage(imgPellet,
                                    px + CELL_SIZE / 4,
                                    py + CELL_SIZE / 4,
                                    CELL_SIZE / 2,
                                    CELL_SIZE / 2, null);
                        } else {
                            g.setColor(Color.WHITE);
                            g.fillOval(px + CELL_SIZE / 2 - 2,
                                    py + CELL_SIZE / 2 - 2, 4, 4);
                        }
                    }
                }
            }
        }

        // draw entities
        for (GameEntity entity : entities.all()) {
            entity.draw(g, CELL_SIZE);
        }

        // HUD
        g.setColor(Color.WHITE);
        g.drawString("player.Score: " + player.getScore().getPoints(), 10, 15);
        g.drawString("player.Lives: " + player.getLives().getLives(), 120, 15);
    }

    private void loadImages() {
        try {
            imgPacman = load("/resources/pacman.png");
            imgGhost  = load("/resources/ghost.png");

            System.out.println("Pacman image loaded: " + (imgPacman != null));
            System.out.println("enemy.Ghost image loaded: " + (imgGhost != null));
        } catch (Exception e) {
            System.err.println("Image load failed, using fallback shapes.");
        }
    }

    private BufferedImage load(String path) throws Exception {
        InputStream s = getClass().getResourceAsStream(path);
        return (s == null) ? null : ImageIO.read(s);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameOver) {
            // ignore movement while in gameOver state
            return;
        }

        Direction d = keyMap.get(e.getKeyCode());
        if (d != null) {
            player.move(d);
            repaint();
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}














