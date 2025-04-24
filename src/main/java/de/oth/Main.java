package de.oth;

import de.oth.player.Player;
import de.oth.map.Graph;
import de.oth.map.Board;

public class Main {

    private static Board board;
    public static Graph graph;

    public static void main(String[] args) {
        board = new Board("./maps/testingMaps/map2_oskar_situation.map", 1);
        graph = new Graph(board, 1);
        // graph.printGraphEdges();
        Player p = new Player(1, board);
        // p.findPlayerStones();
        // p.printPlayerStones();
        // p.findValidMoves();
        // p.printValidMoves();
        board.printMap();
        board.printInitMapRating();
        // board.situationRating();
        // board.printSituationRating();
        // board.printRatingScore();
        ;
    }
}
