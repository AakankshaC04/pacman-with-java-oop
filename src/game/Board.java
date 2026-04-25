package game;
import utilities.InvalidMapException;
public class Board {

    private final Tile[][] tiles;
    private final boolean[][] pellet;

    public final int width;
    public final int height;

    public Board(int width, int height) {
        this.width = width;
        this.height = height;

        tiles = new Tile[height][width];
        pellet = new boolean[height][width];

        // floor + pellets everywhere
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = new Tile(false);
                pellet[y][x] = true;
            }
        }

        // =============== BORDER WALLS ===============
        for (int x = 0; x < width; x++) {
            setWallAndClearPellet(x, 0);
            setWallAndClearPellet(x, height - 1);
        }
        for (int y = 0; y < height; y++) {
            setWallAndClearPellet(0, y);
            setWallAndClearPellet(width - 1, y);
        }
// =============== HORIZONTAL BARS (with openings) ===============
        int[] horRows = {3, 7, 11};
        for (int r : horRows) {
            if (r <= 0 || r >= height - 1) continue;

            for (int x = 2; x < width - 2; x++) {
                // REMOVE walls completely in columns 6–13
                if (x >= 6 && x <= 13) continue;

                setWallAndClearPellet(x, r);
            }
        }


// =============== VERTICAL BARS (with openings) ===============
        int[] vertCols = {4, width - 5}; // NO middle column anymore
        for (int c : vertCols) {
            if (c <= 0 || c >= width - 1) continue;

            for (int y = 2; y < height - 2; y++) {
                setWallAndClearPellet(c, y);
            }
        }


        int boxCenterX = width / 2;
        int boxCenterY = height / 2 - 1;
        int boxW = 5;
        int boxH = 3;
        int boxLeft = boxCenterX - boxW / 2;
        int boxTop = boxCenterY - boxH / 2;
        for (int yy = boxTop; yy < boxTop + boxH; yy++) {
            for (int xx = boxLeft; xx < boxLeft + boxW; xx++) {
                boolean border = (yy == boxTop) || (yy == boxTop + boxH - 1) || (xx == boxLeft) || (xx == boxLeft + boxW - 1);
                if (border) {
                    int exitX = boxLeft + boxW / 2;
                    int exitY = boxTop + boxH - 1;
                    if (!(xx == exitX && yy == exitY)) {
                        setWallAndClearPellet(xx, yy);
                    }
                } else {
                    pellet[yy][xx] = false;
                }
            }
        }

        // open center corridor
        int midCol = width / 2;
        for (int y = 2; y < height - 2; y++) {
            clearWallAndEnablePellet(midCol, y);
        }

        // Clear the player start cell
        if (inBounds(1, 1)) {
            pellet[1][1] = false;
            clearWallAndEnablePellet(1, 1);
        }
    }

    // --- NEW: reset pellets to their initial 'floor' state (not walls) ---
    // This is intentionally simple: any non-wall tile will receive a pellet.
    // It's safe and minimal — keeps restart behavior working.
    public void resetPellets() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                pellet[y][x] = !tiles[y][x].isWall();
            }
        }
        // Optionally remove pellets inside ghost box if you kept it pellet-free initially:
        // (You can add additional logic here if your board requires special pellet layout)
    }
    // default size
    public static Board loadDefault() throws InvalidMapException {
        Board b = new Board(20, 15);
        if (b.width < 5 || b.height < 5) throw new InvalidMapException("game.Board too small");
        return b;
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private void setWallAndClearPellet(int x, int y) {
        if (!inBounds(x, y)) return;
        tiles[y][x].setWall(true);
        pellet[y][x] = false;
    }

    private void clearWallAndEnablePellet(int x, int y) {
        if (!inBounds(x, y)) return;
        tiles[y][x].setWall(false);
        pellet[y][x] = true;
    }

    public boolean isWall(int x, int y) {
        if (!inBounds(x, y)) return true;
        return tiles[y][x].isWall();
    }

    public Tile getTile(int x, int y) {
        if (!inBounds(x, y)) return new Tile(true);
        return tiles[y][x];
    }

    public boolean hasPellet(int x, int y) {
        if (!inBounds(x, y)) return false;
        return pellet[y][x];
    }

    public void eatPellet(int x, int y) {
        if (!inBounds(x, y)) return;
        pellet[y][x] = false;
    }
    public boolean hasAnyPellets() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (pellet[y][x]) return true;
            }
        }
        return false;
    }
}
