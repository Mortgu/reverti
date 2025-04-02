package de.oth.board;

import de.oth.map.Node;

import java.util.*;

public class Graph {

    private final Board board;
    private final Map<Node, Set<Node>> graph;

    public Graph(Board board) {
        this.board = board;
        this.graph = new HashMap<>();

        initializeGraph();
    }

    private void initializeGraph() {
        for (int y = 0; y < board.getRows(); y++) {
            for (int x = 0; x < board.getColumns(); x++) {
                if (board.isPlayerAt(board.getPlayerIdentifier(), x, y)) {
                    graph.computeIfAbsent(new Node(x, y), k -> new HashSet<>());
                    checkSurrounding(x, y);
                }
            }
        }
    }

    /* Check functions */

    private void checkSurrounding(int x, int y) {
        for (int i = 0; i < 7; i++)
            buildGraph(x, y, directionToDelta(i));
    }

    private void buildGraph(int x, int y, int[] direction) {
        int next_x = x + direction[0];
        int next_y = y + direction[1];

        /*
         *  Check if the next field is inside the boundaries of the board and
         *  if there is an enemy stone.
         */
        if (board.isInsideBoard(next_x, next_y)
                && board.isEnemy(next_x, next_y)) {

            /*
             * Loop as long as the next field is inside boundaries, and it's not a wall, and if it's not our own stone.
             */
            while (board.isInsideBoard(next_x, next_y)
                    && board.isNotFieldType(next_x, next_y, '-')) {
                // break if we come across one of our own stones or if we hit a wall
                // TODO: Color stones between ours?
                if (board.isOurStone(next_x, next_y)) {
                    dyeBoardBetween(x, y, next_x, next_y);
                    break;
                }

                // Add an edge, if we hit a playable field after an enemy
                // playable field = empty, overwrite fields, inversion fields, choice fields, bonus fields
                if (board.isFieldType(next_x, next_y, '0') || board.isFieldType(next_x, next_y, 'c') ||
                    board.isFieldType(next_x, next_y, 'i') || board.isFieldType(next_x, next_y, 'e') ||
                board.getOverwriteStones() > 0) {
                    addEdge(x, y, next_x, next_y);
                }

                next_x = next_x + direction[0];
                next_y = next_y + direction[1];

                if (board.hasTransition(next_x, next_y, deltaToDirection(direction))) {

                }
            }
        }
    }

    public void makeMove(int x, int y) {
        if (!isAllowedMove(x, y)) {
            System.out.println("Invalid move to " + new Node(x, y));
            return;
        }
        board.setField(x, y, (char) ('0' + board.getPlayerIdentifier()));

        // Remove all edges from graph
        removeEdgeTo(x, y);

        // If a new stone is placed we need to check every direction of that new stone.
        checkSurrounding(x, y);
    }

    public boolean isAllowedMove(int x, int y) {
        for (Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            if (entry.getValue().contains(new Node(x, y))) {
                return true;
            }
        }
        return false;
    }

    private void dyeBoardBetween(int x1, int y1, int x2, int y2) {
        Node node1 = new Node(x1, y1);
        Node node2 = new Node(x2, y2);

        List<Node> nodesBetween = getNodesBetween(x1, y1, x2, y2);
        System.out.println("Dye between " + node1 + " and " + node2 + ": " + nodesBetween);

        for (Node node : nodesBetween) {
            board.setField(node.getX(), node.getY(), (char) ('0' + board.getPlayerIdentifier()));
        }
    }

    private List<Node> getNodesBetween(int x1, int y1, int x2, int y2) {
        List<Node> nodesBetween = new ArrayList<>();
        int dx = Integer.compare(x2, x1);
        int dy = Integer.compare(y2, y1);

        int x = x1 + dx;
        int y = y1 + dy;
        while (x != x2 || y != y2) {
            nodesBetween.add(new Node(x, y));
            x += dx;
            y += dy;
        }

        return nodesBetween;
    }

    /* Edge functions */

    /** Adds an Edge from a Node to existing Node */
    private void addEdge(int x1, int y1, int x2, int y2) {
        Node n1 = new Node(x1, y1);
        Node n2 = new Node(x2, y2);

        graph.computeIfAbsent(n1, k -> new HashSet<>()).add(n2);
    }

    /** Removes an Edge from a Node if it exists */
    private void removeEdge(int x1, int y1, int x2, int y2) {
        Node n1 = new Node(x1, y1);
        Node n2 = new Node(x2, y2);

        graph.computeIfAbsent(n1, k -> new HashSet<>()).remove(n2);
    }

    public void printEdges() {
        for (Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            System.out.println(entry.getKey() + " -> " + String.valueOf(entry.getValue()));
        }
    }

    /** Removes an Edge from a Node if it exists */
    private void removeEdgeTo(int x, int y) {
        Node node = new Node(x, y);

        for (Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            entry.getValue().remove(node);
        }
    }

    /* Helper functions */

    /** Converts an integer {0...7} to delta direction array */
    private int[] directionToDelta(int direction) {
        int delta_x = 0, delta_y = 0;

        switch (direction) {
            case 0: delta_y = -1; break; // UP
            case 1: delta_y = -1; delta_x = 1; break; // UP RIGHT
            case 2: delta_x = 1; break; // RIGHT
            case 3: delta_y = 1; delta_x = 1; break; // DOWN RIGHT
            case 4: delta_y = 1; break; // DOWN
            case 5: delta_y = 1; delta_x = -1; break; // DOWN LEFT
            case 6: delta_x = -1; break; // LEFT
            case 7: delta_y = -1; delta_x = -1; break; // UP LEFT
        }

        return new int[] { delta_x, delta_y };
    }

    /** Converts a 2 int array [x={-1, 0, 1}, y={-1, 0, 1}] into a direction single int */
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

    public Board getBoard() {
        return board;
    }

    public Map<Node, Set<Node>> getGraph() {
        return graph;
    }
}
