package de.oth.map;

import de.oth.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Graph {

    private final Map map;
    private final java.util.Map<Node, List<Node>> graph;

    public Graph(Map map, int playerId) {
        this.map = map;
        this.graph = new HashMap<>();
        build(7, 7, "above");

        /* initialize graph  */
        for (int row = 0; row < map.getWidth(); row++) {
            for (int column = 0; column < map.getHeight(); column++) {
                char character = map.getCharacterAt(row, column);

                if (map.isPlayerAt(playerId, row, column)) {

                    // Up
                    /*if (row > 0 && map.getCharacterAt(row - 1, column) != '-' && map.getCharacterAt(row - 1, column) != '0') {
                       addEdge(row, column, row - 1, column);
                    }*/

                }
            }
        }
    }

    public void build(int row, int column, String direction) {
        System.out.println("init: " + map.getCharacterAt(row, column));

        switch (direction) {
            case "above":
                if (map.getCharacterAt(row, column) == '0') {
                    System.out.println("found free position at (" + row + ", " + column + ")");
                    break;
                }

                if (map.getCharacterAt(row, column) == '-') {
                    System.out.println("Error Wall above!");
                    break;
                }

                if (map.isEnemy(1, row, column)) {
                    System.out.println("Player " + map.getCharacterAt(row, column) + " above");
                }

                System.out.println("checking above position (" + row + ", " + column + ") = " + map.getCharacterAt(row, column));

                build(row - 1, column, "above");
                break;
            default:
                break;
        }
    }

    public void printGraphEdges() {
        for (java.util.Map.Entry<Node, List<Node>> entry : this.graph.entrySet()) {
            System.out.print("(" + entry.getKey().x + ", " + entry.getKey().y + ") -> (");
            for (Node node : entry.getValue()) {
                System.out.print(node.x + ", " + node.y + ") | " + map.getCharacterAt(node.x, node.y) + " -> " + map.getCharacterAt(entry.getKey().x, entry.getKey().y));
            }
            System.out.println(" ");
        }
    }

    public void addEdge(int x1, int y1, int x2, int y2) {
        Node node1 = new Node(x1, y1);
        Node node2 = new Node(x2, y2);

        graph.computeIfAbsent(node1, k -> new ArrayList<>()).add(node2);
        graph.computeIfAbsent(node2, k -> new ArrayList<>()).add(node1);
    }

    public void isValidMove() { }


    public Map getMap() {
        return map;
    }

    public java.util.Map<Node, List<Node>> getGraph() {
        return graph;
    }
}
