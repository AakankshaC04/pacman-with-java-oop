package game;

import utilities.Drawable;

import java.awt.Graphics;

// Abstract base class: abstraction, inheritance, encapsulation, information hiding
public abstract class GameEntity implements Drawable {
    protected GameEntity(int x, int y) {
        this.id = ++entityCount;
        this.x = x;
        this.y = y;
    }
    private static int entityCount = 0;
    private static final int DEFAULT_SPEED = 1;
    private final int id;
    private int x;
    private int y;


    public int getId() {
        return id;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    // Public so strategies and other classes can move entities
    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getSpeed() {
        return DEFAULT_SPEED;
    }

    public abstract void update();

    @Override
    public abstract void draw(Graphics g, int cellSize);
}

//    protected game.GameEntity(int x, int y) {
//        this.id = ++entityCount;
//        this.x = x;
//        this.y = y;
//    }

/*// Info hiding 3-step examples:
        // 1) private
        // 2) class vs instance
        // 3) constant vs variable

        private static int entityCount = 0;             // private class variable
        private static final int DEFAULT_SPEED = 1;     // private class constant

        private final int id;                           // private instance constant
        private int x;                                  // private instance variable
        private int y;
*/






