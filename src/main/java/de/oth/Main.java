package de.oth;

import de.oth.map.Graph;
import de.oth.map.Board;

public class Main {

    public static Graph graph;

    public static void main(String[] args) {
        graph = new Graph(new Board("/home/oskar/programming/WPM/maps/initialMaps/map1_oskar.map"), 2);
        graph.printGraphEdges();
    }

}