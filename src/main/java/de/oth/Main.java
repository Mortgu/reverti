package de.oth;

import de.oth.map.Graph;
import de.oth.map.Map;

public class Main {

    public static Graph graph;

    public static void main(String[] args) {
        graph = new Graph(new Map("./src/main/resources/map1_oskar.map"), 1);
        graph.printGraphEdges();
    }

}