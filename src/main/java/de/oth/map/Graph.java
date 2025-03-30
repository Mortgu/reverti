package de.oth.map;

import java.util.*;

public class Graph {

    private final Board map;
    private final Map<Node, List<Node>> graph;

    public Graph(Board map, int playerId) {
        this.map = map;
        this.graph = new HashMap<>();

        /*
         * @param row = y;
         * @param column = x;
         */
        for (int row = 0; row < map.getRows(); row++) {
            for (int column = 0; column < map.getColumns(); column++) {
                if (map.isPlayerAt(playerId, row, column)) {
                    //System.out.println("Player " + playerId + " at position (" + (column) + ", " + (row) + ")");
                    checkSurrounding(playerId, row, column);
                }
            }
        }
    }

    private void checkSurrounding(int playerId, int row, int column) {
        // Up
        if (row > 0 && map.isEnemy(playerId, row - 1, column)) {
            for (int y = row; y > 0; y--) {
                if (map.isWall(y, column)) break;
                if (map.isEmpty(y, column)) {
                    addEdge(column, row, column, y);
                    break;
                }
            }
        }

        // Down
        if (row < map.getRows() && map.isEnemy(playerId, row + 1, column)) {
            for (int y = row; y < map.getRows(); y++) {
                if (map.isWall(y, column)) break;
                if (map.isEmpty(y, column)) {
                    addEdge(column, row, column, y);
                    break;
                }
            }
        }

        // Left
        if (column > 0 && map.isEnemy(playerId, row, column - 1)) {
            for (int x = column; x > 0; x--) {
                if (map.isWall(row, x)) break;
                if (map.isEmpty(row, x)) {
                    addEdge(column, row, x, row);
                    break;
                }
            }
        }

        // Right
        if (column < map.getColumns() && map.isEnemy(playerId, row, column + 1)) {
            for (int x = column; x <= map.getColumns(); x++) {
                if (map.isWall(row, x)) break;
                if (map.isEmpty(row, x)) {
                    addEdge(column, row, x, row);
                    break;
                }
            }
        }

        // Up Left
        if (row > 0 && column > 0 && map.isEnemy(playerId, row - 1, column - 1)) {
            int x = column, y = row;
            int steps = Math.min(row + 1, column + 1);

            for (int i = 0; i < steps; i++) {
                if (map.isWall(y, x)) break;
                if (map.isEmpty(y, x)) {
                    addEdge(column, row, x, y);
                    break;
                }
                x--;
                y--;
            }
        }

        // Down Left
        if (row < map.getRows() - 1 && column > 0 && map.isEnemy(playerId, row + 1, column - 1)) {
            int x = column, y = row;
            int steps = Math.min(map.getRows() - row, column + 1);

            for (int i = 0; i < steps; i++) {
                if (map.isWall(y, x)) break;
                if (map.isEmpty(y, x)) {
                    addEdge(column, row, x, y);
                    break;
                }
                x--;
                y++;
            }
        }

        // Up Right
        if (row > 0 && column < map.getColumns() - 1 && map.isEnemy(playerId, row - 1, column + 1)) {
            int x = column, y = row;
            int steps = Math.min(row + 1, map.getColumns() - column);

            for (int i = 0; i < steps; i++) {
                if (map.isWall(y, x)) break;
                if (map.isEmpty(y, x)) {
                    addEdge(column, row, x, y);
                    break;
                }
                x++;
                y--;
            }
        }

        // Down Right
        if (row < map.getRows() - 1 && column < map.getColumns() - 1 && map.isEnemy(playerId, row + 1, column + 1)) {
            int x = column, y = row;
            int steps = Math.min(map.getRows() - row, map.getColumns() - column);

            for (int i = 0; i < steps; i++) {
                if (map.isWall(y, x)) break;
                if (map.isEmpty(y, x)) {
                    addEdge(column, row, x, y);
                    break;
                }
                x++;
                y++;
            }
        }
    }

    public void printGraphEdges() {
        for (Map.Entry<Node, List<Node>> entry : graph.entrySet()) {
            System.out.println(entry.getKey() + " -> " + String.valueOf(entry.getValue()));
        }
    }

    private void addEdge(int x1, int y1, int x2, int y2) {
        Node node1 = new Node(x1, y1);
        Node node2 = new Node(x2, y2);

        graph.computeIfAbsent(node1, k -> new ArrayList<>()).add(node2);
        //graph.computeIfAbsent(node2, k -> new ArrayList<>()).add(node1);
    }

    public Board getMap() {
        return map;
    }

    public java.util.Map<Node, List<Node>> getGraph() {
        return graph;
    }
}
