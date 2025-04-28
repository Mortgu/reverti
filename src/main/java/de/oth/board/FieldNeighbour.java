package de.oth.board;

public class FieldNeighbour {

    private final BoardField boardField;
    private boolean followedTransition;

    public FieldNeighbour(BoardField boardField, boolean followedTransition) {
        this.boardField = boardField;
        this.followedTransition = followedTransition;
    }

    public BoardField getBoardField() {
        return boardField;
    }

    public boolean isFollowedTransition() {
        return followedTransition;
    }

    public void setFollowedTransition(boolean followedTransition) {
        this.followedTransition = followedTransition;
    }
}
