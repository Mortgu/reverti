package de.oth.manager.move;

import de.oth.Main;
import de.oth.board.*;
import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;
import de.oth.board.utils.DirectionPair;
import de.oth.board.utils.MoveField;
import de.oth.utils.BoardUtilities;

import java.util.*;

public class MoveManager {

    private final Board board;

    public MoveManager(Board board) {
        this.board = board;
    }

    public Set<MoveField> calculateMoves(int player, Set<BoardField> positions) {
        Set<MoveField> moves = new HashSet<>();
        BoardManager boardManager = Main.getBoardManager();
        Board board = boardManager.getBoard();

        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                BoardField field = board.get(row, col);
                if (field.getCharacterType().isFieldState(FieldState.FREE) && isValidMove(field, player)) {
                    moves.add(new MoveField(field));
                }
            }
        }

        // Expansion Stones hinzufügen, wenn Overrides verfügbar
        if (boardManager.getOverrideStoneCount() > 0) {
            for (BoardField exp : boardManager.getPlayerPosition(9)) {
                moves.add(new MoveField(exp, true));
            }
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
    private HashSet<MoveField> calculate(BoardField position, int player, int direction) {
        HashSet<MoveField> result = new HashSet<>();
        BoardManager boardManager = Main.getBoardManager();

        BoardField neighbour = position.getNeighbour(direction);

        // Handle transitions at the starting position
        if (boardManager.hasTransition(position.getRow(), position.getColumn(), direction)) {
            int[] dest = boardManager.getTransitionDestination(position.getRow(), position.getColumn(), direction);
            BoardField target = board.get(dest[0], dest[1]);
            if (target != null && neighbour.getDirectionPair(position) != null) {
                DirectionPair directionPair = neighbour.getDirectionPair(position);

                int output = directionPair.getOutDir();
                int input = directionPair.getInDir();

                direction = BoardUtilities.invertDirection(output);

                // TODO:
            }
        }

        boolean enclosedEnemy = false;

        /*while (neighbour != null && !neighbour.equals(position) && ((boardManager.getOverrideStoneCount() > 0 && neighbour.isCharacterType(CharacterType.PLAYER) ||
                (boardManager.getOverrideStoneCount() <= 0 && neighbour.isEnemyOf(player))))) {

        }*/

        // Check for jumps over enemy pieces
        while (neighbour != null && !neighbour.equals(position) && neighbour.isCharacterType(CharacterType.PLAYER)) {
            if (enclosedEnemy && boardManager.getOverrideStoneCount() > 0) {
                result.add(new MoveField(neighbour, true));
            }

            if (neighbour.isEnemyOf(player))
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

        while (neighbour != null && boardManager.getOverrideStoneCount() > 0 && neighbour.isCharacterType(CharacterType.PLAYER)) {
            if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                int[] dest = boardManager.getTransitionDestination(neighbour.getRow(), neighbour.getColumn(), direction);
                BoardField target = board.get(dest[0], dest[1]);
                if (target != null && neighbour.getDirectionPair(target) != null) {
                    direction = neighbour.getDirectionPair(target).getInDir();
                    neighbour = neighbour.getNeighbour(neighbour.getDirectionPair(target).getOutDir());
                    continue;
                }
            }

            if (neighbour.isEnemyOf(player))
                enclosedEnemy = true;

            System.out.println("");
            neighbour = neighbour.getNeighbour(direction);
        }

        if (neighbour != null && boardManager.getOverrideStoneCount() > 0 && neighbour.isCharacterType(CharacterType.PLAYER) && enclosedEnemy) {
            int id = Character.getNumericValue(neighbour.getCharacter());
            if (player == id) {
                result.add(new MoveField(neighbour, true));
            }
        }

        // Check for a valid move (free field after jumping enemies)
        if (neighbour != null && neighbour.getCharacterType().isFieldState(FieldState.FREE) && enclosedEnemy) {
            if (boardManager.getOverrideStoneCount() > 0)
                result.add(new MoveField(neighbour, true));
            else result.add(new MoveField(neighbour));
        }

        return result;
    }

    public List<BoardField> getFlippableFields(BoardField start, int player, int direction) {
        List<BoardField> flips = new ArrayList<>();
        BoardManager boardManager = Main.getBoardManager();

        BoardField current = start.getNeighbour(direction);

        while (current != null && current.isEnemyOf(player)) {
            flips.add(current);

            // Übergang prüfen
            if (boardManager.hasTransition(current.getRow(), current.getColumn(), direction)) {
                int[] dest = boardManager.getTransitionDestination(current.getRow(), current.getColumn(), direction);
                BoardField target = board.get(dest[0], dest[1]);
                if (target != null && current.getDirectionPair(target) != null) {
                    direction = current.getDirectionPair(target).getInDir();
                    current = current.getNeighbour(current.getDirectionPair(target).getOutDir());
                    continue;
                }
            }

            current = current.getNeighbour(direction);
        }

        if (current != null && !flips.isEmpty()) {
            int owner = Character.getNumericValue(current.getCharacter());
            if (owner == player) {
                return flips;
            }
        }

        return Collections.emptyList(); // kein gültiger Flip möglich
    }

    public boolean isValidMove(BoardField field, int player) {
        if (field == null || field.isAFieldOfAPlayer()) return false;

        for (int dir = 0; dir < 8; dir++) {
            if (!getFlippableFields(field, player, dir).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Flood fill algorithm for flipping stones.
     */
    public HashSet<BoardField> enclose(BoardField boardField, int player) {
        HashSet<BoardField> result = new HashSet<>();
        if (boardField == null) {
            System.err.println("Error: boardField in enclose() is null!");
            return result;
        }

        for (int direction = 0; direction < 8; direction++) {
            Set<BoardField> fields = find(boardField, player, direction);
            result.addAll(fields);
        }

        return result;
    }


    private HashSet<BoardField> find2(BoardField position, int player, int direction) {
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


    private Set<BoardField> find(BoardField position, int player, int direction) {
        Set<BoardField> enclosedFields = new HashSet<>();
        BoardManager boardManager = Main.getBoardManager();

        int rows = board.getHeight();
        int columns = board.getWidth();

        BoardField current = position, next = null;

        // Handle transitions at the starting position
        if (current != null && boardManager.hasTransition(current.getRow(), current.getColumn(), direction)) {
            // Get the transition destination
            int[] dest = boardManager.getTransitionDestination(current.getRow(), current.getColumn(), direction);
            if (dest != null) {
                int newRow = dest[0];
                int newCol = dest[1];
                BoardField target = board.get(dest[0], dest[1]);
                if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < columns) {
                    direction = current.getDirectionPair(target).getInDir();
                    next = current.getNeighbour(current.getDirectionPair(target).getOutDir()); // Use board here
                }
            }
        } else {
            next = current.getNeighbour(direction);
        }
        Set<BoardField> visited = new HashSet<>();
        // Check for jumps over enemy pieces
        while (next != null && !next.equals(position) && next.isEnemyOf(player)) {

            if (!visited.add(next)) {
                break;
            }

            enclosedFields.add(next);

            // Check for transitions.
            if (boardManager.hasTransition(next.getRow(), next.getColumn(), direction)) {
                int[] dest = boardManager.getTransitionDestination(next.getRow(), next.getColumn(), direction);
                if (dest != null) {
                    int newRow = dest[0];
                    int newCol = dest[1];
                    BoardField target = board.get(dest[0], dest[1]);
                    if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < columns) {
                        direction = next.getDirectionPair(target).getInDir();
                        next = next.getNeighbour(next.getDirectionPair(target).getOutDir());
                    }
                    else {
                        next = null; //stop the loop, since we are out of bounds
                    }
                }
                else{
                    next = null; //stop the loop, since we do not have a valid destination
                }
            }
            else {
                next = next.getNeighbour(direction);
            }
        }

        // The enclosing piece must belong to the player
        if (next != null && next.isFieldOfPlayer(player)) {
            return enclosedFields;
        }
        else{
            return new HashSet<>();
        }
    }

    private boolean needOverrideStoneToPlace(MoveField moveField) {
        if (moveField.isNeedOverrideStone()) return true;
        if (moveField.getBoardField().isCharacterType(CharacterType.PLAYER))
            return true;
        return false;
    }

    public void move(MoveField moveField, int player, Board board) {
        BoardManager boardManager = Main.getBoardManager();

        if (needOverrideStoneToPlace(moveField))
            boardManager.decreaseOverrideStoneCount();

        // 1. Spielstein des Spielers an position setzten
        // 2. Position in PlayerPositions hinzufügen und gegebenenfalls bei anderem spieler löschen
        // 3. Steine umdrehen und dabei die Positionen im PlayerPositions updaten
        // 4. Code für besondere Felder ausführen.

        // Get BoardField from MoveField
        BoardField field = board.get(moveField.getBoardField().getRow(), moveField.getBoardField().getColumn());
        CharacterType characterType = field.getCharacterType();

        field.setCharacter((char) ('0' + player));
        boardManager.getPlayerPosition(player).add(field);

        HashSet<BoardField> toFlip = enclose(field, player);

        System.out.println(field + "=" +  toFlip);

        for (BoardField flip : toFlip) {
            int row = flip.getRow(), column = flip.getColumn();

            // Remove position from previous owner of stone.
            if (Character.isDigit(flip.getCharacter())) {
                int previousPlayer = Character.getNumericValue(flip.getCharacter());
                if (previousPlayer > 0 && previousPlayer < 9 && previousPlayer != player)
                    boardManager.removePlayerPosition(previousPlayer, flip);
            }
            board.get(row, column).setCharacter((char) ('0' + player));
            boardManager.addPlayerPosition(player, flip);
        }

        // Decreases the override stone if a stone is placed on one
        if (moveField.isNeedOverrideStone()) boardManager.decreaseOverrideStoneCount();

        characterType.run(board);
    }

    public void throwBomb(BoardField bombField) {
        bombField.setCharacter('-');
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

    public BoardField getRandomBombPosition() {
        BoardManager boardManager = Main.getBoardManager();

        Random random = new Random();

        int randomRow = random.nextInt(boardManager.getHeight());
        int randomColumn = random.nextInt(boardManager.getWidth());

        while (boardManager.getBoard().get(randomRow, randomColumn).isCharacterType(CharacterType.WALL)) {
            randomRow = random.nextInt(boardManager.getHeight());
            randomColumn = random.nextInt(boardManager.getWidth());
        }

        return this.board.get(randomRow, randomColumn);
    }
}
