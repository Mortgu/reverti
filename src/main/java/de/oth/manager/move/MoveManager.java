package de.oth.manager.move;

import de.oth.Main;
import de.oth.board.*;
import de.oth.networking.Move;
import de.oth.utils.BoardUtilities;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;

public class MoveManager {

    private final Board board;

    public MoveManager(Board board) {
        this.board = board;
    }

    public HashSet<Stone> calculateValidMoves(int player, HashSet<BoardField> positions) {
        HashSet<Stone> validMoves = new HashSet<>();
        BoardManager boardManager = Main.getBoardManager();
/*
        if (boardManager.getOverwriteStoneCount() >= 1) {
            for (int row = 0; row < map.length; row++) {
                for (int column = 0; column < map[0].length; column++) {
                    if (boardManager.getBoard().get(row, column).getCharacterType() == CharacterType.EXPANSION) {
                        Stone stone = new Stone(row, column, boardManager.getBoard());
                        stone.setNeedOverwriteStone(true);
                        validMoves.add(stone);
                    }

                    if (boardManager.getBoard().get(row, column).getCharacter() == 'x') {

                    }
                }
            }
        }*/

        for (BoardField field : positions) {
            if (field.getRow() == 20 && field.getColumn() == 15);

            System.out.print(field + "={");
            for (int direction = 0; direction < 8; direction++) {
                System.out.print(direction + "=[");
                BoardField next = field.getNeighbour(direction);
                //direction = next.getNeighbours().

                if (next != null && boardManager.hasTransition(field.getRow(), field.getColumn(), direction)) {
                    int[] dest = boardManager.getTransitionDestination(field.getRow(), field.getColumn(), direction);
                    next = field.getNeighbour2(dest[2]);
                    direction = dest[2];
                }

                while (next != null) {
                    System.out.print(next + ", ");

                    if (boardManager.hasTransition(next.getRow(), next.getColumn(), direction)) {
                        int[] dest = boardManager.getTransitionDestination(next.getRow(), next.getColumn(), direction);
                        next = next.getNeighbour2(dest[2]);
                        direction = dest[2];
                        continue;
                    }

                    next = next.getNeighbour(direction);
                }
                System.out.print("]");
            }
            System.out.print("}\n");
        }

        for (BoardField position : positions) {
            for (int i = 0; i < 8; i++) {
                int[] deltaDirection = BoardUtilities.directionToDelta(i);
                int row = position.getRow(), column = position.getColumn();

                if (row == 20 && column == 13) {
                    System.out.println(" ");
                }

                /*if (boardManager.hasTransition(row, column, deltaDirection)) {
                    int[] dest = boardManager.getTransitionDestination(row, column, deltaDirection);

                    HashSet<Stone> path = followTransition(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                            player, 0);
                    validMoves.addAll(path);

                    continue;
                }

                int next_row = row + deltaDirection[0];
                int next_column = column + deltaDirection[1];

                if (boardManager.isEnemy(next_row, next_column, player) && boardManager.inBounds(next_row, next_column)) {
                    if (boardManager.hasTransition(next_row, next_column, deltaDirection)) {
                        int[] dest = boardManager.getTransitionDestination(next_row, next_column, deltaDirection);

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
                }*/
            }
        }

        return validMoves;
    }

    private HashSet<Stone> followTransition(int row, int column, int[] deltaDirection, int playerIdentifier,
            int visitedStones) {
        HashSet<Stone> result = new HashSet<>();
/*
        while (boardManager.inBounds(row, column)
                && (boardManager.isEnemy(row, column, playerIdentifier) || boardManager.getCharacterAt(row, column) == 'x')) {
            if ((visitedStones > 0 || boardManager.getCharacterAt(row, column) == 'x') && boardManager.getOverwriteStoneCount() > 0) {
                Stone stone = new Stone(row, column, boardManager);
                stone.setNeedOverwriteStone(true);
                result.add(stone);
            }
            visitedStones++;

            if (boardManager.hasTransition(row, column, deltaDirection)) {
                int[] dest = boardManager.getTransitionDestination(row, column, deltaDirection);
                HashSet<Stone> path = followTransition(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                        playerIdentifier, visitedStones);
                result.addAll(path);
                break;
            }

            row += deltaDirection[0];
            column += deltaDirection[1];
        }

        if (new Stone(row, column, boardManager).settable() && visitedStones > 0) {
            result.add(new Stone(row, column, boardManager));
            return result;
        }

        if (boardManager.getOverwriteStoneCount() > 0 && boardManager.isPlayerAt(playerIdentifier, row, column)) {
            Stone stone = new Stone(row, column, boardManager);
            stone.setNeedOverwriteStone(true);
            result.add(stone);
        }
*/
        return result;
    }

    public HashSet<Stone> enclose(int row, int column, int playerIdentifier) {
        HashSet<Stone> result = new HashSet<>();
/*
        for (int i = 0; i < 8; i++) {
            int[] deltaDirection = BoardUtilities.directionToDelta(i);

            if (!boardManager.inBounds(row + deltaDirection[0], column + deltaDirection[1]))
            continue;

            if (boardManager.hasTransition(row, column, deltaDirection)) {
                int[] dest = boardManager.getTransitionDestination(row, column, deltaDirection);

                HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                        playerIdentifier);
                result.addAll(path);

                continue;
            }

            int next_row = row + deltaDirection[0];
            int next_column = column + deltaDirection[1];

            if ((boardManager.isEnemy(next_row, next_column, playerIdentifier)
                    || (boardManager.getCharacterAt(next_row, next_column) == 'x' && boardManager.getOverwriteStoneCount() > 0))
                    && boardManager.inBounds(next_row, next_column)) {
                if (boardManager.hasTransition(next_row, next_column, deltaDirection)) {
                    int[] dest = boardManager.getTransitionDestination(next_row, next_column, deltaDirection);

                    HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                            playerIdentifier);
                    result.addAll(path);
                    if (!path.isEmpty())
                        result.add(new Stone(next_row, next_column, boardManager));

                    continue;
                }

                // validMoves.add(new Stone(next_row, next_column, board));
                HashSet<Stone> traverse = encloseDirection(next_row, next_column, deltaDirection, playerIdentifier);
                result.addAll(traverse);
                if (!traverse.isEmpty())
                    result.add(new Stone(next_row, next_column, boardManager));
            }
        }
*/
        return result;
    }

    private HashSet<Stone> encloseDirection(int row, int column, int[] deltaDirection, int playerIdentifier) {
        HashSet<Stone> result = new HashSet<>();
/*
        while (boardManager.inBounds(row, column)
                && (boardManager.isEnemy(row, column, playerIdentifier) || boardManager.getCharacterAt(row, column) == 'x')) {
            result.add(new Stone(row, column, boardManager));

            if (boardManager.hasTransition(row, column, deltaDirection)) {
                int[] dest = boardManager.getTransitionDestination(row, column, deltaDirection);
                HashSet<Stone> path = encloseDirection(dest[0], dest[1], BoardUtilities.directionToDelta(dest[2]),
                        playerIdentifier);
                result.addAll(path);
                if (path.isEmpty()) return new HashSet<>();
                return result;
            }

            row += deltaDirection[0];
            column += deltaDirection[1];
        }

        if (boardManager.isPlayerAt(playerIdentifier, row, column)) {
            result.add(new Stone(row, column, boardManager));
            return result;
        }
*/
        return new HashSet<>();
    }

    public void move(Stone stone, int player, char[][] map) {
        map[stone.getRow()][stone.getColumn()] = (char) ('0' + player);

        HashSet<Stone> toFlip = enclose(stone.getRow(), stone.getColumn(), player);
        for (Stone flip : toFlip) {
            // Remove position from previous owner of stone.
            int previous_owner = Character.getNumericValue(flip.getCharacter());

            map[flip.getRow()][flip.getColumn()] = (char) ('0' + player);
        }

        stone.getType().run(board);
    }

    public void throwBomb(Move bombMove) {
      //  boardManager.setField(bombMove.getY(), bombMove.getX(), '-');
    }

    /**
     * 
     * @param depth
     * @param player
     * @return
     */
    public TreeResult minimax(int depth, int player) {
        System.out.println("----------------------------------");
        System.out.println("depth=" + depth + ", player=" + player);
    /*
        if (depth == 0) {
            int score = boardManager.calculateRating(player);
            return new TreeResult(null, score);
        }
    
        HashSet<Stone> validMoves = calculateValidMoves(player, boardManager, map);
        if (validMoves.isEmpty()) {
            // TODO: bewerten
            int score = boardManager.calculateRating(player);
            return new TreeResult(null, score);
        }

        System.out.println("Alle Validen Züge: " + validMoves);
    
        TreeResult bestResult = null;
    
        if (player == boardManager.getPlayerIdentifier()) {
            int maxEval = Integer.MIN_VALUE;
            for (Stone stone : validMoves) {
                char[][] newMap = Arrays.stream(map).map(char[]::clone).toArray(char[][]::new);
                move(stone, player, newMap);
                boardManager.printBoard(newMap);
    
                TreeResult eval = minimax(depth - 1, (player % boardManager.getPlayerCount()) + 1, newMap);
                int score = eval.getScore();
    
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
    
                TreeResult eval = minimax(depth - 1, (player % boardManager.getPlayerCount()) + 1, newMap);
                int score = eval.getScore();
    
                if (score < minEval || bestResult == null) {
                    minEval = score;
                    bestResult = new TreeResult(stone, score);
                }
            }
        }

        return bestResult != null ? bestResult : new TreeResult(null, 0);*/
        return null;
    }

    public Stone randomBomb() {
        Random random = new Random();
        Stone bomb = null;
      /*  int randomRow = random.nextInt(boardManager.getHeight());
        int randomCol = random.nextInt(boardManager.getWidth());
        System.out.println("calculating initial random bomb value");
        while (boardManager.getField(randomRow, randomCol) == '-') {
            System.out.println("trying to throw bomb on wall! Recalculating...");
            randomRow = random.nextInt(boardManager.getHeight());
            randomCol = random.nextInt(boardManager.getWidth());
        }
        bomb = new Stone(randomRow, randomCol, boardManager);*/
        return bomb;
    }
}
