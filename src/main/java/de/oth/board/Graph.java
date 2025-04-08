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
                allowedMoves.add(path.getDestination());
            }
        }
    }

    Path buildGraph(int x, int y, int[] deltaDirection) {
        int direction = deltaToDirection(deltaDirection);
        Path path = new Path(new HashSet<>(), null);

        if (board.hasTransition(x, y, deltaDirection)) {
            Path subPath = followTransition(x, y, direction);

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


                }
            }

            if (board.hasTransition(next_x, next_y, direction)) {
                paths.computeIfAbsent(new Node(next_x, next_y), k -> new HashSet<>()).addAll(path.getNodes());
                Path subPath = followTransition(next_x, next_y, direction);



                path.getNodes().addAll(subPath.getNodes());
                path.setDestination(subPath.getDestination());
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
        subpath.getNodes().add(new Node(dest_x, dest_y));

        return new Path(subpath.getNodes(), subpath.getDestination());
    }



    private HashSet<Node> colorIn(int x, int y) {
        HashSet<Node> nodes = new HashSet<>();

        for (int i = 0; i < 8; i++) {
            int[] direction = directionToDelta(i);
            int next_x = x + direction[0], next_y = y + direction[1];
            HashSet<Node> temp = new HashSet<>();

            if (board.hasTransition(x, y, direction)) {
                int transition = board.getTransition(x, y, deltaToDirection(direction));
                int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

                int dest_x = destinationCoordinates[0];
                int dest_y = destinationCoordinates[1];
                int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

                next_x = dest_x;
                next_y = dest_y;
                direction = directionToDelta(dest_direction);
            }

            while (board.inBounds(next_x, next_y) && board.isEnemy(next_x, next_y) && (!new Node(next_x, next_y).equals(new Node(x, y)))) {
                Node node = new Node(next_x, next_y);
                temp.add(node);

                if (board.hasTransition(next_x, next_y, direction)) {
                    int transition = board.getTransition(next_x, next_y, deltaToDirection(direction));
                    int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

                    int dest_x = destinationCoordinates[0];
                    int dest_y = destinationCoordinates[1];
                    int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

                    //System.out.println("dest_x " + new Node(dest_x, dest_y) + " dire: " + dest_direction);

                    next_x = dest_x;
                    next_y = dest_y;
                    direction = directionToDelta(dest_direction);
                    continue;
                }

                next_x = next_x + direction[0];
                next_y = next_y + direction[1];
            }

            // Wenn auf eine Wand getroffen wird!
            if (board.isFieldType(next_x, next_y, '-') || board.isFieldType(next_x, next_y, '0') ) {
                //continue;
            }

            // Ansonsten sind wir ein Spieler oder ein leeres feld
            if (board.isPlayerAt(next_x, next_y) && (!new Node(next_x, next_y).equals(new Node(x, y)))) {
                nodes.addAll(temp);
            }
        }

        System.out.println("dwadwa: " + nodes);
        return nodes;
    }

    public void makeMove(int x, int y) {
        if (!isAllowedMove(x, y)) {
            System.out.println("Invalid move to " + new Node(x, y));
            return;
        }
        Field field = Field.getType(board.getFieldType(x, y));

        board.setField(x, y, (char) ('0' + board.getPlayerIdentifier()));
        Node node = new Node(x, y);

        HashSet<Node> toColor = colorIn(node.getX(), node.getY());
        toColor.forEach(entry -> {
            board.setField(entry.getX(), entry.getY(), (char) ('0' + board.getPlayerIdentifier()));
        });

        if (field != null) field.run(board);
        System.out.println("fieldType: " + field);
        System.out.println(board.getPlayerIdentifier());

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