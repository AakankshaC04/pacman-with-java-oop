package player;

import ui.GamePanel;
import game.Board;
import game.MovingEntity;
import utilities.Hitable;
import utilities.Direction;
import java.awt.Graphics;
import java.awt.Color;

public class Player extends MovingEntity implements Hitable {

    private final Score score;     // composition
    private final Lives lives;     // composition

    public Player(int x, int y, Board board) {
        super(x, y, board);
        this.score = new Score();
        this.lives = new Lives();   // uses default inside player.Lives

        // ✅ polymorphism demo (does NOT affect gameplay)
        score.addPoints(5L);   // long overload
        score.addPoints(2.5);  // double → int (coercion)
        score.reset();         // reset back to 0
    }

    @Override
    public void move(Direction direction) {
        int nx = getX() + direction.dx();
        int ny = getY() + direction.dy();

        // throw domain-specific unchecked exception if move invalid
        if (board.isWall(nx, ny)) {
           return;
        }

        // apply move
        setX(nx);
        setY(ny);

        // pellet handling
        if (board.hasPellet(nx, ny)) {
            board.eatPellet(nx, ny);
            score.addPoints(10); // pellet bonus
        }
    }

    @Override
    public void update() {
        // entity-specific update logic
    }

    public Score getScore() {
        return score;
    }

    public Lives getLives() {
        return lives;
    }

    @Override
    public void hit() {
        lives.loseLife();
    }

    @Override
    public void draw(Graphics g, int cellSize) {
        int px = getX() * cellSize;
        int py = getY() * cellSize;

        if (GamePanel.imgPacman != null) {
            g.drawImage(GamePanel.imgPacman, px, py, cellSize, cellSize, null);
        } else {
            g.setColor(Color.YELLOW);
            g.fillOval(px + 4, py + 4, cellSize - 8, cellSize - 8);
        }
    }
}
