package de.oth.board;

import java.util.Scanner;

public enum Field {

    EMPTY('0') {
        @Override
        public void run(Board board) {
        }
    },
    WALL('-') {
        @Override
        public void run(Board board) {
        }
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
            scanner.close();
        }
    },
    CHOICE('c') {
        @Override
        public void run(Board board) {
            int oldPlayerId = board.getPlayerIdentifier();

            Scanner scanner = new Scanner(System.in);
            System.out.print("Welcher Spieler möchten Sie sein? (1..." + board.getPlayerCount() + ") > ");
            String input = scanner.nextLine().trim().split(" ")[0];
            scanner.close();
            int newPlayerId = Integer.parseInt(input);
            board.setPlayerIdentifier(newPlayerId);

            for (int row = 0; row < board.getRows(); row++) {
                for (int column = 0; column < board.getColumns(); column++) {
                    if (board.isPlayerAt(oldPlayerId, row, column)) {
                        board.setField(row, column, (char) ('0' + board.getPlayerIdentifier()));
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

            for (int row = 0; row < board.getRows(); row++) {
                for (int column = 0; column < board.getColumns(); column++) {
                    if (board.isPlayerAt(oldPlayerId, row, column)) {
                        board.setField(row, column, board.getPlayerIdentifier());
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
        else
            this.id = id;
    }

    public abstract void run(Board board);

    public static Field getType(char id) {
        for (Field type : values()) {
            if (type.id == id)
                return type;
        }
        return Field.EMPTY;
    }
}
