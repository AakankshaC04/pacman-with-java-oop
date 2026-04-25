package player;

public class Lives {

    private int lives;

    public Lives() {
        this.lives = 3; // default 3 lives
    }

    public int getLives() {
        return lives;
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    public void reset() {
        lives = 3;
    }
}
