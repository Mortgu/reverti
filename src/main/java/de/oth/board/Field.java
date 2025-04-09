package de.oth.board;

import java.util.Scanner;

public enum Field {

    EMPTY('0') {
        @Override
        public void run(Board board) { }
    },
    WALL('-') {
        @Override
        public void run(Board board) { }
    },
    BONUS('b') {
        @Override
        public void run(Board board) {
            Scanner scanner = new Scanner(System.in);
            System.out.print("Choose between +1 bomb (b) or +1 expansion stone (e) > ");
            String input = scanner.nextLine().trim().split(" ")[0];

            switch (input) {
                case "b":
                case "bomb":
                    board.setBombCount(board.getBombCount() + 1);
                    System.out.println("You gained +1 bomb!");
                    break;
                case "e":
                case "expansion":
                    board.setOverwriteStoneCount(board.getOverwriteStoneCount() + 1);
                    System.out.println("You gained +1 overwrite stone!");
                    break;
                default:
                    board.setBombCount(board.getBombCount() + 1);
                    System.out.println("Wrong input! You gained +1 bomb!");
                    break;
            }
        }
    },
    CHOICE('c') {
        @Override
        public void run(Board board) {
            int oldPlayerId = board.getPlayerIdentifier();

            Scanner scanner = new Scanner(System.in);
            System.out.print("Welcher Spieler möchten Sie sein? (1..." + board.getPlayerCount() + ") > ");
            String input = scanner.nextLine().trim().split(" ")[0];

            int newPlayerId = Integer.parseInt(input);
            board.setPlayerIdentifier(newPlayerId);

            for (int y = 0; y < board.getRows(); y++) {
                for (int x = 0; x < board.getColumns(); x++) {
                    if (board.isPlayerAt(oldPlayerId, x, y)) {
                        board.setField(x, y, (char) ('0' + board.getPlayerIdentifier()));
                    }
                }
            }
        }
    },
    INVERSION('i') {
        @Override
        public void run(Board board) {
            System.out.println("Inversion field!");
            int oldPlayerId = board.getPlayerIdentifier();
            board.setPlayerIdentifier((board.getPlayerIdentifier() % board.getPlayerCount()) + 1);

            for (int y = 0; y < board.getRows(); y++) {
                for (int x = 0; x < board.getColumns(); x++) {
                    if (board.isPlayerAt(oldPlayerId, x, y)) {
                        board.setField(x, y, (char) ('0' + board.getPlayerIdentifier()));
                    }
                }
            }
        }
    },
    EXPANSION('x') {
        @Override
        public void run(Board board) {
            System.out.println("Expansion field!");
        }
    },
    PLAYER('p') {
        @Override
        public void run(Board board) {
            System.out.println("Player/Enemy stone!");
        }
    };

    public final char id;

    Field(char id) {
        if (Character.isDigit(id) && Character.getNumericValue(id) > 0)
            this.id = 'p';
        else this.id = id;
    }

    public abstract void run(Board board);

    public static Field getType(char id) {
        for (Field type : values()) {
            if (type.id == id) return type;
        }
        return null;
    }
}
