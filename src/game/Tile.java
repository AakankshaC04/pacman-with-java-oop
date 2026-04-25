package game;

public class Tile {

    private boolean wall;  // information hiding

    public Tile(boolean wall) {
        this.wall = wall;
    }

    public boolean isWall() {
        return wall;
    }

    public void setWall(boolean wall) {
        this.wall = wall;
    }
}
