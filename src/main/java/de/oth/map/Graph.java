package de.oth.map;

import java.util.*;
import java.util.Map;

public class Graph {

    private final Board board;
    private final Map<Node, Set<Node>> graph;

    public Graph(Board map) {
        this.board = map;
        this.graph = new HashMap<>();

        initialize();
    }

    private void initialize() {
        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                if (board.isPlayerAt(board.getPlayerId(), row, column)) {
                    graph.computeIfAbsent(new Node(column, row), k -> new HashSet<>());
                    checkSurrounding(row, column);
                }
            }
        }
    }

    private void checkSurrounding(int row, int column) {
        for (int i = 0; i <= 7; i++)
            checkDirection(board.getPlayerId(), row, column, directionToDelta(i));
    }

    private int[] directionToDelta(int direction) {
        int rowDelta = 0, columnDelta = 0;

        switch (direction) {
            case 0: rowDelta = -1; break;
            case 1: rowDelta = -1; columnDelta = 1; break;
            case 2: columnDelta = 1; break;
            case 3: rowDelta = 1; columnDelta = 1; break;
            case 4: rowDelta = 1; break;
            case 5: rowDelta = 1; columnDelta = -1; break;
            case 6: columnDelta = -1; break;
            case 7: rowDelta = -1; columnDelta = -1; break;
        }

        return new int[] { rowDelta, columnDelta };
    }

    private void checkDirection(int playerId, int row, int column, int[] direction) {
        int[] newDirection = direction;
        int newRow = row + direction[0];
        int newColumn = column + direction[1];

        if (isValidPosition(newRow, newColumn) && board.isEnemyOf(playerId, newRow, newColumn)) {
            while (isValidPosition(newRow , newColumn)) {
              

                System.out.println("Wir sind auf (" + newColumn + ", " + newRow + ") in richtung " + deltaToDirection(direction) + " unterwegs!");

                //if (board.isWall(newRow, newColumn) || board.isEmpty(newRow - direction[0], newColumn - direction[1])) break;
                if (board.isEmpty(newRow, newColumn)) {
                    addEdge(column, row, newColumn, newRow);
                }

                if (board.isEnemyOf(playerId, newRow, newColumn)) System.out.println("Enemy at (" + newColumn + ", " + newRow + ") ");
                if (board.isPlayerAt(playerId, newRow, newColumn) || board.isWall(newRow, newColumn)) return;

                //System.out.println(deltaToDirection(direction) + " -> " + deltaToDirection(invertDeltaDirection(direction)));
                newRow += direction[0];
                newColumn += direction[1];
                //System.out.println(deltaToDirection(invertDeltaDirection(direction)));
                if (board.hasTransition(newRow, newColumn, deltaToDirection(direction))) {
                    if (board.isEmpty(newRow, newColumn)) {
                        addEdge(column, row, newColumn, newRow);
                    }
    
                    if (board.isEnemyOf(playerId, newRow, newColumn)) System.out.println("Enemy at (" + newColumn + ", " + newRow + ") ");
                    if (board.isPlayerAt(playerId, newRow, newColumn) || board.isWall(newRow, newColumn)) return;

                    int transitionKey = board.getTransition(newRow, newColumn, deltaToDirection(direction));
                    int[] transitionField = board.transitionKeyToCoordinates(transitionKey);

                    System.out.println("Transition found from ... to " + Arrays.toString(board.transitionKeyToCoordinates(board.getTransition(newRow, newColumn, deltaToDirection(direction)))));

                    newRow = transitionField[1];
                    newColumn = transitionField[0];
                    direction = invertDeltaDirection(directionToDelta(transitionField[2]));

                    System.out.println("jump to (" + newColumn + ", " + newRow + ") changed direction to " + Arrays.toString(direction));
                }
            }
        }
    }

    private int[] invertDeltaDirection(int[] deltaDirection) {
        return Arrays.stream(deltaDirection).map(e -> e * (-1)).toArray();
    }

    private int deltaToDirection(int[] deltaDirection) {
        String deltaDirectionString = Arrays.toString(deltaDirection);
        return switch (deltaDirectionString) {
            case "[-1, 0]" -> 0; // UP
            case "[-1, 1]" -> 1; // UP RIGHT
            case "[0, 1]" -> 2; // RIGHT
            case "[1, 1]" -> 3; // DOWN RIGHT
            case "[1, 0]" -> 4; // DOWN
            case "[1, -1]" -> 5; // DOWN LEFT
            case "[0, -1]" -> 6; // LEFT
            case "[-1, -1]" -> 7; // UP LEFT
            default -> -1;
        };
    }

    private boolean isValidPosition(int row, int column) {
        if (board.isWall(row, column)) return false;
        return row >= 0 && row < board.getRows() && column >= 0 && column < board.getColumns();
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

    public Board getBoard() {
        return board;
    }

    public Map<Node, Set<Node>> getGraph() {
        return graph;
    }
}
