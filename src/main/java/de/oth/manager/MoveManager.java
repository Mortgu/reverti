package de.oth.manager;

import de.oth.board.Board;
import de.oth.board.Field;
import de.oth.board.Stone;
import de.oth.networking.Move;
import de.oth.utils.BoardUtilities;

import de.oth.board.Field;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.Random;

import static de.oth.utils.BoardUtilities.directionToDelta;
import static de.oth.utils.BoardUtilities.getPlayerPositions;

public class MoveManager {

    private final HashSet<Stone> validPositions;
    Random random;
    private Board board;

    public MoveManager(Board board) {
        this.validPositions = new HashSet<>();
        random = new Random();
        this.board = board;
    }

    // Checks for valid positions in given board array in class Board
    public void calculateValidPositions() {
        board.calculatePlayerStones(board.getPlayerIdentifier());
        ArrayList<Stone> playerPositions = board.getPlayerStones(board.getPlayerIdentifier());
        System.out.println("player " + board.getPlayerIdentifier() + " has " + playerPositions.size() + " positions");

        validPositions.clear();

        for (Stone position : playerPositions) {
            for (int i = 0; i < 8; i++) {
                int[] deltaDirection = directionToDelta(i);
                Stone valid = runPath(position.getRow(), position.getColumn(), deltaDirection);
                if (valid != null)
                    validPositions.add(valid);
            }
        }
        System.out.println("valid moves for player " + board.getPlayerIdentifier() + ":");
        System.out.println(validPositions);
    }

    // Checks for valid positions in specific direction
    private Stone runPath(int row, int column, int[] deltaDirection) {
        // String directionName = BoardUtilities.mapDirection(deltaDirection);

        // Counter which counts how many stones we already visited.
        int stoneCount = 0;

        // Check weather we are need to follow a transition right away.
        if (board.hasTransition(row, column, deltaDirection)) {
            int[] transition = board.getTransitionDestination(row, column, deltaDirection);

            if (!board.inBounds(transition[0], transition[1]) || !board.isEnemy(transition[0], transition[1], board.getPlayerIdentifier())) {
                return null;
            }

            row = transition[0];
            column = transition[1];
            deltaDirection = directionToDelta(transition[2]);
            stoneCount++;
        }

        int next_row = row + deltaDirection[0];
        int next_column = column + deltaDirection[1];

        while (board.inBounds(next_row, next_column)
                && board.isEnemy(next_row, next_column, board.getPlayerIdentifier())) {
            if (board.getOverwriteStoneCount() > 0 && stoneCount > 0) {
                validPositions.add(new Stone(next_row, next_column));
            }

            // Check weather we are need to follow a transition
            if (board.hasTransition(next_row, next_column, deltaDirection)) {
                int[] transition = board.getTransitionDestination(next_row, next_column, deltaDirection);
                if (new Stone(transition[0], transition[1]).equals(new Stone(next_row, next_column)) &&
                        BoardUtilities.invertDirection(transition[2]) == BoardUtilities
                                .deltaToDirection(deltaDirection))
                    return null;

                next_row = transition[0];
                next_column = transition[1];
                deltaDirection = directionToDelta(transition[2]);
                stoneCount += 1;

                continue;
            }

            next_row += deltaDirection[0];
            next_column += deltaDirection[1];

            stoneCount += 1;
        }

        if (board.isWall(next_row, next_column) || stoneCount <= 0
                || board.isCurrentPlayerAt(next_row, next_column, board.getPlayerIdentifier()))
            return null;


        return new Stone(next_row, next_column);
    }

    public void move(Move m) {
        if (m.getPlayerID() == board.getPlayerIdentifier()) {
            // calculateValidPositions();
            if (!board.inBounds(m.getY(), m.getX()) || !validPositions.contains(new Stone(m.getY(), m.getX()))) {
                System.out.println("Invalid position!");
                return;
            }
        }

        Stone stone = new Stone(m.getY(), m.getX(), board);

        // Set Field to players id
        board.setField(m.getY(), m.getX(), m.getPlayerID());

        // Paint the Board!
        paint(enclose(m.getY(), m.getX(), m.getPlayerID()), m.getPlayerID());

        // Run special code
        stone.getType().run(board, m);
    }

    public void throwBomb(Move bombMove) {
        board.setField(bombMove.getY(), bombMove.getX(), '-');
    }

    private void paint(HashSet<Stone> stones, int playerID) {
        stones.forEach(stone -> {
            board.setField(stone.getRow(), stone.getColumn(), playerID);
        });
    }

    public HashSet<Stone> enclose(int row, int column, int playerIdentifier) {
        System.out.println("[BoardManager] enclosed=" + new Stone(row, column));
        HashSet<Stone> visited = new HashSet<>();

        for (int i = 0; i < 8; i++) {
            int[] direction = directionToDelta(i);
            int next_row = row + direction[0], next_column = column + direction[1];
            HashSet<Stone> temp = new HashSet<>();

            if (board.hasTransition(row, column, direction)) {
                int[] transition = board.getTransitionDestination(row, column, direction);

                next_row = transition[0];
                next_column = transition[1];
                direction = directionToDelta(transition[2]);
            }

            while (board.inBounds(next_row, next_column) && board.isEnemy(next_row, next_column, playerIdentifier)
                    && (!new Stone(next_row, next_column).equals(new Stone(row, column)))) {
                Stone Stone = new Stone(next_row, next_column);
                temp.add(Stone);

                if (board.hasTransition(next_row, next_column, direction)) {
                    int[] transition =board.getTransitionDestination(next_row, next_column,
                            direction);

                    next_row = transition[0];
                    next_column = transition[1];
                    direction = directionToDelta(transition[2]);

                    continue;
                }

                next_row = next_row + direction[0];
                next_column = next_column + direction[1];
            }

            if (board.isPlayerAt(playerIdentifier, next_row, next_column) && (!new Stone(next_row, next_column).equals(new Stone(row, column)))) {
                visited.addAll(temp);
            }
        }
        return visited;
    }


    public HashSet<Stone> getValidPositions() {
        return validPositions;
    }

    public Stone randomStone() {
        Stone randomStone = null; // no valid moves
        int size = validPositions.size();
        System.out.println("random bound: " + size);
        int randomNumber = random.nextInt(size);
        int i = 0;

        for (Stone s : validPositions) {
            if (i == randomNumber) {
                randomStone = new Stone(s.getRow(), s.getColumn(), board);
            }
            i++;
        }
        return randomStone;

    }

    public Stone randomBomb() {
        Stone bomb = null;
        int randomRow = random.nextInt(board.getHeight());
        int randomCol = random.nextInt(board.getWidth());
        while ((bomb = new Stone(randomRow, randomCol, board)).getType() == Field.WALL) {
            randomRow = random.nextInt(board.getHeight());
            randomCol = random.nextInt(board.getWidth());
        }
        return bomb;
    }
}
