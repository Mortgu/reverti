package de.oth.board.types;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.utils.CharacterEffectSnapshot;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

/**
 * Represents the type of character on a game board.
 * This enum is used to define the different characters that can
 * appear on the board and their corresponding field types.
 */
public enum CharacterType {

    EMPTY(FieldState.FREE, '0', 0) {
        @Override
        public void run(BoardManager boardManager, int player, CharacterEffectSnapshot snapshot) {

        }
    },

    WALL(FieldState.BLOCKED, '-', 0){
        @Override
        public void run(BoardManager boardManager, int player, CharacterEffectSnapshot snapshot) {

        }
    },

    INVERSION(FieldState.FREE, 'i', 0) {
        @Override
        public void run(BoardManager boardManager, int player, CharacterEffectSnapshot snapshot) {
            System.out.println("inversion");
            Board board = boardManager.getBoard();
            int playerCount = board.getPlayerCount();

            HashMap<BoardField, Integer> fieldsToNewPlayer = new HashMap<>();

            for (int currentPlayer = 1; currentPlayer <= playerCount; currentPlayer++) {
                int targetPlayerId = (currentPlayer % playerCount) + 1;

                HashSet<BoardField> currentStones = board.getPositionsOf(currentPlayer);
                for (BoardField field : currentStones) {
                    snapshot.getOldOwners().put(field, currentPlayer);
                    fieldsToNewPlayer.put(field, targetPlayerId);
                }

                board.getPlayerPositions().get(currentPlayer).clear();
            }

            for (Map.Entry<BoardField, Integer> entry : fieldsToNewPlayer.entrySet()) {
                BoardField field = entry.getKey();
                int newPlayerId = entry.getValue();
                board.get(field.getRow(), field.getColumn()).setCharacter((char) ('0' + newPlayerId));
                board.getPlayerPositions().get(newPlayerId).add(field);
            }
        }
    },

    CHOICE(FieldState.FREE, 'c', 1) {
        @Override
        public void run(BoardManager boardManager, int player, CharacterEffectSnapshot snapshot) {
            Board board = boardManager.getBoard();
            int playerCount = board.getPlayerCount();

            // Zielspieler bestimmen und ServerByte zurücksetzen (falls nötig)
            int targetPlayer = (player % playerCount) + 1; // Dynamischer Zielspieler
            snapshot.setTargetPlayer(targetPlayer); // Neue Methode im Snapshot hinzufügen

            // Vorherige Zustände ALLER Spieler sichern (nicht nur player und targetPlayer)
            for (int p = 1; p <= playerCount; p++) {
                snapshot.playerPositionsBefore.put(p, new HashSet<>(board.getPlayerPositions().get(p)));
            }

            // Tausch der Positionen zwischen player und targetPlayer
            HashSet<BoardField> currentPlayerPositions = new HashSet<>(board.getPlayerPositions().get(player));
            HashSet<BoardField> targetPlayerPositions = new HashSet<>(board.getPlayerPositions().get(targetPlayer));

            // Felder zurücksetzen und Besitzer aktualisieren
            for (BoardField field : currentPlayerPositions) {
                field.setInteger(targetPlayer);
                snapshot.getOldOwners().put(field, player); // Originalbesitzer speichern
            }
            for (BoardField field : targetPlayerPositions) {
                field.setInteger(player);
                snapshot.getOldOwners().put(field, targetPlayer);
            }

            // PlayerPositions aktualisieren
            board.getPlayerPositions().get(player).clear();
            board.getPlayerPositions().get(player).addAll(targetPlayerPositions);

            board.getPlayerPositions().get(targetPlayer).clear();
            board.getPlayerPositions().get(targetPlayer).addAll(currentPlayerPositions);
        }
    },

    EXPANSION(FieldState.BLOCKED, 'x', 0) {
        @Override
        public void run(BoardManager boardManager, int player, CharacterEffectSnapshot snapshot) {

        }
    },

    BONUS(FieldState.FREE, 'b', 20) {
        @Override
        public void run(BoardManager boardManager, int player, CharacterEffectSnapshot snapshot) {
            // DEFAULT CURRENTLY GET EXTRA BOMB
            boardManager.getBoard().increaseBombCount();
        }
    },

    PLAYER(FieldState.BLOCKED, 'd', 0) {
        @Override
        public void run(BoardManager boardManager, int player, CharacterEffectSnapshot snapshot) {

        }
    };

    private final FieldState fieldState;
    private char symbol;
    private int serverByte;

    public abstract void run(BoardManager boardManager, int player, CharacterEffectSnapshot snapshot);

    CharacterType(FieldState fieldState, char symbol, int serverByte) {
        this.fieldState = fieldState;
        this.symbol = symbol;
        this.serverByte = serverByte;
    }

    public static CharacterType getType(char character) {
        if (Character.isDigit(character) && Character.getNumericValue(character) > 0)
            return PLAYER;

        for (CharacterType type : values())
            if (type.symbol == character) return type;

        return WALL;
    }

    public boolean isFieldState(FieldState fieldState) {
        return this.fieldState == fieldState;
    }

    public FieldState getFieldState() {
        return fieldState;
    }

    public void setSymbol(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    public int getServerByte() {
        return serverByte;
    }

    public void setServerByte(int serverByte) {
        this.serverByte = serverByte;
    }
}
