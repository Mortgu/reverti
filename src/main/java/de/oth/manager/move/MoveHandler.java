package de.oth.manager.move;


import de.oth.board.*;
import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;
import de.oth.board.utils.CharacterEffectSnapshot;
import de.oth.board.utils.DirectionPair;
import de.oth.board.utils.MoveSnapshot;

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

            if (neighbour != null && neighbour.isFieldOfPlayer(player)) {
                enclosed.addAll(enclosedDirection);
            }
        }
        return enclosed;
    }

    public void move(BoardField field, int player) {
        if (field == null || player < 0 || player > 8) return;

        // 1. PlayerPositions updaten & Zug setzen

        // Daten für den Snapshot speichern.
        int previousOwner = 0;
        char previousCharacter = field.getCharacter();
        CharacterType originalType = field.getCharacterType();
        int overrideBefore = board.getOverrideStoneCount();

        // Wenn das Feld, auf das man setzt einem anderen Spieler gehört hat oder ein Expansionsstein ist,
        // 1. Speichere alten besitzer
        if (field.isAFieldOfAPlayer()) {
            previousOwner = field.isCharacterType(CharacterType.EXPANSION) ? 9 :
                    Integer.parseInt(String.valueOf(field.getCharacter()));

            // Position vom alten Spieler löschen
            board.getPlayerPositions().get(previousOwner).remove(field);
        }

        // 1.2 Überschreibsteine reduzieren, wenn ich am zug bin und es erforderlich ist
        if (player == boardManager.getPlayerIdentifier() && field.isAFieldOfAPlayer())
            board.decreaseOverrideStoneCount();

        board.get(field).setInteger(player);
        board.getPlayerPositions().get(player).add(field);

        // 2. Steine umdrehen & PlayerPositions updaten
        HashSet<BoardField> enclosed = enclose(player, field);

        // Snapshot speichern
        MoveSnapshot snapshot = new MoveSnapshot(field, previousOwner, previousCharacter, player, originalType, overrideBefore);

        //System.out.println("enclosed: " + enclosed);
        for (BoardField enclosedField : enclosed) {
            // Wenn, das Feld ein Spieler oder ein Expansionsstein ist, position vom alten besitzer speichern und dann löschen
            if (enclosedField.isAFieldOfAPlayer()) {
                int oldOwner = enclosedField.isCharacterType(CharacterType.EXPANSION) ? 9 :
                        Integer.parseInt(String.valueOf(enclosedField.getCharacter()));

                // EnclosedField in liste für den alten besitzer schreiben.
                snapshot.getEnclosedPreviousOwners().put(enclosedField, oldOwner);

                // EnclosedField aus der liste des alten besitzers löschen.
                board.getPositionsOf(oldOwner).remove(enclosedField);
            }

            // Den Character für das eingeschlossenen Feld auf den Spieler setzten.
            board.get(enclosedField).setInteger(player);

            // Die Position in die PlayerPositions für den Spieler setzen.
            board.getPlayerPositions().get(player).add(enclosedField);
        }

        CharacterEffectSnapshot characterEffectSnapshot = new CharacterEffectSnapshot();
        snapshot.setCharacterEffectSnapshot(characterEffectSnapshot);

        undoStack.push(snapshot);
        originalType.run(boardManager, player, characterEffectSnapshot);
    }

    public void undoMove() {
        if (undoStack.isEmpty()) return;

        MoveSnapshot snapshot = undoStack.pop();

        BoardField field = snapshot.getField();
        field.setCharacter(snapshot.getPreviousCharacter());
        field.setCharacterType(CharacterType.getType(snapshot.getPreviousCharacter())); // Wichtig!

        board.getPositionsOf(snapshot.getPlayer()).remove(field);
        //board.get(snapshot.getField()).setCharacterType(snapshot.getCharacterType());

        if (snapshot.getPreviousOwner() >= 1)
            board.getPositionsOf(snapshot.getPreviousOwner()).add(field);

        for (Map.Entry<BoardField, Integer> entry : snapshot.getEnclosedPreviousOwners().entrySet()) {
            BoardField enclosedField = entry.getKey();
            int previousOwner = entry.getValue();

            // Aktuellen Spieler entfernen
            board.getPositionsOf(snapshot.getPlayer()).remove(enclosedField);

            // Vorherigen Besitzer wiederherstellen
            board.getPositionsOf(previousOwner).add(enclosedField);
            enclosedField.setInteger(previousOwner);
        }

        // override-Zähler zurücksetzen
        if (snapshot.getPlayer() == boardManager.getPlayerIdentifier()) {
            board.setOverrideStoneCount(snapshot.getOverrideStoneCountBefore());
        }

        // TODO: SPECIAL STONES INVERSION/CHOICE ZURÜCKSETZTEN
        if (snapshot.getCharacterEffectSnapshot() != null) {
            CharacterEffectSnapshot effect = snapshot.getCharacterEffectSnapshot();

            // Felder zurück auf alten Besitzer setzen
            for (Map.Entry<BoardField, Integer> entry : effect.getOldOwners().entrySet()) {
                BoardField keyField = entry.getKey();
                int oldOwner = entry.getValue();
                keyField.setInteger(oldOwner);
            }

            // PlayerPositions wiederherstellen
            for (int playerId : effect.playerPositionsBefore.keySet()) {
                Set<BoardField> originalPositions = effect.playerPositionsBefore.get(playerId);
                board.getPlayerPositions().get(playerId).clear();
                board.getPlayerPositions().get(playerId).addAll(originalPositions);
            }
        }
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
