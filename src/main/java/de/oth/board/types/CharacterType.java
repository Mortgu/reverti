package de.oth.board.types;

import de.oth.Main;
import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;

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
        public void run(BoardManager boardManager, int player) {

        }
    },

    WALL(FieldState.BLOCKED, '-', 0){
        @Override
        public void run(BoardManager boardManager, int player) {

        }
    },

    INVERSION(FieldState.FREE, 'i', 0) {
        @Override
        public void run(BoardManager boardManager, int player) {
            System.out.println("inversion");
            Board board = boardManager.getBoard();
            int playerCount = board.getPlayerCount();

            HashMap<BoardField, Integer> fieldsToNewPlayer = new HashMap<>();

            for (int currentPlayer = 1; currentPlayer <= playerCount; currentPlayer++) {
                int targetPlayerId = (currentPlayer % playerCount) + 1;

                HashSet<BoardField> currentStones = board.getPositionsOf(currentPlayer);
                for (BoardField field : currentStones) {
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
        public void run(BoardManager boardManager, int player) {
            Board board = boardManager.getBoard();

            // DEFAULT SWITCH WITH NEXT PLAYER
            int targetPlayer = this.getServerByte();
            System.out.println("targetPlayer: " + targetPlayer);

            setServerByte(targetPlayer);

            if (player == targetPlayer)
                return;

            HashSet<BoardField> tempCurrentPlayer = new HashSet<>(board.getPlayerPositions().get(player));
            HashSet<BoardField> tempTargetPlayer = new HashSet<>(board.getPlayerPositions().get(targetPlayer));

            board.getPlayerPositions().get(player).clear();
            for (BoardField field : tempTargetPlayer) {
                board.getPlayerPositions().get(player).add(field);
                field.setInteger(player);
            }

            board.getPlayerPositions().get(targetPlayer).clear();
            for (BoardField field : tempCurrentPlayer) {
                board.getPlayerPositions().get(targetPlayer).add(field);
                field.setInteger(targetPlayer);
            }

            // 1. Alle Steine vom aktuellen Spieler speichern
            // 1.2 Positionen löschen
            // 2. targetPlayer
        }
    },

    EXPANSION(FieldState.BLOCKED, 'x', 0) {
        @Override
        public void run(BoardManager boardManager, int player) {

        }
    },

    BONUS(FieldState.FREE, 'b', 20) {
        @Override
        public void run(BoardManager boardManager, int player) {
            // DEFAULT CURRENTLY GET EXTRA BOMB
            boardManager.getBoard().increaseBombCount();
        }
    },

    PLAYER(FieldState.BLOCKED, 'd', 0) {
        @Override
        public void run(BoardManager boardManager, int player) {

        }
    };

    private final FieldState fieldState;
    private char symbol;
    private int serverByte;

    public abstract void run(BoardManager boardManager, int player);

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
