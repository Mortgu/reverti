package de.oth.board;

import java.util.ArrayList;

import de.oth.networking.Move;

public enum Field {

    EMPTY('0') {
        @Override
        public void run(Board board, Move m) {
        }
    },
    WALL('-') {
        @Override
        public void run(Board board, Move m) {
        }
    },
    BONUS('b') {
        @Override
        public void run(Board board, Move m) {
            board.setBombCount(board.getBombCount() + 1);
        }
    },
    CHOICE('c') {
        @Override
        public void run(Board board, Move m) {
            int currentPlayer, playerToSwap;
            currentPlayer = m.getPlayerID();
            playerToSwap = m.geSpecialStoneType().getValue();
            System.out.println("player " + currentPlayer + " swaps with player " + playerToSwap);
            board.switch2Players(currentPlayer, playerToSwap);
            board.placePlayerStonesOnBoard(currentPlayer);
            board.placePlayerStonesOnBoard(playerToSwap);
        }
    },

    INVERSION('i') {

        @Override
        public void run(Board board, Move m) {
            System.out.println("Inversion field!");
            int playerCount = board.getPlayerCount();
            for (int player = 1; player <= playerCount; player++) {
                board.calculatePlayerStones(player);
            }
            // save the stones of the first player as they get overridden by the second one
            // but are needed by the last player
            ArrayList<Stone> temp = board.getPlayerStones(1);

            // leave out the last player in the for loop as they get set extra at the end
            for (int player = 1; player < playerCount; player++) {
                board.setPlayerStones(player, board.getPlayerStones((player % playerCount) + 1));
            }
            board.setPlayerStones(playerCount, temp);
            for (int player = 1; player <= playerCount; player++) {
                board.placePlayerStonesOnBoard(player);
            }
        }
    },
    EXPANSION('x') {
        @Override
        public void run(Board board, Move m) {
            System.out.println("Expansion field!");
        }
    },
    PLAYER('p') {
        @Override
        public void run(Board board, Move m) {
            System.out.println("Player/Enemy stone!");
        }
    };

    public final char id;

    Field(char id) {
        if (Character.isDigit(id) && Character.getNumericValue(id) > 0)
            this.id = 'p';
        else
            this.id = id;
    }

    public abstract void run(Board board, Move m);

    public static Field getType(char id) {
        for (Field type : values()) {
            if (type.id == id)
                return type;
        }
        return Field.EMPTY;
    }
}
