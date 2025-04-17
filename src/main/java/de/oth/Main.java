package de.oth;

import de.oth.board.Board;
import de.oth.manager.MoveManager;

import java.util.Scanner;

public class Main {

    private static Board board;
    private static MoveManager moveManager;

    public static void main(String[] args) {
        board = new Board("./maps/evilMaps/boeseMap01.map", 1);
        moveManager = new MoveManager();

        board.printBoard();

        System.out.println("Rating ------------------");
        board.printRatingScore();
        System.out.println("-------------------------");

        System.out.println("Valid Moves -------------");
        System.out.println("(x,y)=" + moveManager.getValidPositions());
        System.out.println("-------------------------");

        System.out.println("Make Moves --------------");
        Scanner scanner = new Scanner(System.in);
        System.out.print("Set to? x y => ");

        String[] coordinates = scanner.nextLine().split(" ");
        int row = Integer.parseInt(coordinates[1]);
        int column = Integer.parseInt(coordinates[0]);

        moveManager.move(row, column, board.getPlayerIdentifier());

        System.out.println("-------------------------");

        board.printBoard();

        scanner.close();

    }

    public static Board getBoard() {
        return board;
    }

    public static MoveManager getMoveManager() {
        return moveManager;
    }
}
