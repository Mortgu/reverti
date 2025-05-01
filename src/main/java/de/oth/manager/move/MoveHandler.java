package de.oth.manager.move;


import de.oth.board.*;
import de.oth.board.snapshots.FieldTriggerSnapshot;
import de.oth.board.snapshots.MoveSnapshot;
import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldTriggerResult;
import de.oth.board.utils.DirectionPair;

import java.util.*;

/**
 * MoveManager is initialized with a board.
 */
public class MoveHandler {

    private final BoardManager boardManager;
    private final Board board;

    private Stack<MoveSnapshot> undoStack = new Stack<>();

    public MoveHandler(BoardManager boardManager) {
        this.boardManager = boardManager;
        this.board = boardManager.getBoard();
    }

    public MoveHandler(MoveHandler moveHandler) {
        this.boardManager = new BoardManager(moveHandler.getBoardManager());
        this.board = new Board(moveHandler.getBoard());
        this.undoStack = new Stack<>();
        moveHandler.undoStack.forEach(snapshot ->
                this.undoStack.push(new MoveSnapshot(snapshot))
        );
    }

    /// COPY CONSTRUCTOR NEEDED FOR MINIMAX


    public HashSet<BoardField> getMoves(int player, HashSet<BoardField> positions) {
        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : positions) {
            if (position.getRow() == 11 && position.getColumn() == 6) {
                System.out.println(" ");
            }
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (boardManager.hasTransition(position.getRow(), position.getColumn(), directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 0;

                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    if (board.hasOverrideStones() && count > 0) {
                        moves.add(neighbour);
                    }

                    if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(neighbour.getNeighbour(direction));
                        neighbour = neighbour.getNeighbour(direction);
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    neighbour = neighbour.getNeighbour(direction);
                }

                if (neighbour != null && count > 0 && board.hasOverrideStones() && neighbour.isFieldOfPlayer(player)) {
                    moves.add(neighbour);
                }

                if (neighbour != null && count > 0 && neighbour.getCharacterType().isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);
                }
            }
        }

        if (board.hasOverrideStones()) {
            moves.addAll(board.getPlayerPositions().get(9));
        }

        return moves;
    }

    private HashSet<BoardField> enclose(int player, BoardField start) {
        HashSet<BoardField> enclosed = new HashSet<>();

        for (Map.Entry<DirectionPair, BoardField> entry : start.getNeighbours().entrySet()) {
            HashSet<BoardField> enclosedDirection = new HashSet<>();

            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();

            BoardField neighbour = start.getNeighbour(direction);

            if (boardManager.hasTransition(start.getRow(), start.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            while (neighbour != null && neighbour.isEnemyOf(player)) {
                if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                    DirectionPair directionPair1 = neighbour.getDirectionPair(neighbour.getNeighbour(direction));
                    BoardField oldNeighbour = neighbour;
                    neighbour = neighbour.getNeighbour(direction);
                    if (directionPair1 != null) direction = directionPair1.getInDir();
                    enclosedDirection.add(oldNeighbour);
                    continue;
                }

                enclosedDirection.add(neighbour);
                neighbour = neighbour.getNeighbour(direction);
            }

            // TODO: isFieldOfPlayer Korrekt?
            if (neighbour != null && neighbour.isFieldOfPlayer(player)) {
                enclosed.addAll(enclosedDirection);
            }
        }
        return enclosed;
    }

    public void move(BoardField field, int player) {
        if (field == null || player < 0 || player > 8) return;

        MoveSnapshot snapshot = new MoveSnapshot(field);
        snapshot.setField(field);
        snapshot.setOverrideStoneCount(board.getOverrideStoneCount());

        // Save all current player positions
        snapshot.setPlayerPositions(board.getPlayerPositions());

        // Schließt auch expansions steine ein
        if (field.isAFieldOfAPlayer()) {
            int previousOwner = field.isCharacterType(CharacterType.EXPANSION) ? 9 :
                    Integer.parseInt(String.valueOf(field.getCharacter()));

            HashSet<BoardField> playerPositions = board.getPositionsOf(previousOwner);
            //snapshot.setPreviousPlayerPositions(playerPositions);
            playerPositions.remove(field);
        }

        // Den Zug auf dem Board setzen -> Ursprüngliches Feld wurde oben im snapshot gespeichert!
        board.get(field).setInteger(player);

        // Ursprüngliche Spieler Positionen speichen und aktuelle Positionen um feld erweitern
        //snapshot.setPlayerPositions(board.getPositionsOf(player));
        board.getPositionsOf(player).add(field);

        // Eingeschlossene Steine umdrehen Spieler Positionen ergänzen
        HashSet<BoardField> enclosedFields = enclose(player, field);
        // Speichere ursprüngliche Felder
        snapshot.setEnclosedPreviousOwners(enclosedFields);

        // Eingeschlossene Steine auf dem Brett setzen
        for (BoardField enclosedField : enclosedFields) {
            // Wenn das Feld einem Spieler gehört hat oder ein Expansions stein ist -> PlayerPositions updaten.
            if (enclosedField.isAFieldOfAPlayer()) {
                int previousOwner = enclosedField.isCharacterType(CharacterType.EXPANSION) ? 9 :
                        Integer.parseInt(String.valueOf(enclosedField.getCharacter()));

                // Eingeschlossenes Feld von den Positionen vom alten Besitzer entfernen!
                board.getPositionsOf(previousOwner).remove(enclosedField);
            }

            // Feld setzen
            board.get(enclosedField).setInteger(player);

            // Position ergänzen
            board.getPlayerPositions().get(player).add(enclosedField);
        }

        // Überschreibsteine reduzieren, wenn ich am zug bin und es erforderlich ist
        if (player == boardManager.getPlayerIdentifier() && field.isAFieldOfAPlayer())
            board.decreaseOverrideStoneCount();

        FieldTriggerResult triggerResult = snapshot.getField().getFieldTrigger().execute(boardManager, player);
        snapshot.setFieldTriggerSnapshot(triggerResult.getSnapshot());

        undoStack.push(snapshot);
    }

    /**
     * Used for minimax to undo a move made in the tree.
     */
    public void undoMove() {
        if (undoStack.isEmpty()) return;

        MoveSnapshot snapshot = undoStack.pop();
        System.out.println("board before move " + snapshot.getField() + " undone.");
        board.print();

        // Undo FieldTriggers
        FieldTriggerSnapshot fieldTriggerSnapshot = snapshot.getFieldTriggerSnapshot();
        fieldTriggerSnapshot.getFields().forEach((previousOwner, fields) -> {
            fields.forEach(board::set);
        });

        // Undo field
        board.set(snapshot.getField());

        // Undo enclosed
        snapshot.getEnclosedPreviousOwners().forEach(board::set);

        // Undo overrideStoneCount
        board.setOverrideStoneCount(snapshot.getOverrideStoneCount());

        // Undo PlayerPositions
        board.setPlayerPositions(snapshot.getPlayerPositions());

        System.out.println("board after move " + snapshot.getField() + " undone.");
        board.print();
    }

    public void throwBomb(BoardField bombField) {
        bombField.setCharacter('-');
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

    public BoardManager getBoardManager() {
        return boardManager;
    }

    public Board getBoard() {
        return board;
    }
}
