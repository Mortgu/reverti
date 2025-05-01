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
    private final BoardManager boardManager;

    public MoveManager(Board board, BoardManager boardManager) {
        this.board = board;
        this.boardManager = boardManager;
    }

    public HashSet<MoveField> calculateMoves(int player, HashSet<BoardField> positions) {
        HashSet<MoveField> moves = new HashSet<>();
        System.out.println(player);

        boolean hasOverrideStones = board.getOverrideStoneCount() > 0;

        for (BoardField position : positions) {
            for (int direction = 0; direction < 8; direction++) {
                HashSet<MoveField> res = calculate(position, player, direction);
                moves.addAll(res);
            }
        }

        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                BoardField field = board.get(row, col);

                if (row == 1 && col == 1) {
                    System.out.println(" ");
                }
                if (isValidMove(field, player)) {
                    // Normale freie Felder
                    if (field.getCharacterType().isFieldState(FieldState.FREE)) {
                        moves.add(new MoveField(field));
                    }
                    // OverrideStone-Züge auf Gegnerfelder
                    else if (hasOverrideStones && field.isAFieldOfAPlayer()) {
                        moves.add(new MoveField(field, true)); // true = benötigt OverrideStone
                    }
                }
            }
        }

        // Füge spezielle OverrideStone-Felder hinzu (z. B. CharacterType 9)
        if (hasOverrideStones) {
            for (BoardField exp : board.getPositionsOf(9)) {
                if (isValidMove(exp, player)) { // Optional: Prüfe, ob das Feld gültig ist
                    moves.add(new MoveField(exp, true));
                }
            }
        }

        return moves;
    }

    public HashSet<MoveField> calculate(BoardField start, int player, int direction) {
        HashSet<MoveField> flips = new HashSet<>();

        BoardField current = start.getNeighbour(direction);

        if (boardManager.hasTransition(start.getRow(), start.getColumn(), direction)) {
            int[] dest = boardManager.getTransitionDestination(start.getRow(), start.getColumn(), direction);
            BoardField target = board.get(dest[0], dest[1]);
            if (target != null && start.getDirectionPair(target) != null) {
                direction = start.getDirectionPair(target).getInDir();
                current = start.getNeighbour(start.getDirectionPair(target).getOutDir());
            }
        }


        while (current != null && current.isEnemyOf(player)) {
            flips.add(new MoveField(current));

            DirectionPair directionPair = current.getNeighbour(BoardUtilities.invertDirection(direction)).getDirectionPair(current);
            if (directionPair != null)
                direction = current.getDirectionPair(current).getOutDir();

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

        return new HashSet<>();
    }

    private boolean isValidMove(BoardField field, int player) {
        System.out.println(field);

        if (field == null) return false;

        boolean hasOverrideStones = board.getOverrideStoneCount() > 0;

        // Fall 1: OverrideStone-Zug auf Gegnerfeld (nur gültig, wenn Flips möglich sind)
        if (hasOverrideStones && field.isAFieldOfAPlayer() && !field.isFieldOfPlayer(player)) {
            for (int dir = 0; dir < 8; dir++) {
                System.out.println(dir);
                if (!calculate(field, player, dir).isEmpty()) {
                    return true; // Mindestens ein Flip möglich → OverrideStone-Zug erlaubt
                }
            }
            return false; // Keine Flips → Ungültig
        }


        // Fall 2: Normaler Zug (nur auf freien Feldern und nur wenn Flips möglich sind)
        if (field.getCharacterType().isFieldState(FieldState.FREE)) {
            for (int dir = 0; dir < 8; dir++) {
                if (!calculate(field, player, dir).isEmpty()) {
                    return true; // Mindestens ein Flip möglich → Zug erlaubt
                }
            }
        }

        return false; // Weder freies Feld noch gültiger OverrideStone-Zug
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


    private Set<BoardField> find(BoardField position, int player, int direction) {
        Set<BoardField> enclosedFields = new HashSet<>();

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
                    } else {
                        next = null; //stop the loop, since we are out of bounds
                    }
                } else {
                    next = null; //stop the loop, since we do not have a valid destination
                }
            } else {
                next = next.getNeighbour(direction);
            }
        }

        // The enclosing piece must belong to the player
        if (next != null && next.isFieldOfPlayer(player)) {
            return enclosedFields;
        } else {
            return new HashSet<>();
        }
    }

    private boolean needOverrideStoneToPlace(MoveField moveField, int player) {
        return moveField.isNeedOverrideStone() ||
                (moveField.getBoardField().isAFieldOfAPlayer() && !moveField.getBoardField().isFieldOfPlayer(player));
    }

    public void move(MoveField moveField, int player, Board board) {
        if (needOverrideStoneToPlace(moveField, player))
            board.decreaseOverrideStoneCount();

        // 1. Spielstein des Spielers an position setzten
        // 2. Position in PlayerPositions hinzufügen und gegebenenfalls bei anderem spieler löschen
        // 3. Steine umdrehen und dabei die Positionen im PlayerPositions updaten
        // 4. Code für besondere Felder ausführen.

        // Get BoardField from MoveField
        BoardField field = board.get(moveField.getBoardField().getRow(), moveField.getBoardField().getColumn());
        CharacterType characterType = field.getCharacterType();

        field.setCharacter((char) ('0' + player));
        board.addPlayerPosition(player, field);

        HashSet<BoardField> toFlip = enclose(field, player);

        //System.out.println(field + "=" +  toFlip);

        for (BoardField flip : toFlip) {
            int row = flip.getRow(), column = flip.getColumn();

            // Remove position from previous owner of stone.
            if (Character.isDigit(flip.getCharacter())) {
                int previousPlayer = Character.getNumericValue(flip.getCharacter());
                if (previousPlayer > 0 && previousPlayer < 9 && previousPlayer != player)
                    board.removePlayerPosition(previousPlayer, flip);
            }
            board.get(row, column).setCharacter((char) ('0' + player));
            board.addPlayerPosition(player, flip);
        }

        // Decreases the override stone if a stone is placed on one
        if (moveField.isNeedOverrideStone()) board.decreaseOverrideStoneCount();

        //characterType.run(board);
    }

    public void throwBomb(BoardField bombField) {
        bombField.setCharacter('-');
    }

    /**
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
        Random random = new Random();

        int randomRow = random.nextInt(board.getHeight());
        int randomColumn = random.nextInt(board.getWidth());

        while (board.get(randomRow, randomColumn).isCharacterType(CharacterType.WALL)) {
            randomRow = random.nextInt(board.getHeight());
            randomColumn = random.nextInt(board.getWidth());
        }

        return board.get(randomRow, randomColumn);
    }

    public Board getBoard() {
        return board;
    }
}
