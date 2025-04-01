package de.oth.map;

import java.util.*;
import java.util.Map;

public class Graph {

    private final int playerId;

    private final Board map;
    private final java.util.Map<Node, Set<Node>> graph;

    public Graph(Board map, int playerId) {
        this.playerId = playerId;
        this.map = map;
        this.graph = new HashMap<>();

        initialize();
    }

    private void initialize() {
        for (int row = 0; row < map.getRows(); row++) {
            for (int column = 0; column < map.getColumns(); column++) {
                if (map.isPlayerAt(playerId, row, column)) {
                    graph.computeIfAbsent(new Node(column, row), k -> new HashSet<>());
                    checkSurrounding(row, column);
                }
            }
        }
    }

    private void checkSurrounding(int row, int column) {
        for (int i = 0; i <= 7; i++)
            checkDirection(playerId, row, column, directionToDelta(i));
    }

    private int[] directionToDelta(int direction) {
        int rowDelta = 0, columnDelta = 0;

        switch (direction) {
            case 0:
                rowDelta = -1;
                break; // UP
            case 1:
                rowDelta = -1;
                columnDelta = 1;
                break; // UP RIGHT
            case 2:
                columnDelta = 1;
                break; // RIGHT
            case 3:
                rowDelta = 1;
                columnDelta = 1;
                break; // DOWN RIGHT
            case 4:
                rowDelta = 1;
                break; // DOWN
            case 5:
                rowDelta = 1;
                columnDelta = -1;
                break; // DOWN LEFT
            case 6:
                columnDelta = -1;
                break; // LEFT
            case 7:
                rowDelta = -1;
                columnDelta = -1;
                break; // UP LEFT
        }

        return new int[] { rowDelta, columnDelta };
    }

    private void checkDirection(int playerId, int row, int column, int[] direction) {
        int newRow = row + direction[0];
        int newColumn = column + direction[1];

        if (isValidPosition(newRow, newColumn) && map.isEnemy(playerId, newRow, newColumn)) {
            while (isValidPosition(newRow + direction[0], newColumn + direction[1])) {
                newRow += direction[0];
                newColumn += direction[1];

                if (map.isWall(newRow, newColumn) || map.isEmpty(newRow - direction[0], newColumn - direction[1])) break;
                if (map.isEmpty(newRow, newColumn)) {
                    addEdge(column, row, newColumn, newRow);
                }

                //if (map.isTransition(newRow, newColumn, deltaToDirection(Arrays.toString(direction))))
            }
        }
    }

    private int deltaToDirection(String deltaDirection) {
        switch (deltaDirection) {
            case "[-1, 0]": // UP
                return 0;
            case "[1, 0]": // DOWN
                return 1;
            case "[0, -1]": // LEFT
                return 2;
            case "[0, 1]": // RIGHT
                return 3;
            case "[-1, -1]": // UP LEFT
                return 4;
            case "[1, -1]": // DOWN LEFT
                return 5;
            case "[-1, 1]": // UP RIGHT
                return 6;
            case "[1, 1]": // DOWN RIGHT
                return 7;
            default:
                return -1;
        }
    }

    private boolean isValidPosition(int row, int column) {
        return row >= 0 && row < map.getRows() && column >= 0 && column < map.getColumns();
    }

    public void printGraphEdges() {
        for (java.util.Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            System.out.println(entry.getKey() + " -> " + String.valueOf(entry.getValue()));
        }
    }

    private void addEdge(int x1, int y1, int x2, int y2) {
        Node node1 = new Node(x1, y1);
        Node node2 = new Node(x2, y2);

        graph.computeIfAbsent(node1, k -> new HashSet<>()).add(node2);
        // graph.computeIfAbsent(node2, k -> new HashSet<>()).add(node1);
    }

    public Board getMap() {
        return map;
    }

    public Map<Node, Set<Node>> getGraph() {
        return graph;
    }

    public int getPlayerId() {
        return playerId;
    }
}
