package de.oth.board;

import java.util.*;

public enum StoneType {

    EMPTY('0') {
        private int id = 0;

        @Override
        public void run(Board board) { }
        
        @Override
        public int getByte() {
            return id;
        }

        public void setByte(int id) {
            this.id = id;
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
            //boardManager.increaseBombCount();
        }

        @Override
        public int getByte() {
            return 20;
        }
    },
    CHOICE('c') {
        @Override
        public void run(Board board) {
            /*int currentPlayer, playerToSwap;
            currentPlayer = boardManager.getPlayerIdentifier();

            // We always switch with the next player;
            playerToSwap = (boardManager.getPlayerIdentifier() % boardManager.getPlayerCount()) + 1;

            if(currentPlayer == playerToSwap) {
                return;
            }

            System.out.println("player " + currentPlayer + " swaps with player " + playerToSwap);
            /*boardManager.switch2Players(currentPlayer, playerToSwap);
            boardManager.placePlayerStonesOnBoard(currentPlayer);
            boardManager.placePlayerStonesOnBoard(playerToSwap);*/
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
            //System.out.println("Inversion field!");
            //int playerCount = boardManager.getPlayerCount();

            // save the stones of the first player as they get overridden by the last one
            // but are needed by the second player
            //HashSet<Stone> temp = boardManager.getPlayerPositions().get(1);
            //HashMap<Integer, HashSet<Stone>> positions = boardManager.getPlayerPositions();
            //List<Integer> keys = new ArrayList<>(positions.keySet());
            //Collections.rotate(keys, 1);

            /*// leave out the second player in the for loop as they get set extra at the end
            for (int player = playerCount; player >= 2; player--) {
                System.out.println("setting for player " + player);
                boardManager.setPlayerStones((player % playerCount) + 1, boardManager.getPlayerStones(player));
                boardManager.getPlayerPositions().put()
            }
            boardManager.setPlayerStones(2, temp);
            for (int player = 1; player <= playerCount; player++) {
                boardManager.placePlayerStonesOnBoard(player);
            }*/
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

    StoneType(char id) {
        if (Character.isDigit(id) && Character.getNumericValue(id) > 0)
            this.id = 'p';
        else
            this.id = id;
    }

    public abstract void run(Board board);
    public abstract int getByte();

    public static StoneType getType(char id) {
        for (StoneType type : values()) {
            if (type.id == id)
                return type;
        }
        return StoneType.WALL;
    }
}
