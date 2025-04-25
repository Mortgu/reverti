package de.oth.manager;

import de.oth.board.Board;
import de.oth.board.Field;
import de.oth.board.Stone;
import de.oth.networking.Move;

import de.oth.board.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.Random;

import static de.oth.utils.BoardUtilities.directionToDelta;
import static de.oth.utils.BoardUtilities.getPlayerPositions;

public class MoveManager {

    Random random;
    private final Board board;

    public MoveManager(Board board) {
        random = new Random();
        this.board = board;
    }

    // Checks for valid positions in given board array in class Board
    public HashSet<Stone> calculate(int playerIdentifier, HashSet<Stone> positions) {
        HashSet<Stone> validMoves = new HashSet<>();

        for (Stone position : positions) {
            for (int i = 0; i < 8; i++) {
                int[] deltaDirection = directionToDelta(i);

                HashSet<Stone> directionMoves = calculateDirection(position.getRow(), position.getColumn(), deltaDirection, playerIdentifier, 0);
                validMoves.addAll(directionMoves);
            }
        }
        System.out.println("valid moves for player " + playerIdentifier + ":");

        return validMoves;
    }

    private HashSet<Stone> calculateDirection(int row, int column, int[] deltaDirection, int playerId, int visitedStones) {
        HashSet<Stone> result = new HashSet<>();

        Stone currentStone = new Stone(row, column, board);

        /* Check if we are already on a transition stone */
        if (board.hasTransition(row, column, deltaDirection)) {
            int[] dest = board.getTransitionDestination(row, column, deltaDirection);
            Stone destStone = new Stone(dest[0], dest[1]);

            if (visitedStones > 0 && destStone.inBounds() && destStone.settable()) {
                result.add(currentStone);
                return result;
            }

            row = dest[0];
            column = dest[1];
            deltaDirection = directionToDelta(dest[2]);
        }
        currentStone = new Stone(row, column, board);

        if ((visitedStones > 0 && currentStone.settable()) || (visitedStones > 0 && board.getOverwriteStoneCount() > 0)) {
            result.add(currentStone);
            return result;
        }

        int next_r = row + deltaDirection[0];
        int next_c = column + deltaDirection[1];

        while (board.inBounds(next_r, next_c) && board.isEnemy(next_r, next_c, playerId)) {
            visitedStones++;

            /* Check if we hit another transition */
            if (board.hasTransition(next_r, next_c, deltaDirection)) {
                int[] dest = board.getTransitionDestination(next_r, next_c, deltaDirection);
                Stone destStone = new Stone(dest[0], dest[1]);

                if (visitedStones > 0 && destStone.getType() == Field.EMPTY) {
                    result.add(destStone);
                    return result;
                }

                result.addAll(calculateDirection(dest[0], dest[1], directionToDelta(dest[2]), playerId, visitedStones));
                return result;
            }

            next_r += deltaDirection[0];
            next_c += deltaDirection[1];
        }

        Stone stone = new Stone(next_r, next_c, board);

        if (!stone.inBounds() || visitedStones == 0 || stone.getType() == Field.WALL)
            return new HashSet<>();

        if (board.getOverwriteStoneCount() > 0 || stone.getType() == Field.EMPTY)
            result.add(stone);

        return result;
    }

    public void move(Move m) {
        if (m.getPlayerID() != board.getPlayerIdentifier()) return;

        HashSet<Stone> moves = calculate(m.getPlayerID(), getPlayerPositions(m.getPlayerID(), board.getMap()));

        Stone stone = new Stone(m.getY(), m.getX(), board);

        // Set Field to players id
        board.setField(m.getY(), m.getX(), m.getPlayerID());

        // Paint the Board!
        paint(enclose(m.getY(), m.getX(), m.getPlayerID()), m.getPlayerID());

        // Run special code
        stone.getType().run(board, m);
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
                    int[] transition = board.getTransitionDestination(next_row, next_column,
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

    // bombs can be placed on any field of the map
    // as long as it is not out of bounds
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
