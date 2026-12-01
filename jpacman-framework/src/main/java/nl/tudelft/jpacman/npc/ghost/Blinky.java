package nl.tudelft.jpacman.npc.ghost;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.board.Square;
import nl.tudelft.jpacman.board.Unit;
import nl.tudelft.jpacman.level.Player;
import nl.tudelft.jpacman.npc.Ghost;
import nl.tudelft.jpacman.sprite.Sprite;

/**
 * <p>
 * An implementation of the classic Pac-Man ghost Shadow.
 * </p>
 * <p>
 * Nickname: Blinky. As his name implies, Shadow is usually a constant shadow on
 * Pac-Man's tail. When he's not patrolling the top-right corner of the maze,
 * Shadow tries to find the quickest route to Pac-Man's position. Despite the
 * fact that Pinky's real name is Speedy, Shadow is actually the fastest of the
 * ghosts because of when there are only a few pellets left, Blinky drastically
 * speeds up, which can make him quite deadly. In the original Japanese version,
 * his name is Oikake/Akabei.
 * </p>
 * <p>
 * <b>AI:</b> When the ghosts are not patrolling in their home corners (Blinky:
 * top-right, Pinky: top-left, Inky: bottom-right, Clyde: bottom-left), Blinky
 * will attempt to shorten the distance between Pac-Man and himself. If he has
 * to choose between shortening the horizontal or vertical distance, he will
 * choose to shorten whichever is greatest. For example, if Pac-Man is four grid
 * spaces to the left, and seven grid spaces above Blinky, he'll try to move up
 * towards Pac-Man before he moves to the left.
 * </p>
 * <p>
 * Source: http://strategywiki.org/wiki/Pac-Man/Getting_Started
 * </p>
 *
 * @author Jeroen Roosen 
 *
 */
public class Blinky extends Ghost {

    /**
     * The variation in intervals, this makes the ghosts look more dynamic and
     * less predictable.
     */
    private static final int INTERVAL_VARIATION = 50;

    /**
     * The base movement interval.
     */
    private static final int MOVE_INTERVAL = 250;

    private static int ACTION_DONE;
    /**
     * Creates a new "Blinky", a.k.a. "Shadow".
     *
     * @param spriteMap
     *            The sprites for this ghost.
     */
    // TODO Blinky should speed up when there are a few pellets left, but he
    // has no way to find out how many there are.
    public Blinky(Map<Direction, Sprite> spriteMap) {

        super(spriteMap, MOVE_INTERVAL, INTERVAL_VARIATION);
        ACTION_DONE = 0;
    }

    /**
     * Say if Blinky is on chase mode or on patrol mode
     *
     * @return True if is on chase mode, False otherwise
     */
    private Boolean isChasing() {
        return ACTION_DONE < 8;
    }

    /**
     * increment the action counter, CALL IT BEFORE ANY ACTION
     */
    private void incrementActionCounter() {
        if (ACTION_DONE >= 12) { //end of the cycle
            ACTION_DONE = 0;
        }
        else {ACTION_DONE++;}

    }

    /**
     * find the best path to the top right corner
     *
     * @return the list of directions to the top right square
     */
    private Square getTopRight(){
        List<Square> visited = new ArrayList<Square>();
        List<Square> currentVisiting = new ArrayList<Square>();
        currentVisiting.add(getSquare());

        while (!currentVisiting.isEmpty()) {
            Square square = currentVisiting.remove(0); // avoid for-each problem
            visited.add(square);

            for (Direction direction : Direction.values()) { // get the next squares
                Square nextSquare = square.getSquareAt(direction);

                if (nextSquare != null && !visited.contains(nextSquare) && !currentVisiting.contains(nextSquare)) { // add only the non visited squares
                    currentVisiting.add(nextSquare);
                }
            }
            // temporary way to do it, need to verify if every map are actually square
            if (square.getSquareAt(Direction.NORTH) == null && square.getSquareAt(Direction.EAST) == null) {
                return square;
            }
        }

        return null;
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * When the ghosts are not patrolling in their home corners (Blinky:
     * top-right, Pinky: top-left, Inky: bottom-right, Clyde: bottom-left),
     * Blinky will attempt to shorten the distance between Pac-Man and himself.
     * If he has to choose between shortening the horizontal or vertical
     * distance, he will choose to shorten whichever is greatest. For example,
     * if Pac-Man is four grid spaces to the left, and seven grid spaces above
     * Blinky, he'll try to move up towards Pac-Man before he moves to the left.
     * </p>
     */
    @Override
    public Optional<Direction> nextAiMove() {
        assert hasSquare();


        // chase mode
        if (isChasing()){
            System.out.print("attack ");
            incrementActionCounter();
            Unit nearest = Navigation.findNearest(Player.class, getSquare());
            if (nearest == null) {
                return Optional.empty();
            }
            assert nearest.hasSquare();
            Square target = nearest.getSquare();

            List<Direction> path = Navigation.shortestPath(getSquare(), target, this);
            if (path != null && !path.isEmpty()) {
                return Optional.ofNullable(path.get(0));
            }
            return Optional.empty();
        }
        // patrolling mode
        else{
            System.out.print("patrol ");
            incrementActionCounter();
            Square target = getTopRight();
            System.out.println(target);
            List<Direction> path = Navigation.shortestPath(getSquare(),target,this);
            if (path != null && !path.isEmpty()) {
                System.out.print("on a chemin ");
                return Optional.ofNullable(path.get(0));
            }
            System.out.print("on a rien ");
            return Optional.empty();
        }
    }
}
