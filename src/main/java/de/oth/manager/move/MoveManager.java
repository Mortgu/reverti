package de.oth.manager.move;

import de.oth.Main;
import de.oth.board.*;
import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;
import de.oth.networking.Move;
import de.oth.utils.BoardUtilities;

import java.util.HashSet;
import java.util.Random;

public class MoveManager {

    private final Board board;

    public MoveManager(Board board) {
        this.board = board;
    }

    public HashSet<BoardField> calculateMoves(int player, HashSet<BoardField> positions) {
        HashSet<BoardField> moves = new HashSet<>();
        BoardManager boardManager = Main.getBoardManager();

        for (BoardField boardField : positions) {
            if (boardField.getRow() == 9 && boardField.getColumn() == 11) {
                System.out.println(" ");
            }
            // if (boardManager.getOverwriteStoneCount() > 0) { }
            for (int direction = 0; direction < 8; direction++) {
                HashSet<BoardField> res = calculate(boardField, player, direction);
                moves.addAll(res);
            }
        }

        // Add all expansion stone positions to moves list.
        if (boardManager.getOverwriteStoneCount() > 0) {
            moves.addAll(boardManager.getPlayerPosition(9));
        }

        return moves;
    }

    /**
     *
     * @param position = A BoardField Object with coordinates to one of our stones
     * @param player
     * @param direction
     * @return
     */
    private HashSet<BoardField> calculate(BoardField position, int player, int direction) {
        HashSet<BoardField> result = new HashSet<>();
        BoardManager boardManager = Main.getBoardManager();

        BoardField neighbour = position.getNeighbour(direction);



        // Handle transitions at the starting position
        if (boardManager.hasTransition(position.getRow(), position.getColumn(), direction)) {
            if (neighbour.getDirectionPair(position) != null) {
                direction = neighbour.getDirectionPair(position).getInDir();
            }
        }

        boolean enclosedEnemy = false;

        // Check for jumps over enemy pieces
        while (neighbour != null && !neighbour.equals(position) && neighbour.isEnemyOf(player)) {
            if (enclosedEnemy && boardManager.getOverwriteStoneCount() > 0) {
                result.add(neighbour);
            }

            enclosedEnemy = true;

            if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                int[] dest = boardManager.getTransitionDestination(neighbour.getRow(), neighbour.getColumn(), direction);
                BoardField target = board.get(dest[0], dest[1]);
                if (target != null && neighbour.getDirectionPair(target) != null) {
                    direction = neighbour.getDirectionPair(target).getInDir();
                    neighbour = neighbour.getNeighbour(neighbour.getDirectionPair(target).getOutDir());
                    continue;
                }
            }

            // Goto next neighbour in direction
            neighbour = neighbour.getNeighbour(direction);
        }

        if (neighbour != null && boardManager.getOverwriteStoneCount() > 0 && neighbour.isCharacterType(CharacterType.PLAYER) && enclosedEnemy) {
            int id = Character.getNumericValue(neighbour.getCharacter());
            if (player == id) {
                result.add(neighbour);
            }
        }

        // Check for a valid move (free field after jumping enemies)
        if (neighbour != null && neighbour.getCharacterType().isFieldState(FieldState.FREE) && enclosedEnemy) {
            result.add(neighbour);
        }

        return result;
    }

    public HashSet<Stone> calculateValidMoves(int player, HashSet<BoardField> positions) {
        HashSet<Stone> validMoves = new HashSet<>();
        BoardManager boardManager = Main.getBoardManager();

        for (BoardField field : positions) {
            for (int direction = 0; direction < 8; direction++) {
                BoardField next = field.getNeighbour(direction);

                if (boardManager.hasTransition(field.getRow(), field.getColumn(), direction)) {
                    if (next.getDirectionPair(field) != null) {
                        direction = next.getDirectionPair(field).getInDir();
                    }
                }

                while (next != null) {
                    if (boardManager.hasTransition(next.getRow(), next.getColumn(), direction)) {
                        int[] dest = boardManager.getTransitionDestination(next.getRow(), next.getColumn(), direction);
                        BoardField target = board.get(dest[0], dest[1]);
                        if (next.getDirectionPair(target) != null) {
                            direction = next.getDirectionPair(target).getInDir();
                            next = next.getNeighbour(next.getDirectionPair(target).getOutDir());
                            continue;
                        }
                    }

                    next = next.getNeighbour(direction);
                }
            }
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
