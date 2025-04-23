package de.oth.board;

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
            // when sending a message the move player number is equal to the board player
            // number
            // when receiving a message the move player number is equal to the other player
            currentPlayer = m.getPlayerID();
            playerToSwap = m.geSpecialStoneType().getValue();
            System.out.println("player " + currentPlayer + " swaps with player " + playerToSwap);
            // if (m.getPlayerID() == board.getPlayerIdentifier()) {
            // currentPlayer = board.getPlayerIdentifier();
            // playerToSwap = m.geSpecialStoneType().getValue();
            // System.out.println("sending: player " + currentPlayer + " swaps with player "
            // + playerToSwap);
            // } else {
            // currentPlayer = m.getPlayerID();
            // playerToSwap = m.geSpecialStoneType().getValue();
            // System.out.println("receiving: player " + currentPlayer + " swaps with player
            // " + playerToSwap);
            // }

            // dont swap anything if not wanting to swap anything :)
            if (currentPlayer == playerToSwap)
                return;

            for (int row = 0; row < board.getHeight(); row++) {
                for (int col = 0; col < board.getWidth(); col++) {
                    if (board.getField(row, col) == (char) (currentPlayer + '0')) {
                        // use a temporary value for the currentPlayer so that it does not
                        // get overridden in the next step
                        board.setField(row, col, 'm');
                    } else if (board.getField(row, col) == (char) (playerToSwap + '0')) {
                        board.setField(row, col, currentPlayer);
                    }
                }
            }

            for (int row = 0; row < board.getHeight(); row++) {
                for (int col = 0; col < board.getWidth(); col++) {
                    if (board.getField(row, col) == 'm') {
                        board.setField(row, col, playerToSwap);
                    }
                }
            }
        }
    },

    INVERSION('i') {

        @Override
        public void run(Board board, Move m) {
            System.out.println("Inversion field!");
            int oldPlayerId = board.getPlayerIdentifier();
            board.setPlayerIdentifier((board.getPlayerIdentifier() % board.getPlayerCount()) + 1);

            for (int row = 0; row < board.getHeight(); row++) {
                for (int column = 0; column < board.getWidth(); column++) {
                    if (board.isPlayerAt(oldPlayerId, row, column)) {
                        board.setField(row, column, board.getPlayerIdentifier());
                    }
                }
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
