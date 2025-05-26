package de.oth.move;

import de.oth.board.*;
import de.oth.board.types.FieldType;
import de.oth.board.types.FieldState;
import de.oth.board.triggers.FieldTrigger;
import de.oth.board.triggers.utils.DirectionPair;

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
    private final BoardEvaluator boardEvaluator;

    private Stack<MoveSnapshot> undoStack = new Stack<>();

    /**
     * Constructs a 'MoveHandler' with the given '{@link de.oth.board.Board
     * BoardManager}'.
     *
     * @param board the '{@link de.oth.board.Board Board}'
     *              instance managing the game board
     */
    public MoveHandler(Board board) {
        this.board = board;
        this.boardEvaluator = new BoardEvaluator(board);
    }

    /**
     * Copy constructor for 'MoveHandler'.
     *
     * @param moveHandler the 'MoveHandler' instance to copy
     */
    public MoveHandler(MoveHandler moveHandler) {
        this.boardEvaluator = new BoardEvaluator(moveHandler.getBoard());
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
     * <p>
     *         TODO: Als Argument reicht das Objekt des Spielers. Aus diesem lassen
     *         sich Positionen und id herauslesen!
     */
    public List<BoardField> getMoves(Player player) {
        HashSet<BoardField> moves = new HashSet<>();

        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                board.get(row, col).setCapturedStonesCount(0);
            }
        }

        for (BoardField position : player.getPositions()) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (board.hasTransition(position, directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 0;

                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    if (board.hasTransition(neighbour, direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                neighbour.getNeighbour(direction));
                        neighbour = neighbour.getNeighbour(direction);
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    neighbour = neighbour.getNeighbour(direction);
                }

                if (neighbour != null && count > 0 && neighbour.isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);

                    neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                }
            }
        }

        if (moves.isEmpty() && player.hasOverrideStones()) {
            return getAllMoves(player);
        }

        return moves.stream().toList();
    }

    /**
     * Diese Funktion soll nur alle validen Überschreibstein Züge berechnen. Evt. auch nur einen Zug pro Richtung?
     *
     * @return
     */
    public List<BoardField> getOverrideMoves(Player player) {
        List<BoardField> moves = new ArrayList<>();

        for (BoardField position : player.getPositions()) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                if (entry.getValue().isFieldState(FieldState.FREE)) continue;

                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (board.hasTransition(position, directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                if (neighbour == null || !neighbour.isEnemyOf(player)) {
                    continue;
                }

                int count = 1;

                while (neighbour.getNeighbour(direction) != null && neighbour.getNeighbour(direction).isEnemyOf(player)) {
                    if (board.hasTransition(neighbour, direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                neighbour.getNeighbour(direction));
                        neighbour = neighbour.getNeighbour(direction);
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    neighbour = neighbour.getNeighbour(direction);
                }

                if (neighbour.getNeighbour(direction) == null && count >= 1) {
                    moves.add(neighbour);
                    continue;
                }

                if (count <= 0 || neighbour.getNeighbour(direction) == null) {
                    continue;
                }

                if (neighbour.getNeighbour(direction).isFieldOfPlayer(player.getId())) {
                    moves.add(neighbour.getNeighbour(direction));
                    continue;
                }

                if (neighbour.getNeighbour(direction) == null || (count > 1 && neighbour.getNeighbour(direction).isFieldType(FieldType.WALL))) {
                    moves.add(neighbour);
                    continue;
                }

                // Wen das Feld eine position von uns ist.
                if (player.getPositions().contains(neighbour.getNeighbour(direction))) {
                    moves.add(neighbour.getNeighbour(direction));
                    continue;
                }
            }
        }

        // Expansion stones als valide positionen hinzufügen
        moves.addAll(board.getPositionsOf(9));

        return moves;
    }

    public List<BoardField> getAllMoves(Player player) {
        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : player.getPositions()) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (board.hasTransition(position, directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 0;

                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    if (player.hasOverrideStones() && count > 0) {
                        moves.add(neighbour);
                    }

                    if (board.hasTransition(neighbour, direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                neighbour.getNeighbour(direction));
                        neighbour = neighbour.getNeighbour(direction);
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    neighbour = neighbour.getNeighbour(direction);
                }

                if (neighbour != null && count > 0 && player.hasOverrideStones()
                        && player.getPositions().contains(neighbour)) {
                    moves.add(neighbour);
                }

                if (neighbour != null && count > 0 && neighbour.isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);
                }
            }
        }

        if (player.hasOverrideStones()) {
            moves.addAll(board.getPositionsOf(9));
        }

        return moves.stream().toList();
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

            while (neighbour != null && neighbour.isEnemyOf(player)) {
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

            // TODO: isFieldOfPlayer Korrekt?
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

        MoveSnapshot snapshot = new MoveSnapshot(field);
        // snapshot.setField(field);

        // Save all players
        // TODO: Optimize so that only affected players are saved. BRAUCH 2,730 ms zum
        // executen
        snapshot.setPlayers(board.getPlayers());

        // HashSet<Integer> affectedPlayers = new HashSet<>();
        // affectedPlayers.add(player.getId()); // Spieler der den Zug gemacht hat

        // Schließt auch expansions steine ein
        if (field.isAFieldOfAPlayer()) {
            int previousOwner = field.isFieldType(FieldType.EXPANSION) ? 9
                    : Integer.parseInt(String.valueOf(field.getCharacter()));

            HashSet<BoardField> playerPositions = board.getPositionsOf(previousOwner);
            // snapshot.setPreviousPlayerPositions(playerPositions);
            playerPositions.remove(field);
        }

        // Überschreibsteine reduzieren, wenn ich am zug bin und es erforderlich ist
        if (field.isAFieldOfAPlayer())
            player.decreaseOverrideStoneCount();

        // Den Zug auf dem Board setzen -> Ursprüngliches Feld wurde oben im snapshot
        // gespeichert!
        board.get(field).setInteger(player.getId());

        // Ursprüngliche Spieler Positionen speichen und aktuelle Positionen um feld
        // erweitern
        // snapshot.setPlayerPositions(board.getPositionsOf(player));
        player.addPosition(field);

        // Eingeschlossene Steine umdrehen Spieler Positionen ergänzen
        HashSet<BoardField> enclosedFields = enclose(player.getId(), field);
        // Speichere ursprüngliche Felder
        snapshot.setEnclosedPreviousOwners(enclosedFields);

        // Eingeschlossene Steine auf dem Brett setzen
        for (BoardField enclosedField : enclosedFields) {
            // Wenn das Feld einem Spieler gehört hat oder ein Expansions stein ist ->
            // PlayerPositions updaten.
            if (enclosedField.isAFieldOfAPlayer()) {
                int previousOwner = enclosedField.isFieldType(FieldType.EXPANSION) ? 9
                        : Integer.parseInt(String.valueOf(enclosedField.getCharacter()));

                // Eingeschlossenes Feld von den Positionen vom alten Besitzer entfernen!
                board.getPlayer(previousOwner).removePosition(enclosedField);

                // Betroffenen Spieler in der 'affectedPlayers' liste speichern
                // affectedPlayers.add(previousOwner);
            }

            // Feld setzen
            board.get(enclosedField).setInteger(player.getId());

            // Position hinzufügen
            player.addPositions(enclosedFields);
        }

        // Nur betroffene Spieler Kopieren
        // snapshot.setAffectedPlayers(board.getPlayers(), affectedPlayers);

        FieldTrigger fieldTrigger = snapshot.getField().getFieldType().getFieldTrigger();

        if (fieldTrigger != null) {
            // logger.info("move: " + field + ", field trigger: " + fieldTrigger);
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

        // Undo FieldTriggers
        snapshot.getTriggerSnapshot().forEach((player, fields) -> {
            fields.forEach(field -> {
                BoardField targetField = board.get(field.getRow(), field.getColumn());
                targetField.setInteger(player); // Setzt den ursprünglichen Besitzer
            });
        });

        // Undo field
        board.set(snapshot.getField());
        snapshot.getField().setCapturedStonesCount(0);

        // Undo enclosed
        // snapshot.getEnclosedPreviousOwners().forEach(board::set);
        snapshot.getEnclosedPreviousOwners().forEach((field) -> {
            board.set(field);
            field.setCapturedStonesCount(0);
        });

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

    /**
     * Throws a bomb on the specified field, setting it as a wall.
     *
     * @param bombField the '{@link de.oth.board.BoardField BoardField}' where the
     *                  bomb is thrown
     */
    public void throwBomb(BoardField bombField) {
        bombField.setCharacter('-');
    }

    /**
     * Gets a random valid position for placing a bomb.
     *
     * @return a random '{@link de.oth.board.BoardField BoardField}' for the bomb
     */
    public BoardField getRandomBombPosition() {
        Random random = new Random();

        int randomRow = random.nextInt(board.getHeight());
        int randomColumn = random.nextInt(board.getWidth());

        while (board.get(randomRow, randomColumn).isFieldType(FieldType.WALL)) {
            randomRow = random.nextInt(board.getHeight());
            randomColumn = random.nextInt(board.getWidth());
        }

        return board.get(randomRow, randomColumn);
    }

    // TODO: Bessere Lösung finden um zu bestimmen ob ein Spielende im Baum erreicht
    // wurde. Zum Beispiel durch eine
    // Funktion ähnlich zu getMoves die aber true return sobald auch nur 1 Zug
    // gefunden wurde. (evt. hasValidMove)
    public boolean isGameOver() {
        for (Player player : board.getPlayers().values()) {
            if (!player.isDisqualified() && !getMoves(player).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public Board getBoard() {
        return board;
    }

    public Stack<MoveSnapshot> getUndoStack() {
        return undoStack;
    }

    public BoardEvaluator getBoardEvaluator() {
        return boardEvaluator;
    }

    public void bombPattern(int strength, BoardField center) {
        center.setCharacter('-');
        bombIt(strength, center);
    }

    public void bombIt(int strengthRemaining, BoardField field) {
        if (strengthRemaining <= 0) {
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            if (board.hasTransition(field, directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            neighbour.setCharacter('-');
            bombIt(strengthRemaining - 1, neighbour);
        }
    }
}
