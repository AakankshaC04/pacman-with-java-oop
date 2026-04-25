package game;

import utilities.Direction;
import utilities.Movable;

public abstract class MovingEntity extends GameEntity implements Movable {

    protected final Board board; // composition

    protected MovingEntity(int x, int y, Board board) {
        super(x, y);
        this.board = board;
    }
    public Board getBoard() {
        return board;
    }

    @Override
    public abstract void move(Direction direction);

    @Override
    public void update() {
        // default: do nothing; subclasses override
    }
}
