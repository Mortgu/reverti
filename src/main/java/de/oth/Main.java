package de.oth;

import de.oth.player.Player;
import de.oth.map.Graph;
import de.oth.map.Board;

public class Main {

    private static Board board;
    public static Graph graph;

    public static void main(String[] args) {
        board = new Board("./maps/initialMaps/boeseMap07.map", 1);
        graph = new Graph(board);
        graph.printGraphEdges();
    }
}
