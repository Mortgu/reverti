package de.oth;

import de.oth.player.Player;
import de.oth.utils.playerStone;
import de.oth.map.Graph;

import java.util.Scanner;

import de.oth.map.Board;

public class Main {

    private static final int playerId = 1;

    private static Board board;
    public static Graph graph;

    public static void main(String[] args) {
        board = new Board("./maps/initialMaps/boeseMap01.map", playerId);
        graph = new Graph(board);
        
        board.printMap();
        graph.printGraphEdges();

        Scanner scanner = new Scanner(System.in);
        System.out.print("Wo willst du hinsetzen? [x y] > "); 
        String input = scanner.nextLine();
        String[] coordinates = input.split(" ");
        int x = Integer.parseInt(coordinates[0]);
        int y = Integer.parseInt(coordinates[1]);

        graph.makeMove(y, x);
        
        System.out.println(graph.isAllowedMove(y, x));
        board.printMap();
        graph.printGraphEdges();
    }
}
