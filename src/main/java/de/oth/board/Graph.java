package de.oth.board;

import de.oth.map.Node;
import de.oth.utils.BoardUtilities;

import java.util.*;
import java.util.concurrent.SubmissionPublisher;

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
        //checkSurrounding(6, 0);

        for (int y = 0; y < board.getRows(); y++) {
            for (int x = 0; x < board.getColumns(); x++) {
                if (board.isPlayerAt(x, y)) checkSurrounding(x, y);
            }
        }
    }

    /* Check functions */
    private void checkSurrounding(int x, int y) {
        for (int i = 0; i < 8; i++) {
            int[] deltaDirection = directionToDelta(i);
            Path path = buildGraph(x, y, deltaDirection);
            // System.out.println("path for: " + BoardUtilities.mapDirection(deltaDirection) + ": "  + path);

            if (path.getDestination() != null && !path.getNodes().isEmpty()) {
                paths.computeIfAbsent(path.getDestination(), k -> new HashSet<>()).addAll(path.getNodes());
                allowedMoves.add(path.getDestination());
            }
        }
    }

    Path buildGraph(int x, int y, int[] deltaDirection) {
        int direction = deltaToDirection(deltaDirection);
        Path path = new Path(new HashSet<>(), null);

        if (board.hasTransition(x, y, deltaDirection)) {
            // push to paths
            //paths.computeIfAbsent(new Node(x, y), k -> new HashSet<>()).addAll(path.getNodes());

            Path subPath = followTransition(x, y, direction);
            System.out.println(subPath);

            //boolean match = paths.get(new Node(x, y)).stream().anyMatch(subPath.getNodes()::contains);
            //if (match) return path;
            path.getNodes().addAll(subPath.getNodes());
            path.setDestination(subPath.getDestination());
        }

        int next_x = x + deltaDirection[0];
        int next_y = y + deltaDirection[1];

        while (board.isEnemy(next_x, next_y) && board.inBounds(next_x, next_y)) {
            if (board.getOverwriteStoneCount() > 0) {
                path.getNodes().add(new Node(next_x, next_y));


                if (board.inBounds(next_x + deltaDirection[0], next_y + deltaDirection[1]) &&
                        board.isEnemy(next_x + deltaDirection[0], next_y + deltaDirection[1])) {

                    allowedMoves.add(new Node(next_x + deltaDirection[0], next_y + deltaDirection[1]));
                    paths.computeIfAbsent(new Node(next_x + deltaDirection[0], next_y + deltaDirection[1]), k -> new HashSet<>())
                            .addAll(path.getNodes());

                    if (board.inBounds(next_x + deltaDirection[0] + deltaDirection[0], next_y + deltaDirection[1] + deltaDirection[1]) &&
                            board.isPlayerAt(next_x + deltaDirection[0] + deltaDirection[0], next_y + deltaDirection[1] + deltaDirection[1])) {
                       // allowedMoves.add(new Node(next_x + deltaDirection[0], next_y + deltaDirection[1]));
                      //  path.setDestination(new Node(next_x, next_y));
                    }
                }
            }

            if (board.hasTransition(next_x, next_y, direction)) {
                // push to paths
                paths.computeIfAbsent(new Node(next_x, next_y), k -> new HashSet<>()).addAll(path.getNodes());

                // Get sub-path
                Path subPath = followTransition(next_x, next_y, direction);

                // Check if sub-path contains nodes that are already in paths
                //boolean match = paths.get(new Node(next_x, next_y)).stream().anyMatch(subPath.getNodes()::contains);
                //if (match) return path;
                path.getNodes().addAll(subPath.getNodes());
                path.setDestination(subPath.getDestination());
                //allowedMoves.add(new Node(next_x, next_y));
            }

            path.getNodes().add(new Node(next_x, next_y));

            next_x += deltaDirection[0];
            next_y += deltaDirection[1];
        }

        if (board.isFieldType(next_x, next_y, '0') || board.isFieldType(next_x, next_y, 'i') ||
                board.isFieldType(next_x, next_y, 'c') || board.isFieldType(next_x, next_y, 'b')) {
            path.setDestination(new Node(next_x, next_y));
            return path;
        }

        if (board.inBounds(next_x, next_y) && board.isPlayerAt(next_x, next_y) && board.getOverwriteStoneCount() > 0) {
            path.setDestination(new Node(next_x, next_y));
            return path;
        }

        return path;
    }

    private Path followTransition(int x, int y, int direction) {
        if (!board.inBounds(x, y)) return new Path(new HashSet<>(), null);

        int transition = board.getTransition(x, y, direction);
        int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

        int dest_x = destinationCoordinates[0];
        int dest_y = destinationCoordinates[1];
        int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

        if (board.isFieldType(dest_x, dest_y, '0')) {
            return new Path(new HashSet<>(), new Node(dest_x, dest_y));
        }

        if (BoardUtilities.invertDeltaDirection(dest_direction) == direction) {
            return new Path(paths.get(new Node(x, y)), new Node(x, y));
        }

        Path subpath = buildGraph(dest_x, dest_y, BoardUtilities.directionToDelta(dest_direction));
        subpath.getNodes().add(new Node(x, y));
        subpath.getNodes().add(new Node(dest_x, dest_y));

        // Probably not needed???
        if (board.isPlayerAt(x, y) && board.getOverwriteStoneCount() > 0) {
            subpath.getNodes().remove(new Node(dest_x, dest_y));
            for (Node node : subpath.getNodes()) {
                addEdge(x, y, node.getX(), node.getY());
            }
            //  allowedMoves.addAll(subpath.getNodes());
        }

        return new Path(subpath.getNodes(), subpath.getDestination());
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