package de.oth.networking;

public enum MessageType {

    SEND_GROUP_NUMBER(1),
    RECEIVE_PLAYING_BOARD,
    RECEIVE_PLAYER_NUMBER(1),
    RECEIVE_MOVE_PROMPT(5),
    SEND_MOVE_ANSWER(5),
    RECEIVE_MOVE(6),
    RECEIVE_DISQUALIFICATION(1),
    RECEIVE_END_FIRST_PHASE(0),
    RECEIVE_END_SECOND_PHASE(0);

    private final int contentLength;

    MessageType(int contentLength) {
        this.contentLength = contentLength;
    }

    MessageType() {
        this.contentLength = -1;
    }

    public int getContentLength() {
        return contentLength;
    }
}
