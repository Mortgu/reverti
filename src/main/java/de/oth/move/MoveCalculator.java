package de.oth.move;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldType;

import java.util.ArrayList;
import java.util.List;

public class MoveCalculator extends MoveHandler {

    private final Board board;

    private final double TIME_BUFFER = 20;

    public MoveCalculator(Board board) {
        super(board);
        this.board = board;
    }

    public MoveCalculator(MoveCalculator other) {
        super(other);
        this.board = other.board;
    }

    public List<BoardField> getMoves(Player player, long startTime, long timeLimit) {
        List<BoardField> moves = new ArrayList<>();

        for (BoardField position : player.getPositions()) {
            if (timeLimit > 0 && (System.currentTimeMillis() - startTime) > (timeLimit - TIME_BUFFER)) {
                return moves;
            }

            for (BoardField move : getMovesForPosition(position, player)) {
                if (!moves.contains(move)) moves.add(move);
            }
        }

        if (moves.size() <= 1 && player.hasOverrideStones()) {
            for (BoardField move : getOverrideMoves(player, startTime, timeLimit)) {
                if (!moves.contains(move)) moves.add(move);
            }

            if (board.getPlayer(9) != null && !board.getPlayer(9).getPositions().isEmpty())
                moves.addAll(board.getPlayer(9).getPositions());
        }

        return moves;
    }

    public List<BoardField> getOverrideMoves(Player player, long startTime, long timeLimit) {
        List<BoardField> moves = new ArrayList<>();

        for (BoardField position : player.getPositions()) {
            if (timeLimit > 0 && (System.currentTimeMillis() - startTime) > (timeLimit - TIME_BUFFER)) {
                return moves;
            }

            for (BoardField move : getOverrideMovesFromPosition(position, player, startTime, timeLimit)) {
                if (!moves.contains(move))
                    moves.add(move);
            }
        }

        return moves;
    }

    public List<BoardField> getOverrideMovesFromPosition(BoardField position, Player player, long starTime, long timeLimit) {
        List<BoardField> moves = new ArrayList<>();

        BoardField[] neighbours = position.getNeighbourArray();
        for (int i = 0; i < neighbours.length; i++) {
            BoardField neighbour = neighbours[i];
            if (neighbour == null) continue;

            if (neighbour.isFieldState(FieldState.FREE) || neighbour.isFieldType(FieldType.WALL) ||
                    neighbour.getOwnerId() == player.getId()) {
                continue;
            }

            int direction = position.getDirections()[i], count = 0;
            BoardField previous = neighbour;

            while (neighbour != null && neighbour.isEnemyOf(player) && !neighbour.equals(position)) {
                BoardField nextNeighbour = neighbour.getNeighbour(direction);
                direction = neighbour.getDirections()[direction];

                count++;
                previous = neighbour;
                neighbour = nextNeighbour;
            }

            if (count <= 0)
                continue;

            if (neighbour == null) {
                if (!moves.contains(previous))
                    moves.add(previous);
                continue;
            }

            if (neighbour.equals(position)) continue;

            if (neighbour.isFieldState(FieldState.FREE) || neighbour.getOwnerId() == player.getId()) {
                if (!moves.contains(neighbour)) moves.add(neighbour);
            }
        }

        return moves;
    }

    public List<BoardField> getMovesForPosition(BoardField position, Player player) {
        List<BoardField> moves = new ArrayList<>();

        BoardField[] neighbours = position.getNeighbourArray();
        for (int i = 0; i < neighbours.length; i++) {
            BoardField neighbour = neighbours[i];
            if (neighbour == null) continue;

            if (neighbour.isFieldState(FieldState.FREE) || neighbour.isFieldType(FieldType.WALL) ||
                    neighbour.getOwnerId() == player.getId()) {
                continue;
            }

            int direction = position.getDirections()[i], count = 0;

            while (neighbour != null && neighbour.isEnemyOf(player) && !neighbour.equals(position)) {
                BoardField nextNeighbour = neighbour.getNeighbour(direction);
                direction = neighbour.getDirections()[direction];

                count++;
                neighbour = nextNeighbour;
            }

            if (neighbour == null || count <= 0 || neighbour.equals(position)) {
                continue;
            }

            if (neighbour.isFieldState(FieldState.FREE)) {
                if (!moves.contains(neighbour)) moves.add(neighbour);
            }

        }

        return moves;
    }

    public BoardField getMoveInDirection(BoardField position, Player player, int direction) {
        BoardField neighbour = position.getNeighbour(direction);

        if (position.isFieldState(FieldState.FREE) || position.isFieldType(FieldType.WALL) ||
                position.getOwnerId() == player.getId()) {
            return null;
        }

        direction = position.getDirections()[direction];
        int count = 0;

        while (neighbour != null && neighbour.isEnemyOf(player) && !neighbour.equals(position)) {
            BoardField nextNeighbour = neighbour.getNeighbour(direction);
            direction = neighbour.getDirections()[direction];

            count++;
            neighbour = nextNeighbour;
        }

        if (neighbour == null || count <= 0 || neighbour.equals(position)) {
            return null;
        }

        if (neighbour.isFieldState(FieldState.FREE)) {
            return neighbour;
        }

        return null;
    }

    public BoardField getSingleMove(Player player) {
        if (player == null)
            return null;

        if (player.getPositions().isEmpty() && player.hasOverrideStones()) {
            Player expansionStones = board.getPlayer(9);
            if (!expansionStones.getPositions().isEmpty())
                return expansionStones.getPositions().iterator().next();
            return null;
        }

        BoardField position = player.getPositions().iterator().next();

        BoardField[] neighbours = position.getNeighbourArray();
        for (int i = 0; i < neighbours.length; i++) {
            BoardField neighbour = neighbours[i];
            if (neighbour == null) continue;

            if (neighbour.isFieldState(FieldState.FREE) || neighbour.isFieldType(FieldType.WALL) ||
                    neighbour.getOwnerId() == player.getId()) {
                continue;
            }

            int direction = position.getDirections()[i];
            BoardField move = getMoveInDirection(position, player, direction);

            if (move.isFieldState(FieldState.FREE)) {
                return move;
            }
        }

        return null;
    }
}
