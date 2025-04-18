package de.oth.manager;

import de.oth.Main;
import de.oth.board.Stone;
import de.oth.utils.BoardUtilities;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.Random;

import static de.oth.utils.BoardUtilities.directionToDelta;

public class MoveManager {

    private final Set<Stone> validPositions;
    Random random;

    public MoveManager() {
        this.validPositions = new HashSet<>();
        random = new Random();

        run();
    }

    // Checks for valid positions in given board array in class Board
    private void run() {
        ArrayList<Stone> playerPositions = Main.getBoard()
                .getPlayerStones().get(Main.getBoard().getPlayerIdentifier() - 1);

        for (Stone position : playerPositions) {
            for (int i = 0; i < 8; i++) {
                int[] deltaDirection = directionToDelta(i);
                Stone valid = runPath(position.getRow(), position.getColumn(), deltaDirection);
                if (valid != null)
                    validPositions.add(valid);
            }
        }
    }

    // Checks for valid positions in specific direction
    private Stone runPath(int row, int column, int[] deltaDirection) {
        String directionName = BoardUtilities.mapDirection(deltaDirection);

        // Counter which counts how many stones we already visited.
        int stoneCount = 0;

        // Check weather we are need to follow a transition right away.
        if (Main.getBoard().hasTransition(row, column, deltaDirection)) {
            int[] transition = Main.getBoard().getTransitionDestination(row, column, deltaDirection);

            row = transition[0];
            column = transition[1];
            deltaDirection = directionToDelta(transition[2]);
            return null;
        }

        int next_row = row + deltaDirection[0];
        int next_column = column + deltaDirection[1];

        while (Main.getBoard().inBounds(next_row, next_column) && Main.getBoard().isEnemy(next_row, next_column)) {
            if (Main.getBoard().getOverwriteStoneCount() > 0 && stoneCount > 0) {
                validPositions.add(new Stone(next_row, next_column));
            }

            // Check weather we are need to follow a transition
            if (Main.getBoard().hasTransition(next_row, next_column, deltaDirection)) {
                int[] transition = Main.getBoard().getTransitionDestination(next_row, next_column, deltaDirection);
                if (new Stone(transition[0], transition[1]).equals(new Stone(next_row, next_column)) &&
                        BoardUtilities.invertDirection(transition[2]) == BoardUtilities
                                .deltaToDirection(deltaDirection))
                    return null;

                next_row = transition[0];
                next_column = transition[1];
                deltaDirection = directionToDelta(transition[2]);
                continue;
            }

            next_row += deltaDirection[0];
            next_column += deltaDirection[1];

            stoneCount += 1;
        }

        if (Main.getBoard().isWall(next_row, next_column) || stoneCount <= 0
                || Main.getBoard().isCurrentPlayerAt(next_row, next_column))
            return null;

        return new Stone(next_row, next_column);
    }

    // Updates validPositions by running function run again.
    public void update() {

    }

    public void move(int row, int column, int playerID) {
        System.out.println("valid moves for player " + playerID + ":");
        System.out.println(validPositions);
        System.out.println("moving to x,y = " + column + "," + row);
        if (playerID == Main.getBoard().getPlayerIdentifier()) {
            if (!Main.getBoard().inBounds(row, column) || !validPositions.contains(new Stone(row, column))) {
                System.out.println("Invalid position!");
                return;
            }
        }

        Stone stone = new Stone(row, column, Main.getBoard());

        // Set Field to players id
        Main.getBoard().setField(row, column, playerID);

        // Paint the Board!
        paint(enclose(row, column), playerID);

        // Run special code
        stone.getType().run(Main.getBoard());
    }

    public void updateBoard(int row, int col, int playerID) {
        Main.getBoard().setField(row, col, playerID);

        // Paint the Board!
        paint(enclose(row, col), playerID);

        // Set Field to players id
        Main.getBoard().setField(row, col, playerID);
    }

    private void paint(HashSet<Stone> stones, int playerID) {
        stones.forEach(stone -> {
            Main.getBoard().setField(stone.getRow(), stone.getColumn(), playerID);
        });
    }

    private HashSet<Stone> enclose(int row, int column) {
        HashSet<Stone> Stones = new HashSet<>();

        for (int i = 0; i < 8; i++) {
            int[] direction = directionToDelta(i);
            int next_row = row + direction[0], next_column = column + direction[1];
            HashSet<Stone> temp = new HashSet<>();

            if (Main.getBoard().hasTransition(row, column, direction)) {
                int[] transition = Main.getBoard().getTransitionDestination(row, column, direction);

                next_row = transition[0];
                next_column = transition[1];
                direction = directionToDelta(transition[2]);
            }

            while (Main.getBoard().inBounds(next_row, next_column) && Main.getBoard().isEnemy(next_row, next_column)
                    && (!new Stone(next_row, next_column).equals(new Stone(row, column)))) {
                Stone Stone = new Stone(next_row, next_column);
                temp.add(Stone);

                if (Main.getBoard().hasTransition(next_row, next_column, direction)) {
                    int[] transition = Main.getBoard().getTransitionDestination(next_row, next_column, direction);

                    next_row = transition[0];
                    ;
                    next_column = transition[1];
                    ;
                    direction = directionToDelta(transition[2]);

                    continue;
                }

                next_row = next_row + direction[0];
                next_column = next_column + direction[1];
            }

            if (Main.getBoard().isCurrentPlayerAt(next_row, next_column)
                    && (!new Stone(next_row, next_column).equals(new Stone(row, column)))) {
                Stones.addAll(temp);
            }
        }

        return Stones;
    }

    public Set<Stone> getValidPositions() {
        return validPositions;
    }

    public Stone randomStone() {
        System.out.println("valid move set: " + validPositions);
        Stone randomStone = new Stone(-1, -1); // no valid moves
        int size = validPositions.size();
        int randomNumber = random.nextInt(size);
        int i = 0;

        for (Stone s : validPositions) {
            if (i == randomNumber) {
                randomStone = s;
            }
            i++;
        }
        return randomStone;

    }

}
