package de.oth.game.community;

import de.oth.board.BoardField;

public class CommunityMove {

    private final BoardField from;
    private final BoardField to;
    private final int direction;
    private final int distance;
    private final MoveType type;

    public CommunityMove(BoardField from, BoardField to, int direction, int distance) {
        this.from = from;
        this.to = to;
        this.direction = direction;
        this.distance = distance;
        this.type = determineMoveType();
    }

    private MoveType determineMoveType() {
        if (distance == 1) {
            return MoveType.STEP;
        } else {
            return MoveType.JUMP;
        }
    }

    // Getters
    public BoardField getFrom() { return from; }
    public BoardField getTo() { return to; }
    public int getDirection() { return direction; }
    public int getDistance() { return distance; }
    public MoveType getType() { return type; }

    @Override
    public String toString() {
        return String.format("Move from (%d,%d) to (%d,%d) direction %d, distance %d",
                from.getColumn(), from.getRow(), to.getColumn(), to.getRow(),
                direction, distance);
    }
}
