package enemy;

import java.util.Random;
import utilities.Direction;
import utilities.MovementStrategy;

public class RandomStrategy implements MovementStrategy {

    private final Random random = new Random();

    @Override
    public void move(Ghost ghost) {
        Direction[] dirs = Direction.values();
        Direction choice = dirs[random.nextInt(dirs.length)];
        int nx = ghost.getX() + choice.dx();
        int ny = ghost.getY() + choice.dy();
        if (!ghost.getBoard().isWall(nx, ny)) { //Using getBoard() (already exists) respects encapsulation + information hiding
            ghost.setX(nx);
            ghost.setY(ny);
        }
    }
}
