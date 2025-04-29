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
        public void run(Board board) {

        }
    },

    WALL(FieldState.BLOCKED, '-', 0){
        @Override
        public void run(Board board) {

        }
    },

    INVERSION(FieldState.FREE, 'i', 0) {
        @Override
        public void run(Board board) {
            System.out.println("inverse!");
            BoardManager boardManager = Main.getBoardManager();
            int playerCount = boardManager.getPlayerCount();

            Map<BoardField, Integer> fieldToNewPlayerId = new HashMap<>();

            for (int currentPlayerId = 1; currentPlayerId <= playerCount; currentPlayerId++) {
                int targetPlayerId = (currentPlayerId % playerCount) + 1;

                HashSet<BoardField> currentStones = boardManager.getPlayerPosition(currentPlayerId);
                for (BoardField field : currentStones) {
                    fieldToNewPlayerId.put(field, targetPlayerId);
                }
            }

            for (Map.Entry<BoardField, Integer> entry : fieldToNewPlayerId.entrySet()) {
                BoardField field = entry.getKey();
                int newPlayerId = entry.getValue();
                board.get(field.getRow(), field.getColumn()).setCharacter((char) ('0' + newPlayerId));
            }
        }
    },

    CHOICE(FieldState.FREE, 'c', 1) {
        @Override
        public void run(Board board) {
            BoardManager boardManager = Main.getBoardManager();

            // DEFAULT SWITCH WITH NEXT PLAYER
            setServerByte((boardManager.getPlayerIdentifier() % boardManager.getPlayerCount()) + 1);
        }
    },

    EXPANSION(FieldState.BLOCKED, 'x', 0) {
        @Override
        public void run(Board board) {

        }
    },

    BONUS(FieldState.FREE, 'b', 20) {
        @Override
        public void run(Board board) {
            // DEFAULT CURRENTLY GET EXTRA BOMB
            Main.getBoardManager().increaseBombCount();
        }
    },

    PLAYER(FieldState.BLOCKED, 'd', 0) {
        @Override
        public void run(Board board) {

        }
    };

    private final FieldState fieldState;
    private char symbol;
    private int serverByte;

    public abstract void run(Board board);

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
