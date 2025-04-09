package de.oth.board;

import de.oth.utils.BoardUtilities;

import java.util.*;

import static de.oth.utils.BoardUtilities.deltaToDirection;
import static de.oth.utils.BoardUtilities.directionToDelta;

public class Graph {

    private final Board board;

    private final Map<Stone, Set<Stone>> graph;

    private final Map<Stone, Set<Stone>> paths;

    private final Set<Stone> allowedMoves;


    public Graph(Board board) {
        this.board = board;
        this.graph = new HashMap<>();
        this.paths = new HashMap<>();
        this.allowedMoves = new HashSet<>();

        initializeGraph();
    }

    private void initializeGraph() {
        ArrayList<Stone> positions = board.getPlayerStones().get(board.getPlayerIdentifier() - 1);

        for (Stone stone : positions) {
            checkSurrounding(stone.getRow(), stone.getColumn());
        }


        //ArrayList<PlayerStones> board.getPlayerStones().get(board.getPlayerIdentifier() - 1);
    }

    /* Check functions */
    private void checkSurrounding(int row, int column) {
        for (int i = 0; i < 8; i++) {
            int[] deltaDirection = directionToDelta(i);
            Path path = buildGraph(row, column, deltaDirection);

            if (path.getDestination() != null && !path.getStones().isEmpty()) {
                allowedMoves.add(path.getDestination());
            }
        }
    }

    Path buildGraph(int row, int column, int[] deltaDirection) {
        int direction = deltaToDirection(deltaDirection);
        Path path = new Path(new HashSet<>(), null);

        if (board.hasTransition(row, column, deltaDirection)) {
            Path subPath = followTransition(row, column, direction);

            path.getStones().addAll(subPath.getStones());
            path.setDestination(subPath.getDestination());
        }

        int next_row = row + deltaDirection[1];
        int next_column = column + deltaDirection[0];

        while (board.isEnemy(next_row, next_column) && board.inBounds(next_row, next_column)) {
            if (board.getOverwriteStoneCount() > 0) {
                path.getStones().add(new Stone(next_row,next_column));


                if (board.inBounds(next_row + deltaDirection[1], next_column + deltaDirection[0]) &&
                        board.isEnemy(next_row + deltaDirection[1], next_column + deltaDirection[0])) {
                    allowedMoves.add(new Stone(next_row + deltaDirection[1], next_column + deltaDirection[0]));
                }
            }

            if (board.hasTransition(next_row, next_column, direction)) {
                paths.computeIfAbsent(new Stone(next_row, next_column), k -> new HashSet<>()).addAll(path.getStones());
                Path subPath = followTransition(next_row, next_column, direction);

                //path.getStones().addAll(subPath.getStones());
               // path.setDestination(subPath.getDestination());
            }

            path.getStones().add(new Stone(next_row, next_column));

            next_row += deltaDirection[1];
            next_column += deltaDirection[0];
        }

        if (board.isFieldType(next_row, next_column, '0') || board.isFieldType(next_row, next_column, 'i') ||
                board.isFieldType(next_row, next_column, 'c') || board.isFieldType(next_row, next_column, 'b')) {
            path.setDestination(new Stone(next_row, next_column));
            return path;
        }

        if (board.inBounds(next_row, next_column) && board.isCurrentPlayerAt(next_row, next_column) && board.getOverwriteStoneCount() > 0) {
            path.setDestination(new Stone(next_row, next_column));
            return path;
        }

        return path;
    }

    private Path followTransition(int row, int column, int direction) {
        if (!board.inBounds(row, column)) return new Path(new HashSet<>(), null);

        int transition = board.getTransition(row, column, direction);
        int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

        int dest_row = destinationCoordinates[0];
        int dest_column = destinationCoordinates[1];
        int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

        if (board.isFieldType(dest_row, dest_column, '0')) {
            return new Path(new HashSet<>(), new Stone(dest_row, dest_column));
        }

        if (BoardUtilities.invertDeltaDirection(dest_direction) == direction) {
            return new Path(paths.get(new Stone(row, column)), new Stone(row, column));
        }

        Path subpath = buildGraph(dest_row, dest_column, BoardUtilities.directionToDelta(dest_direction));
        subpath.getStones().add(new Stone(dest_row, dest_column));

        return new Path(subpath.getStones(), subpath.getDestination());
    }



    private HashSet<Stone> colorIn(int row, int column) {
        HashSet<Stone> Stones = new HashSet<>();

        for (int i = 0; i < 8; i++) {
            int[] direction = directionToDelta(i);
            int next_row = row + direction[0], next_column = column + direction[1];
            HashSet<Stone> temp = new HashSet<>();

            if (board.hasTransition(row, column, direction)) {
                int transition = board.getTransition(row, column, deltaToDirection(direction));
                int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

                int dest_row = destinationCoordinates[0];
                int dest_column = destinationCoordinates[1];
                int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

                next_row = dest_row;
                next_column = dest_column;
                direction = directionToDelta(dest_direction);
            }

            while (board.inBounds(next_row, next_column) && board.isEnemy(next_row, next_column) && (!new Stone(next_row, next_column).equals(new Stone(row, column)))) {
                Stone Stone = new Stone(next_row, next_column);
                temp.add(Stone);

                if (board.hasTransition(next_row, next_column, direction)) {
                    int transition = board.getTransition(next_row, next_column, deltaToDirection(direction));
                    int[] destinationCoordinates = board.transitionKeyToCoordinates(transition);

                    int dest_row = destinationCoordinates[0];
                    int dest_column = destinationCoordinates[1];
                    int dest_direction = BoardUtilities.invertDeltaDirection(destinationCoordinates[2]);

                    next_row = dest_row;
                    next_column = dest_column;
                    direction = directionToDelta(dest_direction);
                    continue;
                }

                next_row = next_row + direction[0];
                next_column = next_column + direction[1];
            }

            // Wenn auf eine Wand getroffen wird!
            if (board.isFieldType(next_row, next_column, '-') || board.isFieldType(next_row, next_column, '0') ) {
                //continue;
            }

            // Ansonsten sind wir ein Spieler oder ein leeres feld
            if (board.isCurrentPlayerAt(next_row, next_column) && (!new Stone(next_row, next_column).equals(new Stone(row, column)))) {
                Stones.addAll(temp);
            }
        }

        return Stones;
    }

    public void makeMove(int x, int y) {
        if (!allowedMoves.contains(new Stone(y, x))) {
            System.out.println("Invalid move to " + new Stone(y, x));
            return;
        }
        Field field = Field.getType(board.getFieldType(y, x));

        board.setField(y, x, (char) ('0' + board.getPlayerIdentifier()));
        Stone Stone = new Stone(y, x);

        HashSet<Stone> toColor = colorIn(Stone.getColumn(), Stone.getRow());
        toColor.forEach(entry -> {
            board.setField(entry.getRow(), entry.getColumn(), (char) ('0' + board.getPlayerIdentifier()));
        });

        if (field != null) field.run(board);

        if (paths.containsKey(new Stone(y, x))) {
            paths.get(new Stone(y, x)).forEach(entry -> {
                board.setField(entry.getRow(), entry.getColumn(), (char) ('0' + board.getPlayerIdentifier()));
            });
        }

        board.print();
    }

    public Board getBoard() {
        return board;
    }

    public Set<Stone> getAllowedMoves() {
        return allowedMoves;
    }
}