package de.oth.networking;

/**
 * Enum representing different message types in the network protocol.
 * Each message type is associated with a fixed content length.
 */
public enum MessageType {

    // Message type for sending the group number.
    SEND_GROUP_NUMBER(1),
    // Message type for receiving the playing board.
    RECEIVE_PLAYING_BOARD(777),

    // Message type for receiving the player number.
    RECEIVE_PLAYER_NUMBER(1),

    // Message type for prompting a move.
    RECEIVE_MOVE_PROMPT(5),

    // Message type for sending a move answer.
    SEND_MOVE_ANSWER(5),

    // Message type for receiving a move.
    RECEIVE_MOVE(6),

    // Message type for receiving a disqualification.
    RECEIVE_DISQUALIFICATION(1),

    // Message type for receiving the end of the first phase.
    RECEIVE_END_FIRST_PHASE(0),

    // Message type for receiving the end of the second phase.
    RECEIVE_END_SECOND_PHASE(0);

    // The fixed content length for the message type.
    private final int contentLength;

    /**
     * Constructor for a message type.
     *
     * @param contentLength The fixed content length of the message type.
     */
    MessageType(int contentLength) {
        this.contentLength = contentLength;
    }

    /**
     * Returns the content length of the message type.
     *
     * @return The content length of the message type.
     */
    public int getContentLength() {
        return contentLength;
    }
}