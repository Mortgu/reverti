package de.oth.board;

import de.oth.map.Node;

import java.util.*;

public class Graph {

    private final Board board;
    private final Map<Node, Set<Node>> graph;
    private final Map<Node, Set<Node>> paths;

    public Graph(Board board) {
        this.board = board;
        this.graph = new HashMap<>();
        this.paths = new HashMap<>();

        initializeGraph();
    }

    private void initializeGraph() {
        for (int y = 0; y < board.getRows(); y++) {
            for (int x = 0; x < board.getColumns(); x++) {
                if (board.isPlayerAt(x, y)) {
                    //graph.computeIfAbsent(new Node(x, y), k -> new HashSet<>());
                    checkSurrounding(x, y, false);
                }
            }
        }

        //printEdges(this.getPaths());
    }

    /* Check functions */
    private void checkSurrounding(int x, int y, boolean dye) {
        //buildGraph(x, y, directionToDelta(6));
        //buildGraph(x, y, directionToDelta(5));

        for (int i = 0; i < 8; i++) {
            buildGraph(x, y, directionToDelta(i));
        }
    }

    /* Returns a HasMap with all Nodes that were visited */
    private void buildGraph(int x, int y, int[] direction) {
        if (!board.isEnemy(x + direction[0], y + direction[1])) return;
        if (!board.isInsideBoard(x + direction[0], y + direction[1])) return;

        Set<Node> visitedNodes = new HashSet<>();
        int next_x = x + direction[0];
        int next_y = y + direction[1];

        while (board.isEnemy(next_x, next_y) && board.isInsideBoard(next_x, next_y)) {
            if (board.isPlayerAt(next_x + direction[0], next_y + direction[1]) || board.isPlayerAt(next_x, next_y)) {
                visitedNodes.remove(new Node(next_x, next_y));
                break;
            }

            if (!visitedNodes.isEmpty() && board.getOverwriteStoneCount() > 0) {
                addEdge(x, y, next_x, next_y);
                getPaths().computeIfAbsent(new Node(next_x, next_y), k -> new HashSet<>()).addAll(visitedNodes);
            }
            visitedNodes.add(new Node(next_x, next_y));

            if (board.hasTransition(next_x, next_y, deltaToDirection(direction))) {
                int transition = board.getTransition(next_x, next_y, deltaToDirection(direction));
                int[] coordinates = board.transitionKeyToCoordinates(transition);

                if (next_x != coordinates[0] || next_y != coordinates[1]) {
                    next_x = coordinates[0];
                    next_y = coordinates[1];
                    direction = invertDeltaDirection(directionToDelta(coordinates[2]));
                }

                if (board.isFieldType(x, y, '0') || board.isFieldType(next_x, next_y, 'i') ||
                        board.isFieldType(next_x, next_y, 'c') || board.isFieldType(next_x, next_y, 'x') || board.isFieldType(next_x, next_y, 'b')) {
                    addEdge(x, y, next_x, next_y);
                    getPaths().computeIfAbsent(new Node(next_x, next_y), k -> new HashSet<>()).addAll(visitedNodes);
                }

                if (board.isEnemy(next_x, next_y)) {
                    visitedNodes.add(new Node(next_x, next_y));

                    if (board.getOverwriteStoneCount() > 0) {
                        addEdge(x, y, next_x, next_y);
                        getPaths().computeIfAbsent(new Node(next_x, next_y), k -> new HashSet<>()).addAll(visitedNodes);
                    }
                }
                //visitedNodes.clear();
            }

            next_x += direction[0];
            next_y += direction[1];
        }
        if (!board.isInsideBoard(next_x, next_y)) {
            return;
        }

        /*  */
        if (board.isFieldType(next_x, next_y, '0') || board.isFieldType(next_x, next_y, 'i') ||
                board.isFieldType(next_x, next_y, 'c') || board.isFieldType(next_x, next_y, 'x') || board.isFieldType(next_x, next_y, 'b')) {
            addEdge(x, y, next_x, next_y);
            getPaths().computeIfAbsent(new Node(next_x, next_y), k -> new HashSet<>()).addAll(visitedNodes);
        }
    }

    public void makeMove(int x, int y) {
        if (!isAllowedMove(x, y)) {
            System.out.println("Invalid move to " + new Node(x, y));
            return;
        }

        Field field = Field.getType(board.getFieldType(x, y));
        if (field != null) field.run(board);

        board.setField(x, y, (char) ('0' + board.getPlayerIdentifier()));
        Node node = new Node(x, y);

        // Remove all edges to this stone
        removeEdgeTo(x, y);

        // If a new stone is placed we need to check every direction of that new stone.
        checkSurrounding(x, y, true);

        getPaths().get(new Node(x, y)).forEach(entry -> {
            board.setField(entry.getX(), entry.getY(), (char) ('0' + board.getPlayerIdentifier()));
        });

        for (Map.Entry<Node, Set<Node>> entry : getGraph().entrySet()) {
            if (entry.getValue().contains(node)) {
                entry.getValue().forEach(k -> {
                    //        board.setField(k.getX(), k.getY(), (char) ('0' + board.getPlayerIdentifier()));
                });
            }
        }

        board.print();
    }

    public boolean isAllowedMove(int x, int y) {
        for (Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            if (entry.getValue().contains(new Node(x, y))) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidPosition(int x, int y) {
        if (!board.isInsideBoard(x, y)) return false;

        return board.isFieldType(x, y, '0') ||
                board.isFieldType(x, y, 'c') ||
                board.isFieldType(x, y, 'i') ||
                board.isFieldType(x, y, 'e') ||
                board.isFieldType(x, y, 'b') ||
                board.getOverwriteStoneCount() > 0;
    }

    private void dyeBetween(int x1, int y1, int x2, int y2) {
        Node node1 = new Node(x1, y1);
        Node node2 = new Node(x2, y2);

        List<Node> nodesBetween = getNodesBetween(x1, y1, x2, y2);
        //System.out.println("Dye between " + node1 + " and " + node2 + ": " + nodesBetween);

        for (Node node : nodesBetween) {
            board.setField(node.getX(), node.getY(), (char) ('0' + board.getPlayerIdentifier()));
        }
    }

    private void dyeAllNodes(List<Node> nodes) {
        for (Node node : nodes) dyeNode(node);
    }

    private void dyeNode(Node node) {
        board.setField(node.getX(), node.getY(), (char) ('0' + board.getPlayerIdentifier()));
        removeEdgeTo(node.getX(), node.getY());
        checkSurrounding(node.getX(), node.getY(), false);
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

    private void addToPath(int x, int y) {
        if (!board.isInsideBoard(x, y))
            return;

        Node node = new Node(x, y);
        paths.computeIfAbsent(node, k -> new HashSet<>());
    }

    private void addEdge(int x1, int y1, int x2, int y2) {
        if (!board.isInsideBoard(x1, y1) || !board.isInsideBoard(x2, y2))
            return;

        Node n1 = new Node(x1, y1);
        Node n2 = new Node(x2, y2);

        graph.computeIfAbsent(n1, k -> new HashSet<>()).add(n2);
    }

    /**
     * Removes an Edge from a Node if it exists
     */
    private void removeEdge(int x1, int y1, int x2, int y2) {
        Node n1 = new Node(x1, y1);
        Node n2 = new Node(x2, y2);

        graph.computeIfAbsent(n1, k -> new HashSet<>()).remove(n2);
    }

    private void removeEdge(Map<Node, Set<Node>> graph, int x1, int y1, int x2, int y2) {
        Node n1 = new Node(x1, y1);
        Node n2 = new Node(x2, y2);

        graph.computeIfAbsent(n1, k -> new HashSet<>()).remove(n2);
    }

    public void printEdges(Map<Node, Set<Node>> graph) {
        for (Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            System.out.println(entry.getKey() + "=" + String.valueOf(entry.getValue()));
        }
    }

    public void printEdgesFor(Map<Node, Set<Node>> graph, Node node) {
        if (!graph.containsKey(node)) return;

        for (Node entry : graph.get(node)) {
            //System.out.println("printEdgesFor=" + entry);
        }
    }

    /**
     * Removes an Edge from a Node if it exists
     */
    private void removeEdgeTo(int x, int y) {
        Node node = new Node(x, y);

        for (Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            entry.getValue().remove(node);
        }
    }

    /* Helper functions */
    private int[] invertDeltaDirection(int[] deltaDirection) {
        return Arrays.stream(deltaDirection).map(e -> e * (-1)).toArray();
    }

    private int invertDeltaDirection(int direction) {
        int[] deltaDirection = invertDeltaDirection(directionToDelta(direction));
        return deltaToDirection(deltaDirection);
    }

    /**
     * Converts an integer {0...7} to delta direction array
     */
    private int[] directionToDelta(int direction) {
        int delta_x = 0, delta_y = 0;

        switch (direction) {
            case 0:
                delta_x = 0;
                delta_y = -1;
                break; // UP
            case 1:
                delta_x = 1;
                delta_y = -1;
                break; // UP RIGHT
            case 2:
                delta_x = 1;
                delta_y = 0;
                break; // RIGHT
            case 3:
                delta_x = 1;
                delta_y = 1;
                break; // DOWN RIGHT
            case 4:
                delta_x = 0;
                delta_y = 1;
                break; // DOWN
            case 5:
                delta_x = -1;
                delta_y = 1;
                break; // DOWN LEFT
            case 6:
                delta_x = -1;
                delta_y = 0;
                break; // LEFT
            case 7:
                delta_x = -1;
                delta_y = -1;
                break; // UP LEFT
        }

        //System.out.println("directionToDelta(" + delta_x + ", " + delta_y + ") ");

        return new int[]{delta_x, delta_y};
    }

    /**
     * Converts a 2 int array [x={-1, 0, 1}, y={-1, 0, 1}] into a direction single int
     */
    private int deltaToDirection(int[] deltaDirection) {
        String deltaDirectionString = Arrays.toString(deltaDirection);
        return switch (deltaDirectionString) {
            case "[0, -1]" -> 0; // UP
            case "[1, -1]" -> 1; // UP RIGHT
            case "[1, 0]" -> 2; // RIGHT
            case "[1, 1]" -> 3; // DOWN RIGHT
            case "[0, 1]" -> 4; // DOWN
            case "[-1, 1]" -> 5; // DOWN LEFT
            case "[-1, 0]" -> 6; // LEFT
            case "[-1, -1]" -> 7; // UP LEFT
            default -> -1;
        };
    }

    public static String mapDirection(int[] deltaDirection) {
        String deltaDirectionString = Arrays.toString(deltaDirection);
        return switch (deltaDirectionString) {
            case "[0, -1]" -> "UP";
            case "[1, -1]" -> "UP RIGHT";
            case "[1, 0]" -> "RIGHT";
            case "[1, 1]" -> "DOWN RIGHT";
            case "[0, 1]" -> "DOWN";
            case "[-1, 1]" -> "DOWN LEFT";
            case "[-1, 0]" -> "LEFT";
            case "[-1, -1]" -> "UP LEFT";
            default -> "Direction not found.";
        };
    }

    private String mapDirection(int direction) {
        return mapDirection(directionToDelta(direction));
    }

    public Board getBoard() {
        return board;
    }

    public Map<Node, Set<Node>> getGraph() {
        return graph;
    }

    public Map<Node, Set<Node>> getPaths() {
        return paths;
    }
}
