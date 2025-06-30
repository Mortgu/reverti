package de.oth.move;

import de.oth.board.*;
import de.oth.board.types.FieldType;
import de.oth.board.types.FieldState;
import de.oth.board.triggers.FieldTrigger;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.game.community.Community;
import de.oth.game.community.CommunityAnalyzer;
import de.oth.game.community.CommunitySnapshot;

import java.util.logging.Logger;

import java.util.*;

/**
 * The 'MoveHandler' class manages player moves on the game board. It provides
 * methods to calculate valid moves,
 * execute moves, undo moves, and perform minimax calculations for AI
 * decision-making.
 */
public class MoveHandler {

    private final Logger logger = Logger.getLogger("Bob");

    private final Board board;

    private Stack<MoveSnapshot> undoStack = new Stack<>();
    private final Stack<CommunitySnapshot> moveStack = new Stack<>();

    /**
     * Constructs a 'MoveHandler' with the given '{@link de.oth.board.Board
     * Board}'.
     *
     * @param board the '{@link de.oth.board.Board Board}'
     *              instance managing the game board
     */
    public MoveHandler(Board board) {
        this.board = board;
    }

    /**
     * Copy constructor for 'MoveHandler'.
     *
     * @param moveHandler the 'MoveHandler' instance to copy
     */
    public MoveHandler(MoveHandler moveHandler) {
        this.board = new Board(moveHandler.getBoard());
        this.undoStack = new Stack<>();
        moveHandler.undoStack.forEach(snapshot -> this.undoStack.push(
                new MoveSnapshot(snapshot)));
    }

    /**
     * Calculates all valid moves for a player based on their current positions.
     *
     * @param player the player object reference
     * @return a set of valid '{@link de.oth.board.BoardField BoardField}' moves
     *         <p>
     *         TODO: Als Argument reicht das Objekt des Spielers. Aus diesem lassen
     *         sich Positionen und id herauslesen!
     */
    public List<BoardField> getMoves(Player player, long startTime, long timeLimit) {
        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : player.getPositions()) {
            if (timeLimit > 0 && (System.currentTimeMillis() - startTime) > timeLimit) {
                logger.info("(getMoves()): Time limit exceeded!");
                return new ArrayList<>(moves);
            }

            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = entry.getValue();

                if (board.hasTransition(position, direction)) {
                    direction = directionPair.getInDir();
                }

                int count = 0;
                while (neighbour != null && neighbour.isEnemyOf(player) && !neighbour.equals(position)) {
                    BoardField nextNeighbour = neighbour.getNeighbour(direction);

                    if (board.hasTransition(neighbour, direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction, nextNeighbour);
                        neighbour = nextNeighbour;
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    neighbour = nextNeighbour;
                }

                if (neighbour != null && neighbour.equals(position)) {
                    continue;
                }

                if (neighbour != null && count > 0 && neighbour.isFieldState(FieldState.FREE)) {
                    neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                    neighbour.setDynamicScore(20 * count);
                    moves.add(neighbour);
                }
            }
        }

        if (moves.size() <= 2 && player.hasOverrideStones()) {
            return getOverrideMoves(player, startTime, timeLimit);
        }

        return new ArrayList<>(moves);
    }


    public BoardField getSingleMove(Player player, long startTime, long timeLimit) {
        BoardField move = null;

        for (BoardField position : player.getPositions()) {
            if (move != null && timeLimit > 0 && (System.currentTimeMillis() - startTime) > timeLimit) {
                logger.info("(getSingleMove()): Time limit exceeded!");
                return move;
            }

            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = entry.getValue();

                if (board.hasTransition(position, direction)) {
                    direction = directionPair.getInDir();
                }

                int count = 0;
                while (neighbour != null && neighbour.isEnemyOf(player) && !neighbour.equals(position)) {
                    BoardField nextNeighbour = neighbour.getNeighbour(direction);

                    if (board.hasTransition(neighbour, direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction, nextNeighbour);
                        neighbour = nextNeighbour;
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    neighbour = nextNeighbour;
                }

                if (neighbour != null && neighbour.equals(position)) {
                    continue;
                }

                if (neighbour != null && count > 0 && neighbour.isFieldState(FieldState.FREE)) {
                    neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                    neighbour.setDynamicScore(20 * count);
                    move = neighbour;
                    break;
                }
            }
        }

        if (move == null && player.hasOverrideStones()) {
            return getSingleOverrideMove(player, startTime, timeLimit);
        }

        return move;
    }

    /**
     * Diese Funktion soll nur alle validen Überschreibstein Züge berechnen. Evt.
     * auch nur einen Zug pro Richtung?
     */
    public List<BoardField> getOverrideMoves(Player player, long startTime, long timeLimit) {
        if (!player.hasOverrideStones())
            return new ArrayList<>();

        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : player.getPositions()) {
            if (timeLimit > 0 && (System.currentTimeMillis() - startTime) > timeLimit) {
                logger.info("(getOverrideMoves()): Time limit exceeded!");
                return new ArrayList<>(moves);
            }

            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                BoardField neighbour = entry.getValue();

                if (neighbour.isFieldType(FieldType.WALL) ||
                        neighbour.isFieldType(FieldType.EMPTY) || !neighbour.isEnemyOf(player))
                    continue;

                int direction = directionPair.getOutDir();

                if (board.hasTransition(position.getRow(), position.getColumn(), directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 1;

                BoardField nextNeighbour;
                while ((nextNeighbour = neighbour.getNeighbour(direction)) != null && nextNeighbour.isEnemyOf(player)
                        && !nextNeighbour.equals(position)
                        && !nextNeighbour.equals(neighbour)) {
                    // -> Um ALLE validen überschreib positionen zu bekommen
                    // moves.add(nextNeighbour);

                    if (board.hasTransition(neighbour, direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                neighbour.getNeighbour(direction));
                        neighbour = nextNeighbour;

                        if (dirPair != null)
                            direction = dirPair.getInDir();

                        count++;
                        continue;
                    }

                    count++;
                    neighbour = nextNeighbour;
                }

                if (nextNeighbour != null && player.getPositions().contains(nextNeighbour)
                        && !nextNeighbour.equals(position)) {
                    nextNeighbour.setCapturedStonesCount(nextNeighbour.getCapturedStonesCount() + count + 1);
                    nextNeighbour.setDynamicScore(20 * count + 1);
                    moves.add(nextNeighbour);
                    continue;
                }

                if (count <= 1)
                    continue;

                neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                neighbour.setDynamicScore(20 * count);
                moves.add(neighbour);
            }
        }

        // Expansion stones als valide positionen hinzufügen
        moves.addAll(board.getPositionsOf(9));

        return new ArrayList<>(moves);
    }

    public BoardField getSingleOverrideMove(Player player, long startTime, long timeLimit) {
        BoardField move = null;

        for (BoardField position : player.getPositions()) {
            if (move != null && timeLimit > 0 && (System.currentTimeMillis() - startTime) > timeLimit) {
                logger.info("(getOverrideMoves()): Time limit exceeded!");
                return move;
            }

            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                BoardField neighbour = entry.getValue();

                if (neighbour.isFieldType(FieldType.WALL) ||
                        neighbour.isFieldType(FieldType.EMPTY) || !neighbour.isEnemyOf(player))
                    continue;

                int direction = directionPair.getOutDir();

                if (board.hasTransition(position.getRow(), position.getColumn(), directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 1;

                BoardField nextNeighbour;
                while ((nextNeighbour = neighbour.getNeighbour(direction)) != null && nextNeighbour.isEnemyOf(player)
                        && !nextNeighbour.equals(position) && !nextNeighbour.equals(neighbour)) {
                    // -> Um ALLE validen überschreib positionen zu bekommen
                    // moves.add(nextNeighbour);

                    if (board.hasTransition(neighbour, direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                neighbour.getNeighbour(direction));
                        neighbour = nextNeighbour;

                        if (dirPair != null)
                            direction = dirPair.getInDir();

                        count++;
                        continue;
                    }

                    count++;
                    neighbour = nextNeighbour;
                }

                if (nextNeighbour != null && player.getPositions().contains(nextNeighbour)
                        && !nextNeighbour.equals(position)) {
                    nextNeighbour.setCapturedStonesCount(nextNeighbour.getCapturedStonesCount() + count + 1);
                    nextNeighbour.setDynamicScore(20 * count + 1);
                    move = nextNeighbour;
                    break;
                }

                if (count <= 1)
                    continue;

                neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                neighbour.setDynamicScore(20 * count);
                move = neighbour;
                break;
            }
        }

        // Expansion stones als valide positionen hinzufügen
        if (move == null && !board.getPlayer(9).getPositions().isEmpty())
            move = board.getPlayer(9).getPositions().iterator().next();

        return move;
    }

    public List<BoardField> getMovesFromPosition(BoardField position, Player player) {
        HashSet<BoardField> moves = new HashSet<>();

        for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = entry.getValue();

            if (board.hasTransition(position, direction)) {
                direction = directionPair.getInDir();
            }

            int count = 0;
            while (neighbour != null && neighbour.isEnemyOf(player) && !neighbour.equals(position)) {
                BoardField nextNeighbour = neighbour.getNeighbour(direction);

                if (board.hasTransition(neighbour, direction)) {
                    DirectionPair dirPair = neighbour.getDirectionPair(direction, nextNeighbour);
                    neighbour = nextNeighbour;
                    if (dirPair != null)
                        direction = dirPair.getInDir();
                    count++;
                    continue;
                }

                count++;
                neighbour = nextNeighbour;
            }

            if (neighbour != null && neighbour.equals(position)) {
                continue;
            }

            if (neighbour != null && count > 0 && neighbour.isFieldState(FieldState.FREE)) {
                neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                neighbour.setDynamicScore(20 * count);
                moves.add(neighbour);
            }
        }

        if (moves.isEmpty() && player.hasOverrideStones()) {
            return getOverrideMovesFromPosition(position, player);
        }

        return new ArrayList<>(moves);
    }

    public List<BoardField> getOverrideMovesFromPosition(BoardField position, Player player) {
        if (!player.hasOverrideStones())
            return new ArrayList<>();

        // Gibt alle validen Überschreibstein Züge zurück.
        // Diese sind alle Felder, die ein Spieler besitzt und von einem anderen
        // Spieler bedroht werden.
        HashSet<BoardField> moves = new HashSet<>();

        for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            BoardField neighbour = entry.getValue();

            if (neighbour.isFieldType(FieldType.WALL) ||
                    neighbour.isFieldType(FieldType.EMPTY) || !neighbour.isEnemyOf(player))
                continue;

            int direction = directionPair.getOutDir();

            if (board.hasTransition(position.getRow(), position.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            int count = 1;

            BoardField nextNeighbour;
            while ((nextNeighbour = neighbour.getNeighbour(direction)) != null && nextNeighbour.isEnemyOf(player)
                    && !nextNeighbour.equals(position)
                    && !nextNeighbour.equals(neighbour)) {
                // -> Um ALLE validen überschreib positionen zu bekommen
                // moves.add(nextNeighbour);

                if (board.hasTransition(neighbour, direction)) {
                    DirectionPair dirPair = neighbour.getDirectionPair(direction, neighbour.getNeighbour(direction));
                    neighbour = nextNeighbour;

                    if (dirPair != null)
                        direction = dirPair.getInDir();

                    count++;
                    continue;
                }

                count++;
                neighbour = nextNeighbour;
            }

            if (nextNeighbour != null && player.getPositions().contains(nextNeighbour)
                    && !nextNeighbour.equals(position)) {
                nextNeighbour.setCapturedStonesCount(nextNeighbour.getCapturedStonesCount() + count + 1);
                nextNeighbour.setDynamicScore(20 * count + 1);
                moves.add(nextNeighbour);
                continue;
            }

            if (count <= 1)
                continue;

            neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
            neighbour.setDynamicScore(20 * count);
            moves.add(neighbour);
        }

        // Expansion stones als valide positionen hinzufügen
        // moves.addAll(board.getPositionsOf(9));

        return new ArrayList<>(moves);
    }

    private HashSet<BoardField> enclose(int player, BoardField start) {
        HashSet<BoardField> enclosed = new HashSet<>();

        for (Map.Entry<DirectionPair, BoardField> entry : start.getNeighbours().entrySet()) {
            HashSet<BoardField> enclosedDirection = new HashSet<>();
            int threateningMoves = 0; // Zähler für bedrohende Züge

            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();

            BoardField neighbour = start.getNeighbour(direction);

            if (board.hasTransition(start, directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            while (neighbour != null && neighbour.isEnemyOf(player) && !neighbour.equals(start)) {
                if (board.hasTransition(neighbour, direction)) {
                    DirectionPair dirPair = neighbour.getDirectionPair(direction, neighbour.getNeighbour(direction));
                    BoardField oldNeighbour = neighbour;
                    neighbour = neighbour.getNeighbour(direction);
                    if (dirPair != null)
                        direction = dirPair.getInDir();
                    enclosedDirection.add(oldNeighbour);

                    threateningMoves++;
                    continue;
                }

                enclosedDirection.add(neighbour);
                threateningMoves++;
                neighbour = neighbour.getNeighbour(direction);
            }

            if (neighbour != null && neighbour.isFieldOfPlayer(player) && !neighbour.equals(start)) {
                enclosed.addAll(enclosedDirection);
                for (BoardField enclosedField : enclosedDirection) {
                    enclosedField.setThreateningMovesCount(threateningMoves); // Setze threateningMovesCount
                }
            }
        }
        return enclosed;
    }

    /**
     * Executes a move for a player on the specified field.
     *
     * @param field  the '{@link de.oth.board.BoardField BoardField}' to move to
     * @param player the player identifier
     */
    public void move(BoardField field, Player player) {
        if (field == null || player == null)
            return;

        if (field.isPhiMove()) {
            MoveSnapshot snapshot = new MoveSnapshot(field);
            snapshot.setPhiMove(true);
            undoStack.push(snapshot);
            return;
        }

        field.setCapturedStonesCount(0);

        MoveSnapshot snapshot = new MoveSnapshot(field);

        snapshot.setPlayers(board.getPlayers());

        // Schließt auch expansions steine ein
        if (field.isAFieldOfAPlayer()) {
            int previousOwner = field.getOwnerId();

            HashSet<BoardField> playerPositions = board.getPositionsOf(previousOwner);
            playerPositions.remove(field);

            // Überschreibsteine reduzieren, wenn ich am zug bin und es erforderlich ist
            player.decreaseOverrideStoneCount();
        }

        // Den Zug auf dem Board setzen -> Ursprüngliches Feld wurde oben im snapshot  gespeichert!
        board.get(field).setInteger(player.getId());

        // Ursprüngliche Spieler Positionen speichen und aktuelle Positionen um felderweitern
        player.addPosition(field);

        // Eingeschlossene Steine umdrehen Spieler Positionen ergänzen
        HashSet<BoardField> enclosedFields = enclose(player.getId(), field);

        // Speichere ursprüngliche Felder
        snapshot.setEnclosedPreviousOwners(enclosedFields);

        // Eingeschlossene Steine auf dem Brett setzen
        for (BoardField enclosedField : enclosedFields) {
            enclosedField.setCapturedStonesCount(0);
            // Wenn das Feld einem Spieler gehört hat oder ein Expansions stein ist ->
            // PlayerPositions updaten.
            if (enclosedField.isAFieldOfAPlayer()) {
                int previousOwner = enclosedField.isFieldType(FieldType.EXPANSION) ? 9
                        : Integer.parseInt(String.valueOf(enclosedField.getCharacter()));

                // Eingeschlossenes Feld von den Positionen vom alten Besitzer entfernen!
                board.getPlayer(previousOwner).removePosition(enclosedField);
            }

            // Feld setzen
            board.get(enclosedField).setInteger(player.getId());

            // Position hinzufügen
            player.addPosition(enclosedField);
        }

        FieldTrigger fieldTrigger = snapshot.getField().getFieldType().getFieldTrigger();

        if (fieldTrigger != null) {
            HashMap<Integer, HashSet<BoardField>> triggerSnapshot = fieldTrigger.execute(board, player,
                    snapshot.getField().getFieldType().getMessageContent());

            snapshot.setTriggerSnapshot(triggerSnapshot);
        }

        undoStack.push(snapshot);
    }

    /**
     * Undoes the last move made, restoring the previous game state.
     */
    public void undoMove() {
        if (undoStack.isEmpty())
            return;

        MoveSnapshot snapshot = undoStack.pop();

        if (snapshot.isPhiMove())
            return;

        // Undo FieldTriggers
        snapshot.getTriggerSnapshot().forEach((player, fields) -> {
            fields.forEach(field -> {
                BoardField targetField = board.get(field.getRow(), field.getColumn());
                targetField.setInteger(player); // Setzt den ursprünglichen Besitzer
            });
        });

        // Undo field
        board.set(snapshot.getField());

        // Undo enclosed
        // snapshot.getEnclosedPreviousOwners().forEach(board::set);
        snapshot.getEnclosedPreviousOwners().forEach((field) -> {
            board.set(field);
        });

        // Undo Players
        // board.setPlayers(snapshot.getPlayers());

        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            entry.getValue().getPositions().clear();
        }

        for (Map.Entry<Integer, Player> entry : snapshot.getPlayers().entrySet()) {
            for (BoardField position : entry.getValue().getPositions()) {
                board.getPlayer(entry.getKey()).addPosition(position);
            }
            board.getPlayer(entry.getKey()).setOverrideStoneCount(entry.getValue().getOverrideStoneCount());
            board.getPlayer(entry.getKey()).setBombStoneCount(entry.getValue().getBombStoneCount());
        }
    }

    public void throwBomb(int strength, BoardField center) {
        if (center.isAFieldOfAPlayer()) {
            board.getPlayer(center.getOwnerId()).getPositions()
                    .remove(center);
        }

        center.setCharacter('-');
        bombIt(strength, center);
    }

    private void bombIt(int strengthRemaining, BoardField field) {
        if (strengthRemaining <= 0) {
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            char neighbourChar = neighbour.getCharacter();
            if (Character.isDigit(neighbourChar) && Character.getNumericValue(neighbourChar) > 0) {
                int owner = Character.getNumericValue(neighbourChar);
                board.getPlayer(owner).removePosition(neighbour);
            }

            if (neighbourChar == 'x')
                board.getPlayer(9).removePosition(neighbour);

            neighbour.setCharacter('-');

            bombIt(strengthRemaining - 1, neighbour);
        }
    }

    public Board getBoard() {
        return board;
    }

    public Stack<MoveSnapshot> getUndoStack() {
        return undoStack;
    }
}
