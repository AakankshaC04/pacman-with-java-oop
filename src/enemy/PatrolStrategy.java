package enemy;

import java.awt.Point;
import utilities.MovementStrategy;
public class PatrolStrategy implements MovementStrategy {

    private final Point[] path = {
            new Point(5, 5),
            new Point(10, 5),
            new Point(10, 8),
            new Point(5, 8)
    };

    private int index = 0;

    @Override
    public void move(Ghost ghost) {
        Point target = path[index];

        if (ghost.getX() == target.x && ghost.getY() == target.y) {
            index = (index + 1) % path.length;
            target = path[index];
        }

        int dx = Integer.compare(target.x, ghost.getX());
        int dy = Integer.compare(target.y, ghost.getY());

        int nx = ghost.getX() + dx;
        int ny = ghost.getY() + dy;

        if (!ghost.getBoard().isWall(nx, ny)) {
            ghost.setX(nx);
            ghost.setY(ny);
        }
    }
}