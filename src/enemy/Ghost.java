package enemy;
import game.Board;
import game.MovingEntity;

import utilities.Direction;
import utilities.Enemy;
import utilities.MovementStrategy;

import ui.GamePanel;
import java.awt.Graphics;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Ghost extends MovingEntity implements Enemy {

    private final Random rand = new Random();
    private int speedTick = 1;
    private int tickCounter = 0;
    private boolean scared = false;
    private MovementStrategy strategy;
    public Ghost(int x, int y, Board board) {
        super(x, y, board);
    }
    private Direction lastDirection = null;

    public void setSpeedTicks(int ticks) {
        if (ticks < 1) ticks = 1;
        this.speedTick = ticks;
    }
    public void setStrategy(MovementStrategy strategy) {
        this.strategy = strategy;
    }
    // REQUIRED by util.Enemy interface ✅
    @Override
    public void scare() {
        scared = true;
        setSpeedTicks(2); // slower when scared
    }

    private Direction getOpposite(Direction d) {
        switch (d) {
            case UP: return Direction.DOWN;
            case DOWN: return Direction.UP;
            case LEFT: return Direction.RIGHT;
            case RIGHT: return Direction.LEFT;
        }
        return null;
    }

    private void doRandomStep() {
        int x0 = getX();
        int y0 = getY();

        List<Direction> options = new ArrayList<>();
        if (!board.isWall(x0 - 1, y0)) options.add(Direction.LEFT);
        if (!board.isWall(x0 + 1, y0)) options.add(Direction.RIGHT);
        if (!board.isWall(x0, y0 - 1)) options.add(Direction.UP);
        if (!board.isWall(x0, y0 + 1)) options.add(Direction.DOWN);

        if (options.isEmpty()) return;
        if (lastDirection != null && options.size() > 1) {
            options.remove(getOpposite(lastDirection));
        }
        Direction d = options.get(rand.nextInt(options.size()));
        setX(x0 + d.dx());
        setY(y0 + d.dy());

        lastDirection = d;
    }

    @Override
    public void move(Direction direction) {
        doRandomStep(); // ignore direction for ghosts
    }

    @Override
    public void update() {
        tickCounter = (tickCounter + 1) % speedTick;
        if (tickCounter != 0) return;

        if (strategy != null) {
            strategy.move(this);   // ✅ use strategy
        } else {
            doRandomStep();        // fallback
        }
    }

    @Override
    public void draw(Graphics g, int cellSize) {
        int px = getX() * cellSize;
        int py = getY() * cellSize;

        if (GamePanel.imgGhost != null) {
            g.drawImage(GamePanel.imgGhost, px, py, cellSize, cellSize, null);
        } else {
            g.setColor(Color.CYAN);   // fallback if image fails
            g.fillOval(px + 3, py + 3, cellSize - 6, cellSize - 6);
        }
    }
}
