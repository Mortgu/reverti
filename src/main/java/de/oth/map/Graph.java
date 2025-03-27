package de.oth.map;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Graph {

    private final java.util.Map<Node, List<Node>> graph;

    public Graph(Map map) {
        this.graph = new HashMap<>();

        /* initialize graph */
        for (int row = 0; row < map.getWidth(); row++) {
            for (int column = 0; column < map.getHeight(); column++) {
                if (map.getCharacterAt(row, column) != '-') {
                    // Above
                    if (row > 0 && map.getCharacterAt(row - 1, column) != '-')
                        addEdge(row, column, row - 1, column);

                    // Down
                    if (row < map.getRows() - 1 && map.getCharacterAt(row + 1, column) != '-')
                        addEdge(row, column, row + 1, column);

                    // Left
                    if (column > 0 && map.getCharacterAt(row, column - 1) != '-')
                        addEdge(row, column, row, column - 1);

                    // Right
                    if (column < map.getColumns() - 1 && map.getCharacterAt(row, column + 1) != '-')
                        addEdge(row, column, row, column  + 1);

                    // Diagonal top right
                    if (row > 0 && map.getCharacterAt(row - 1, column + 1) != '-')
                        addEdge(row, column, row - 1, column + 1);

                    // Diagonal top left
                    if (row > 0 && column > 0 && map.getCharacterAt(row - 1, column - 1) != '-')
                        addEdge(row, column, row - 1, column - 1);

                    // Diagonal bottom right
                    if (column > 0 && row > 0 && map.getCharacterAt(row + 1, column + 1) != '-')
                        addEdge(row, column, row + 1, column + 1);

                    // Diagonal bottom left
                    if (column > 0 && row > 0 && map.getCharacterAt(row + 1, column - 1) != '-')
                        addEdge(row, column, row + 1, column - 1);
                }
            }
        }
    }

    public void printGraphEdges() {
        for (java.util.Map.Entry<Node, List<Node>> entry : this.graph.entrySet()) {
            System.out.print("(" + entry.getKey().x + ", " + entry.getKey().y + ") -> (");
            for (Node node : entry.getValue()) {
                System.out.print(node.x + ", " + node.y + ")");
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

}
