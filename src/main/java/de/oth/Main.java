package de.oth;

import de.oth.board.Graph;

import java.util.Scanner;

import de.oth.board.Board;

public class Main {

    private static final int playerId = 1;

    public static Graph graph;

    public static void main(String[] args) {
        Board board = new Board("./maps/initialMaps/boeseMap08.map", playerId);
        graph = new Graph(board);

        System.out.println(board.getTransitions());
        board.print();
        System.out.println("---- Allowed Moves ----- ");
        System.out.println(graph.getAllowedMoves());
        System.out.println("---- Current Paths ----- ");
        graph.printEdges(graph.getPaths());

        Scanner scanner = new Scanner(System.in);
        System.out.print("Wo willst du hinsetzen? [x y] > ");
        String input = scanner.nextLine();
        String[] coordinates = input.split(" ");
        int x = Integer.parseInt(coordinates[0]);
        int y = Integer.parseInt(coordinates[1]);

        graph.makeMove(x, y);

        //System.out.println(board.getTransitions());
        //board.print();
        //graph.printEdges(graph.getGraph());
        //System.out.println("paths: ");
        //graph.printEdges(graph.getPaths());
    }
}
