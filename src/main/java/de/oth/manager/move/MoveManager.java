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

    /**
     * Flood fill algorithm for flipping stones.
     */
    public HashSet<BoardField> enclose(BoardField boardField, int player) {
        HashSet<BoardField> result = new HashSet<>();

        for (int direction = 0; direction < 8; direction++) {
            HashSet<BoardField> fields = find(boardField, player, direction);
            result.addAll(fields);
        }

        return result;
    }

    private HashSet<BoardField> find(BoardField position, int player, int direction) {
        HashSet<BoardField> result = new HashSet<>();
        BoardManager boardManager = Main.getBoardManager();

        BoardField neighbour = position.getNeighbour(direction);

        // Handle transitions at the starting position
        if (boardManager.hasTransition(position.getRow(), position.getColumn(), direction)) {
            if (neighbour.getDirectionPair(position) != null) {
                direction = neighbour.getDirectionPair(position).getInDir();
            }
        }

        // Check for jumps over enemy pieces
        while (neighbour != null && !neighbour.equals(position) && neighbour.isEnemyOf(player)) {
            result.add(neighbour);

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

        return result;
    }


    public void move(BoardField field, int player, Board board) {
        field.setCharacter((char) ('0' + player));

        HashSet<BoardField> toFlip = enclose(field, player);
        System.out.println(field + "=" +  toFlip);

        for (BoardField flip : toFlip) {
            int row = flip.getRow(), column = flip.getColumn();
            board.get(row, column).setCharacter((char) ('0' + player));

            // Remove position from previous owner of stone.
            //int previous_owner = Character.getNumericValue(flip.getCharacter());

        }

        //field.getType().run(board);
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
