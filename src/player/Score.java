package player;

public class Score {

    private int points;

    public Score() {
        this.points = 0;
    }

    public void addPoints(int value) {
        points += value;
    }

    public void addPoints(long value) {
        points += (int) value;
    }

    public void addPoints(double value) {
        points += (int) Math.round(value);
    }

    public int getPoints() {
        return points;
    }

    public void reset() {
        points = 0;
    }
}
