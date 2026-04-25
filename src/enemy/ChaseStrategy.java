package enemy;

import game.Board;
import player.Player;
import utilities.MovementStrategy;

public class ChaseStrategy implements MovementStrategy {

    private int tick = 0;                 // controls speed
    private static final int SPEED = 3;
    private final Player target;          // chasing this player

    public ChaseStrategy(Player target) {
        this.target = target;
    }

    @Override
    public void move(Ghost ghost) {

        tick++;
        if (tick % SPEED != 0)
            return; // slower movement

        int gx = ghost.getX();
        int gy = ghost.getY();
        int tx = target.getX();
        int ty = target.getY();

        int dx = Integer.compare(tx, gx);
        int dy = Integer.compare(ty, gy);

        // try horizontal first
        tryStep(ghost, gx + dx, gy);
        // then vertical
        tryStep(ghost, ghost.getX(), gy + dy);
    }

    private void tryStep(Ghost ghost, int nx, int ny) {
        Board board = ghost.getBoard();   // encapsulation-safe access

        if (!board.isWall(nx, ny)) {
            ghost.setX(nx);
            ghost.setY(ny);
        }
    }
}
