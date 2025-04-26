package de.oth.manager;

import de.oth.board.Board;
import de.oth.board.Field;
import de.oth.board.Stone;
import de.oth.utils.BoardUtilities;

import java.util.HashSet;
import java.util.Random;

public class MoveManager {


    public static HashSet<Stone> calculateValidMoves(int player, Board board) {
        HashSet<Stone> validMoves = new HashSet<>();
        HashSet<Stone> positions = BoardUtilities.getPlayerPositions(player, board.getMap());

        if (board.getOverwriteStoneCount() >= 1) {
            for (int row = 0; row < board.getMap().length; row++) {
                for (int column = 0; column < board.getMap()[0].length; column++) {
                    if (board.getCharacterAt(row, column) == 'x') {
                        Stone stone = new Stone(row, column, board);
                        stone.setNeedOverwriteStone(true);
                        validMoves.add(stone);
                    }
                }
            }
        }

        for (Stone position : positions) {
            for (int i = 0; i < 8; i++) {
                int[] deltaDirection = BoardUtilities.directionToDelta(i);
                int row = position.getRow(), column = position.getColumn();

                if (row == 20 && column == 13) {
                    System.out.println(" ");
                }

                if (board.hasTransition(row, column, deltaDirection)) {
                    int[] dest = board.getTransitionDestination(row, column, deltaDirection);

                    HashSet<Stone> path = followTransition(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]), player, board, 0);
                    validMoves.addAll(path);

                    continue;
                }

                int next_row = row + deltaDirection[0];
                int next_column = column + deltaDirection[1];

                if (board.isEnemy(next_row, next_column, player) && board.inBounds(next_row, next_column)) {
                    if (board.hasTransition(next_row, next_column, deltaDirection)) {
                        int[] dest = board.getTransitionDestination(next_row, next_column, deltaDirection);

                        HashSet<Stone> path = followTransition(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]), player, board, 1);
                        validMoves.addAll(path);

                        continue;
                    }

                    //validMoves.add(new Stone(next_row, next_column, board));
                    HashSet<Stone> traverse = followTransition(next_row, next_column, deltaDirection, player, board, 0);
                    validMoves.addAll(traverse);

                    next_row += deltaDirection[0];
                    next_column += deltaDirection[1];
                }
            }
        }

        return validMoves;
    }

    private static HashSet<Stone> traverseDirection(int row, int column, int[] deltaDirection, int playerIdentifier, Board board, boolean enemyFound) {
        HashSet<Stone> result = new HashSet<>();
        int next_r = row + deltaDirection[0], next_c = column + deltaDirection[1];

        while (board.inBounds(next_r, next_c) && (
                board.isEnemy(next_r, next_c, playerIdentifier) || board.getCharacterAt(next_r, next_c) == 'x')) {
            if (new Stone(next_r, next_c, board).settable() && enemyFound) {
                result.add(new Stone(next_r, next_c, board));
                return result;
            }

            if (board.isEnemy(next_r, next_c, playerIdentifier))
                enemyFound = true;

            next_r += deltaDirection[0];
            next_c += deltaDirection[1];
        }


        if (!board.inBounds(next_r, next_c))
            return new HashSet<>();

        if (board.isPlayerAt(playerIdentifier, next_r, next_c) && board.getOverwriteStoneCount() <= 0) {
            return new HashSet<>();
        }

        Stone stone = new Stone(next_r, next_c, board);

        if (board.isPlayerAt(playerIdentifier, next_r, next_c) && board.getOverwriteStoneCount() > 0) {
            stone.setNeedOverwriteStone(true);
            result.add(stone);
        }

        if (stone.settable()) {
            result.add(stone);
            //return result;
        }

        return result;
    }

    private static HashSet<Stone> followTransition(int row, int column, int[] deltaDirection, int playerIdentifier, Board board, int visitedStones) {
        HashSet<Stone> result = new HashSet<>();

        while (board.inBounds(row, column) && (board.isEnemy(row, column, playerIdentifier) || board.getCharacterAt(row, column) == 'x')) {
            if ((visitedStones > 0 || board.getCharacterAt(row, column) == 'x') && board.getOverwriteStoneCount() > 0) {
                result.add(new Stone(row, column, board));
            }
            visitedStones++;

    public void throwBomb(Move bombMove) {
        board.setField(bombMove.getY(), bombMove.getX(), '-');
    }

    private void paint(HashSet<Stone> stones, int playerID) {
        stones.forEach(stone -> {
            board.setField(stone.getRow(), stone.getColumn(), playerID);
        });
    }
            if (board.hasTransition(row, column, deltaDirection)) {
                int[] dest = board.getTransitionDestination(row, column, deltaDirection);
                HashSet<Stone> path = followTransition(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]), playerIdentifier, board, visitedStones);
                result.addAll(path);
                break;
            }

            row += deltaDirection[0];
            column += deltaDirection[1];
        }

        if (new Stone(row, column, board).settable() && visitedStones > 0) {
            result.add(new Stone(row, column, board));
            return result;
        }

        if (board.getOverwriteStoneCount() > 0 && board.isPlayerAt(playerIdentifier, row, column)) {
            result.add(new Stone(row, column, board));
        }

        return result;
    }

    public static HashSet<Stone> enclose(int row, int column, int playerIdentifier, Board board) {
        HashSet<Stone> result = new HashSet<>();

        for (int i = 0; i < 8; i++) {
            int[] deltaDirection = BoardUtilities.directionToDelta(i);

            if (!board.inBounds(row + deltaDirection[0], column + deltaDirection[1]))
                continue;

            if (board.hasTransition(row, column, deltaDirection)) {
                int[] dest = board.getTransitionDestination(row, column, deltaDirection);

                HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]), playerIdentifier, board);
                result.addAll(path);

                continue;
            }

            int next_row = row + deltaDirection[0];
            int next_column = column + deltaDirection[1];

            if ((board.isEnemy(next_row, next_column, playerIdentifier) || (board.getCharacterAt(next_row, next_column) == 'x' && board.getOverwriteStoneCount() > 0)) && board.inBounds(next_row, next_column)) {
                if (board.hasTransition(next_row, next_column, deltaDirection)) {
                    int[] dest = board.getTransitionDestination(next_row, next_column, deltaDirection);

                    HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]), playerIdentifier, board);
                    result.addAll(path);
                    if (!path.isEmpty()) result.add(new Stone(next_row, next_column, board));

                    continue;
                }

                //validMoves.add(new Stone(next_row, next_column, board));
                HashSet<Stone> traverse = encloseDirection(next_row, next_column, deltaDirection, playerIdentifier, board);
                result.addAll(traverse);
                if (!traverse.isEmpty())
                    result.add(new Stone(next_row, next_column, board));
            }
        }

        return result;
    }

    private static HashSet<Stone> encloseDirection(int row, int column, int[] deltaDirection, int playerIdentifier, Board board) {
        HashSet<Stone> result = new HashSet<>();

        while (board.inBounds(row, column) && (board.isEnemy(row, column, playerIdentifier) || board.getCharacterAt(row, column) == 'x')) {
            result.add(new Stone(row, column, board));

            if (board.hasTransition(row, column, deltaDirection)) {
                int[] dest = board.getTransitionDestination(row, column, deltaDirection);
                HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]), playerIdentifier, board);
                result.addAll(path);
                break;
            }

            row += deltaDirection[0];
            column += deltaDirection[1];
        }

        if (board.isPlayerAt(playerIdentifier, row, column)) {
            result.add(new Stone(row, column, board));
            return result;
        }

        return new HashSet<>();
    }


    public static Stone randomBomb(Board board) {
        Random random = new Random();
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
