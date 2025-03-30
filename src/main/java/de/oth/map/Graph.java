package de.oth.map;

import java.util.*;

public class Graph {

    private final Board map;
    private final Map<Node, Set<Node>> graph;

    public Graph(Board map, int playerId) {
        this.map = map;
        this.graph = new HashMap<>();

        for (int row = 0; row < map.getRows(); row++) {
            for (int column = 0; column < map.getColumns(); column++) {
                if (map.isPlayerAt(playerId, row, column)) {
                    checkSurrounding(playerId, row, column);
                }

                if (map.isExpansionStone(row, column))
                    this.addEdge(column, row, column, row);
            }
        }
    }

    private void checkSurrounding(int playerId, int row, int column) {
        checkDirection(playerId, row, column, -1, 0); // Up
        checkDirection(playerId, row, column, 1, 0);  // Down
        checkDirection(playerId, row, column, 0, -1); // Left
        checkDirection(playerId, row, column, 0, 1);  // Right
        checkDirection(playerId, row, column, -1, -1); // Up Left
        checkDirection(playerId, row, column, 1, -1);  // Down Left
        checkDirection(playerId, row, column, -1, 1);  // Up Right
        checkDirection(playerId, row, column, 1, 1);   // Down Right
    }

    private void checkDirection(int playerId, int row, int column, int rowDelta, int columnDelta) {
        int newRow = row + rowDelta;
        int newColumn = column + columnDelta;

        if (isValidPosition(newRow, newColumn) && map.isEnemy(playerId, newRow, newColumn)) {
            while (isValidPosition(newRow + rowDelta, newColumn + columnDelta)) {
                newRow += rowDelta;
                newColumn += columnDelta;

                if (map.isWall(newRow, newColumn) || map.isEmpty(newRow - rowDelta, newColumn - columnDelta)) break;
                if (map.isEmpty(newRow, newColumn) || map.isEnemy(playerId, newRow, newColumn)) {
                    addEdge(column, row, newColumn, newRow);
                }
            }
        }
    }

    private boolean isValidPosition(int row, int column) {
        return row >= 0 && row < map.getRows() && column >= 0 && column < map.getColumns();
    }

    public void printGraphEdges() {
        for (Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            System.out.println(entry.getKey() + " -> " + String.valueOf(entry.getValue()));
        }
    }

    private void addEdge(int x1, int y1, int x2, int y2) {
        Node node1 = new Node(x1, y1);
        Node node2 = new Node(x2, y2);

        graph.computeIfAbsent(node1, k -> new HashSet<>()).add(node2);
        //graph.computeIfAbsent(node2, k -> new HashSet<>()).add(node1);
    }

    public Board getMap() {
        return map;
    }

    public Map<Node, Set<Node>> getGraph() {
        return graph;
    }
}
