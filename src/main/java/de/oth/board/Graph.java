package de.oth.board;

import de.oth.map.Node;
import de.oth.utils.BoardUtilities;

import java.util.*;

import static de.oth.utils.BoardUtilities.deltaToDirection;
import static de.oth.utils.BoardUtilities.directionToDelta;

public class Graph {

    private final Board board;
    private final Map<Node, Set<Node>> graph;
    private final Map<Node, Set<Node>> paths;
    private final Set<Node> allowedMoves;


    public Graph(Board board) {
        this.board = board;
        this.graph = new HashMap<>();
        this.paths = new HashMap<>();
        this.allowedMoves = new HashSet<>();

        initializeGraph();
    }

    // TODO: Ineffizent!!
    private void initializeGraph() {
        for (int y = 0; y < board.getRows(); y++) {
            for (int x = 0; x < board.getColumns(); x++) {
                if (board.isPlayerAt(x, y)) checkSurrounding(x, y);
                if (board.isFieldType(x, y, 'x')) {
                  //  allowedMoves.add(new Node(x, y));
                }
            }
        }
    }

    /* Check functions */
    private void checkSurrounding(int x, int y) {
        for (int i = 0; i < 8; i++) {
            int[] deltaDirection = directionToDelta(i);
            Path path = buildGraph(x, y, deltaDirection);

            System.out.println(path);
            if (path.getDestination() != null && !path.getNodes().isEmpty()) {
                paths.computeIfAbsent(path.getDestination(), k -> new HashSet<>()).addAll(path.getNodes());
                allowedMoves.add(path.getDestination());
            }
        }
    }

    Path buildGraph(int x, int y, int[] deltaDirection) {
        int direction = deltaToDirection(deltaDirection);

        HashSet<Node> visitedNodes = new HashSet<>();
        Path result = new Path(visitedNodes, null);

        // Check for transitions
        if (board.hasTransition(x, y, deltaDirection)) {
            int transition = board.getTransition(x, y, direction);
            int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

            int dest_x = destinationCoordinates[0];
            int dest_y = destinationCoordinates[1];
            int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

            Path subpath = buildGraph(dest_x, dest_y, BoardUtilities.directionToDelta(dest_direction));
            visitedNodes.addAll(subpath.getNodes());
            visitedNodes.add(new Node(dest_x, dest_y));
            result.setDestination(subpath.getDestination());

            if (!subpath.getNodes().isEmpty() && board.getOverwriteStoneCount() > 0) {
                addEdge(x, y, dest_x, dest_y);
                allowedMoves.addAll(subpath.getNodes());
            }
        }

        int next_x = x + deltaDirection[0];
        int next_y = y + deltaDirection[1];

        while (board.isEnemy(next_x, next_y) && board.inBounds(next_x, next_y) ) {
            //visitedNodes.add(new Node(x, y));
            //visitedNodes.add(new Node(next_x, next_y));

            if (board.hasTransition(next_x, next_y, deltaToDirection(deltaDirection))) {
                int transition = board.getTransition(next_x, next_y, deltaToDirection(deltaDirection));
                int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

                int dest_x = destinationCoordinates[0];
                int dest_y = destinationCoordinates[1];
                int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

                Path subpath = buildGraph(dest_x, dest_y, BoardUtilities.directionToDelta(dest_direction));
                visitedNodes.addAll(subpath.getNodes());
                visitedNodes.add(new Node(dest_x, dest_y));
                result.setDestination(subpath.getDestination());
            }

            if (!visitedNodes.isEmpty() && board.getOverwriteStoneCount() > 0) {
                addEdge(x, y, next_x, next_y);
                allowedMoves.add(new Node(next_x, next_y));
                paths.computeIfAbsent(new Node(next_x, next_y), k -> new HashSet<>()).addAll(result.getNodes());
            }

            if (board.isPlayerAt(next_x + deltaDirection[0], next_y + deltaDirection[1]) ||
                board.isFieldType(next_x + deltaDirection[0], next_y + deltaDirection[1], '-')) {
               // break;
            }

            visitedNodes.add(new Node(next_x, next_y));

            next_x += deltaDirection[0];
            next_y += deltaDirection[1];
        }

        if (!board.inBounds(next_x, next_y) && result.getDestination() == null) {
            result.getNodes().clear();
            return result;
        }

        if (board.isFieldType(next_x, next_y, '0')) {
            if (visitedNodes.isEmpty()) return result;
            result.setDestination(new Node(next_x, next_y));
            return result;
        }

        if (board.isPlayerAt(x, y)) {
            visitedNodes.clear();
            return result;
        }

        if (board.isPlayerAt(next_x, next_y)) {
            result.setNodes(visitedNodes);
            return result;
        }

        if (board.isFieldType(next_x, next_y, '0') || board.isFieldType(next_x, next_y, 'i') ||
                board.isFieldType(next_x, next_y, 'c') || board.isFieldType(next_x, next_y, 'x') || board.isFieldType(next_x, next_y, 'b')) {
            result.setDestination(new Node(next_x, next_y));
        }

        return result;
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
        //removeEdgeTo(x, y);

        // If a new stone is placed we need to check every direction of that new stone.
        //checkSurrounding(x, y);

        if (paths.containsKey(new Node(x, y))) {
            paths.get(new Node(x, y)).forEach(entry -> {
                board.setField(entry.getX(), entry.getY(), (char) ('0' + board.getPlayerIdentifier()));
            });
        }

        board.print();
    }

    public boolean isAllowedMove(int x, int y) {
        return allowedMoves.contains(new Node(x, y));
    }

    private void addEdge(int x1, int y1, int x2, int y2) {
        if (!board.inBounds(x1, y1) || !board.inBounds(x2, y2))
            return;

        Node n1 = new Node(x1, y1);
        Node n2 = new Node(x2, y2);

        graph.computeIfAbsent(n1, k -> new HashSet<>()).add(n2);
    }

    public void printEdges(Map<Node, Set<Node>> graph) {
        for (Map.Entry<Node, Set<Node>> entry : graph.entrySet()) {
            System.out.println(entry.getKey() + "=" + String.valueOf(entry.getValue()));
        }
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

    public Set<Node> getAllowedMoves() {
        return allowedMoves;
    }
}