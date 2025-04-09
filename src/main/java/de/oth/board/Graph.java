package de.oth.board;

import de.oth.utils.BoardUtilities;
import de.oth.utils.PlayerStones;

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
        //checkSurrounding(6, 0);

        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                if (board.isCurrentPlayerAt(row, column)) checkSurrounding(column, row);
            }
        }

        //ArrayList<PlayerStones> board.getPlayerStones().get(board.getPlayerIdentifier() - 1);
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

        if (board.hasTransition(y, x, deltaDirection)) {
            Path subPath = followTransition(x, y, direction);

            path.getNodes().addAll(subPath.getNodes());
            path.setDestination(subPath.getDestination());
        }

        int next_x = x + deltaDirection[0];
        int next_y = y + deltaDirection[1];

        while (board.isEnemy(next_y, next_x) && board.inBounds(next_y, next_x)) {
            if (board.getOverwriteStoneCount() > 0) {
                path.getNodes().add(new Node(next_x, next_y));


                if (board.inBounds(next_y + deltaDirection[1], next_x + deltaDirection[0]) &&
                        board.isEnemy(next_y + deltaDirection[1], next_x + deltaDirection[0])) {

                    allowedMoves.add(new Node(next_x + deltaDirection[0], next_y + deltaDirection[1]));


                }
            }

            if (board.hasTransition(next_y, next_x, direction)) {
                paths.computeIfAbsent(new Node(next_x, next_y), k -> new HashSet<>()).addAll(path.getNodes());
                Path subPath = followTransition(next_x, next_y, direction);



                path.getNodes().addAll(subPath.getNodes());
                path.setDestination(subPath.getDestination());
            }

            path.getNodes().add(new Node(next_x, next_y));

            next_x += deltaDirection[0];
            next_y += deltaDirection[1];
        }

        if (board.isFieldType(next_y, next_x, '0') || board.isFieldType(next_y, next_x, 'i') ||
                board.isFieldType(next_y, next_x, 'c') || board.isFieldType(next_y, next_x, 'b')) {
            path.setDestination(new Node(next_x, next_y));
            return path;
        }

        if (board.inBounds(next_y, next_x) && board.isCurrentPlayerAt(next_y, next_x) && board.getOverwriteStoneCount() > 0) {
            path.setDestination(new Node(next_x, next_y));
            return path;
        }

        return path;
    }

    private Path followTransition(int x, int y, int direction) {
        if (!board.inBounds(y, x)) return new Path(new HashSet<>(), null);

        int transition = board.getTransition(x, y, direction);
        int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

        int dest_x = destinationCoordinates[0];
        int dest_y = destinationCoordinates[1];
        int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

        if (board.isFieldType(dest_y, dest_x, '0')) {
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

            if (board.hasTransition(y, x, direction)) {
                int transition = board.getTransition(x, y, deltaToDirection(direction));
                int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

                int dest_x = destinationCoordinates[0];
                int dest_y = destinationCoordinates[1];
                int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

                next_x = dest_x;
                next_y = dest_y;
                direction = directionToDelta(dest_direction);
            }

            while (board.inBounds(next_y, next_x) && board.isEnemy(next_y, next_x) && (!new Node(next_x, next_y).equals(new Node(x, y)))) {
                Node node = new Node(next_x, next_y);
                temp.add(node);

                if (board.hasTransition(next_y, next_x, direction)) {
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
            if (board.isFieldType(next_y, next_x, '-') || board.isFieldType(next_y, next_x, '0') ) {
                //continue;
            }

            // Ansonsten sind wir ein Spieler oder ein leeres feld
            if (board.isCurrentPlayerAt(next_y, next_x) && (!new Node(next_x, next_y).equals(new Node(x, y)))) {
                nodes.addAll(temp);
            }
        }

        return nodes;
    }

    public void makeMove(int x, int y) {
        if (!isAllowedMove(x, y)) {
            System.out.println("Invalid move to " + new Node(x, y));
            return;
        }
        Field field = Field.getType(board.getFieldType(y, x));

        board.setField(y, x, (char) ('0' + board.getPlayerIdentifier()));
        Node node = new Node(x, y);

        HashSet<Node> toColor = colorIn(node.getX(), node.getY());
        toColor.forEach(entry -> {
            board.setField(entry.getY(), entry.getX(), (char) ('0' + board.getPlayerIdentifier()));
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
                board.setField(entry.getY(), entry.getX(), (char) ('0' + board.getPlayerIdentifier()));
            });
        }

        board.print();
    }

    public boolean isAllowedMove(int x, int y) {
        return allowedMoves.contains(new Node(x, y));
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