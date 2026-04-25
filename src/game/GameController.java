package game;
import player.Player;
import enemy.Ghost;

import ui.GamePanel;

import utilities.InvalidMapException;
import utilities.Enemy;
import utilities.Movable;
import utilities.Drawable;

import javax.swing.JFrame;
import java.util.ArrayList;
import java.util.List;

public class GameController {

    private final JFrame frame;                       // composition
    private final Board board;
    private final Player player;
    private final List<Ghost> ghosts;
    private final EntityContainer<GameEntity> entities;
    private final GamePanel panel;

    public GameController() throws InvalidMapException {
        this.frame = new JFrame("Pac-Man OOP Demo");
        this.board = Board.loadDefault();        // may throw util.InvalidMapException
        this.player = new Player(1, 1, board);
        this.ghosts = new ArrayList<>();
        this.entities = new EntityContainer<>();

        // ✅ use the existing enemy.Ghost(int, int, game.Board) constructor
        Ghost g1 = new Ghost(5, 5, board);
        Ghost g2 = new Ghost(10, 5, board);
        Ghost g3 = new Ghost(10, 8, board);

        // ✅ assign strategies , smart ghost
//        g1.setStrategy(new enemy.ChaseStrategy(player));
        // g2, g3 → random fallback

        ghosts.add(g1);
        ghosts.add(g2);
        ghosts.add(g3);

        // parametric polymorphism: game.EntityContainer<T extends game.GameEntity>
        entities.add(player);
        entities.add(g1);
        entities.add(g2);
        entities.add(g3);

        //set speed for all ghost differently
        g1.setSpeedTicks(1); // fast
        g2.setSpeedTicks(2); // medium
        g3.setSpeedTicks(2); // medium

        // subtyping / multityping example (one object, many types)
        Enemy asEnemy = g1;
        Movable asMovable = g1;
        Drawable asDrawable = g1;
        // (only for report / oral exam, no runtime use needed)

        this.panel = new GamePanel(board, entities, player, ghosts);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void start() {
        frame.setVisible(true);
        panel.requestFocusInWindow(); // ensure key events go to panel
    }

    // example method for explaining subtyping in the report/oral
    private void demonstrateSubtyping(Ghost ghost) {
        Enemy e = ghost;
        Movable m = ghost;
        Drawable d = ghost;
        // we don't call anything here; it's just to show the types are compatible
    }

    public Player getPlayer() {
        return player;
    }
}

