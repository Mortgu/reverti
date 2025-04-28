package de.oth.board;

import java.util.ArrayList;

public enum Field {

    EMPTY('0') {
        @Override
        public void run(Board board) { }
        
        @Override
        public int getByte() {
            return 0;
        }
    },
    WALL('-') {
        @Override
        public void run(Board board) { }

        @Override
        public int getByte() {
            return 0;
        }
    },
    BONUS('b') {
        @Override
        public void run(Board board) {
            board.setBombCount(board.getBombCount() + 1);
        }

        @Override
        public int getByte() {
            return 20;
        }
    },
    CHOICE('c') {
        @Override
        public void run(Board board) {
            int currentPlayer, playerToSwap;
            currentPlayer = board.getPlayerIdentifier();

            // We always switch with the next player;
            playerToSwap = (board.getPlayerIdentifier() % board.getPlayerCount()) + 1;

            if(currentPlayer == playerToSwap) {
                return;
            }

            System.out.println("player " + currentPlayer + " swaps with player " + playerToSwap);
            board.switch2Players(currentPlayer, playerToSwap);
            board.placePlayerStonesOnBoard(currentPlayer);
            board.placePlayerStonesOnBoard(playerToSwap);
        }

        @Override
        public int getByte() {
            return 1;
        }
    },

    INVERSION('i') {

        @Override
        public void run(Board board) {
            // shift all player numbers to the right by 1
            System.out.println("Inversion field!");
            int playerCount = board.getPlayerCount();
            board.calculateAllPlayerStones();

            // save the stones of the first player as they get overridden by the last one
            // but are needed by the second player
            ArrayList<Stone> temp = board.getPlayerStones(1);

            // leave out the second player in the for loop as they get set extra at the end
            for (int player = playerCount; player >= 2; player--) {
                System.out.println("setting for player " + player);
                board.setPlayerStones((player % playerCount) + 1, board.getPlayerStones(player));
            }
            board.setPlayerStones(2, temp);
            for (int player = 1; player <= playerCount; player++) {
                board.placePlayerStonesOnBoard(player);
            }
        }

        @Override
        public int getByte() {
            return 0;
        }
    },
    EXPANSION('x') {
        @Override
        public void run(Board board) {
            System.out.println("Expansion field!");
        }

        @Override
        public int getByte() {
            return 0;
        }
    },
    PLAYER('p') {
        @Override
        public void run(Board board) {
            System.out.println("Player/Enemy stone!");
        }

        @Override
        public int getByte() {
            return 0;
        }
    };

    public final char id;

    Field(char id) {
        if (Character.isDigit(id) && Character.getNumericValue(id) > 0)
            this.id = 'p';
        else
            this.id = id;
    }

    public abstract void run(Board board);
    public abstract int getByte();

    public static Field getType(char id) {
        for (Field type : values()) {
            if (type.id == id)
                return type;
        }
        return Field.WALL;
    }
}
