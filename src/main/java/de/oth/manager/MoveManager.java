package de.oth.manager;

import de.oth.board.Board;
import de.oth.board.Field;
import de.oth.board.Stone;
import de.oth.networking.Move;
import de.oth.utils.BoardUtilities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class MoveManager {

    Board board;

    public MoveManager(Board board) {
        this.board = board;
    }

    public void move(Stone stone, int player, char[][] map) {
        map[stone.getRow()][stone.getColumn()] = (char) ('0' + player);

        HashSet<Stone> toFlip = enclose(stone.getRow(), stone.getColumn(), player);
        for (Stone flip : toFlip) {
            map[flip.getRow()][flip.getColumn()] = (char) ('0' + player);
        }

        stone.getType().run(board);
    }

    public HashSet<Stone> calculateValidMoves(int player, Board board, char[][] map) {
        HashSet<Stone> validMoves = new HashSet<>();
        HashSet<Stone> positions = BoardUtilities.getPlayerPositions(player, board.getMap());

        if (board.getOverwriteStoneCount() >= 1) {
            for (int row = 0; row < map.length; row++) {
                for (int column = 0; column < map[0].length; column++) {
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

                    HashSet<Stone> path = followTransition(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                            player, 0);
                    validMoves.addAll(path);

                    continue;
                }

                int next_row = row + deltaDirection[0];
                int next_column = column + deltaDirection[1];

                if (board.isEnemy(next_row, next_column, player) && board.inBounds(next_row, next_column)) {
                    if (board.hasTransition(next_row, next_column, deltaDirection)) {
                        int[] dest = board.getTransitionDestination(next_row, next_column, deltaDirection);

                        HashSet<Stone> path = followTransition(dest[0], dest[1],
                                BoardUtilities.directionToDelta(dest[2]), player, 1);
                        validMoves.addAll(path);

                        continue;
                    }

                    // validMoves.add(new Stone(next_row, next_column, board));
                    HashSet<Stone> traverse = followTransition(next_row, next_column, deltaDirection, player, 0);
                    validMoves.addAll(traverse);

                    next_row += deltaDirection[0];
                    next_column += deltaDirection[1];
                }
            }
        }

        return validMoves;
    }

    private HashSet<Stone> followTransition(int row, int column, int[] deltaDirection, int playerIdentifier,
            int visitedStones) {
        HashSet<Stone> result = new HashSet<>();

        while (board.inBounds(row, column)
                && (board.isEnemy(row, column, playerIdentifier) || board.getCharacterAt(row, column) == 'x')) {
            if ((visitedStones > 0 || board.getCharacterAt(row, column) == 'x') && board.getOverwriteStoneCount() > 0) {
                Stone stone = new Stone(row, column, board);
                stone.setNeedOverwriteStone(true);
                result.add(stone);
            }
            visitedStones++;

            if (board.hasTransition(row, column, deltaDirection)) {
                int[] dest = board.getTransitionDestination(row, column, deltaDirection);
                HashSet<Stone> path = followTransition(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                        playerIdentifier, visitedStones);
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
            Stone stone = new Stone(row, column, board);
            stone.setNeedOverwriteStone(true);
            result.add(stone);
        }

        return result;
    }

    public HashSet<Stone> enclose(int row, int column, int playerIdentifier) {
        HashSet<Stone> result = new HashSet<>();

        for (int i = 0; i < 8; i++) {
            int[] deltaDirection = BoardUtilities.directionToDelta(i);

            if (!board.inBounds(row + deltaDirection[0], column + deltaDirection[1]))
            continue;

            if (board.hasTransition(row, column, deltaDirection)) {
                int[] dest = board.getTransitionDestination(row, column, deltaDirection);

                HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                        playerIdentifier);
                result.addAll(path);

                continue;
            }

            int next_row = row + deltaDirection[0];
            int next_column = column + deltaDirection[1];

            if ((board.isEnemy(next_row, next_column, playerIdentifier)
                    || (board.getCharacterAt(next_row, next_column) == 'x' && board.getOverwriteStoneCount() > 0))
                    && board.inBounds(next_row, next_column)) {
                if (board.hasTransition(next_row, next_column, deltaDirection)) {
                    int[] dest = board.getTransitionDestination(next_row, next_column, deltaDirection);

                    HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                            playerIdentifier);
                    result.addAll(path);
                    if (!path.isEmpty())
                        result.add(new Stone(next_row, next_column, board));

                    continue;
                }

                // validMoves.add(new Stone(next_row, next_column, board));
                HashSet<Stone> traverse = encloseDirection(next_row, next_column, deltaDirection, playerIdentifier);
                result.addAll(traverse);
                if (!traverse.isEmpty())
                    result.add(new Stone(next_row, next_column, board));
            }
        }

        return result;
    }

    private HashSet<Stone> encloseDirection(int row, int column, int[] deltaDirection, int playerIdentifier) {
        HashSet<Stone> result = new HashSet<>();

        while (board.inBounds(row, column)
                && (board.isEnemy(row, column, playerIdentifier) || board.getCharacterAt(row, column) == 'x')) {
            result.add(new Stone(row, column, board));

            if (board.hasTransition(row, column, deltaDirection)) {
                int[] dest = board.getTransitionDestination(row, column, deltaDirection);
                HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                        playerIdentifier);
                result.addAll(path);
                if (path.isEmpty()) return new HashSet<>();
                return result;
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

    public void throwBomb(Move bombMove) {
        board.setField(bombMove.getY(), bombMove.getX(), '-');
    }

    // private void paint(HashSet<Stone> stones, int playerID) {
    // stones.forEach(stone -> {
    // board.setField(stone.getRow(), stone.getColumn(), playerID);
    // });
    // }



    /**
     * 
     * @param depth
     * @param player
     * @return
     */
    public ArrayList<TreeResult> minimax(int depth, int player, char[][] map) {
        System.out.println("----------------------------------");
        System.out.println("depth=" + depth + ", player=" + player);
    
        if (depth == 0) {
            ArrayList<TreeResult> result = new ArrayList<>();
            int score = board.calculateRating(player);
            TreeResult subResult = new TreeResult(null, score);
            result.add(subResult);
            return result;
        }
    
        HashSet<Stone> validMoves = calculateValidMoves(player, board, map);
        System.out.println("Alle Validen Züge: " + validMoves);
    
        TreeResult bestResult = null;
    
        if (player == board.getPlayerIdentifier()) {
            int maxEval = Integer.MIN_VALUE;
            for (Stone stone : validMoves) {
                char[][] newMap = Arrays.stream(map).map(char[]::clone).toArray(char[][]::new);
                move(stone, player, newMap);
                board.printBoard(newMap);
    
                List<TreeResult> eval = minimax(depth - 1, (player % board.getPlayerCount()) + 1, newMap);
                TreeResult result = eval.getLast();
                int score = result.getScore();
    
                if (score > maxEval || bestResult == null) {
                    maxEval = score;
                    bestResult = new TreeResult(stone, score);
                }
            }
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Stone stone : validMoves) {
                char[][] newMap = Arrays.stream(map).map(char[]::clone).toArray(char[][]::new);
                move(stone, player, newMap);
    
                List<TreeResult> eval = minimax(depth - 1, (player % board.getPlayerCount()) + 1, newMap);
                TreeResult result = eval.getLast();
                int score = result.getScore();
    
                if (score < minEval || bestResult == null) {
                    minEval = score;
                    bestResult = new TreeResult(stone, score);
                }
            }
        }
    
        ArrayList<TreeResult> result = new ArrayList<>();
        result.add(bestResult != null ? bestResult : new TreeResult(null, 0)); // Fallback if no moves
        return result;
    }

    public Stone randomBomb() {
        Random random = new Random();
        Stone bomb = null;
        int randomRow = random.nextInt(board.getHeight());
        int randomCol = random.nextInt(board.getWidth());
        System.out.println("calculating initial random bomb value");
        while (board.getField(randomRow, randomCol) == '-') {
            System.out.println("trying to throw bomb on wall! Recalculating...");
            randomRow = random.nextInt(board.getHeight());
            randomCol = random.nextInt(board.getWidth());
        }
        bomb = new Stone(randomRow, randomCol, board);
        return bomb;
    }
}
