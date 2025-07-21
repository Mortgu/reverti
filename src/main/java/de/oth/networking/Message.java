package de.oth.networking;

import de.oth.board.BoardField;
import de.oth.networking.Move.SpecialStoneType;

public class Message {
    public enum MessageType {
        TX_GROUP_NUMBER(1),
        RX_PLAYING_BOARD(777), // arbitrary value because never used
        RX_PLAYER_NUMBER(1),
        RX_MOVE_PROMPT(5),
        TX_MOVE_ANSWER(5),
        RX_MOVE(6),
        RX_DISQUALIFY(1),
        RX_END_FIRST_PHASE(0),
        RX_END_SECOND_PHASE(0);

        private int contentLength;

        MessageType(int contentLength) {
            this.contentLength = contentLength;
        }

        public int getContentLength() {
            return this.contentLength;
        }
    }

    private MessageType messageType;
    private int contentLength; // n bytes
    private byte[] content;

    /**
     * Client constructs a message for the sever with full header
     * and empty placeholder content
     * 
     * @param messageType enum with type of message
     */
    public Message(MessageType messageType) {
        this.messageType = messageType;
        this.contentLength = messageType.getContentLength();
        content = new byte[contentLength];
    }

    /**
     * Client decodes a message from the server with full header and empty placeholder content
     * @param header byte array that holds the header of the server message (type, contentLength)
     */
    public Message(byte[] header) {
        messageType = getMessageType(header);
        contentLength = getMessageLength(header);
        content = new byte[contentLength];
    }

    // ### HELPER FUNCTIONS ###

    /**
     * Converts a given byte to an unsigned byte.
     * Extends the 8-bit byte to an 32-bit integer and cuts off the 24 bits at the
     * top.
     * 
     * Reason: If the byte is signed (i.e starts with a 1 bit), Java extends the
     * number with 1 bits, which as a result makes the int signed again.
     * 
     * @param b the byte to convert to an unsigned byte
     * @return an integer containing the unsigned byte
     */
    private int byteToUnsigned(byte b) {
        // convert signed byte to unsigned int by extending byte to 4 byte int
        // but cutting off all digits except for the 8 relevant bits

        return b & 0xFF;
    }

    /**
     * Returns a byte from a given 4-byte integer at a specified position.
     * Works by shifting the needed byte to the right most position and extracting
     * it with a logical AND operation.
     * 
     * @param num any 4-byte integer
     * @param pos the position of the byte that is extracted (0 for MSB, 3 for LSB)
     * @return the extracted byte from 'num' at the specified position 'pos'
     */
    private byte extractByteFromInt(int num, int pos) {
        return (byte) ((num >> 8 * (3 - pos)) & 0x000000FF);
    }

    /**
     * Constructs an integer from a given byte array starting at index
     * <code> pos </code>.
     * 
     * @param input  any array of type <code> byte </code>
     * @param pos    the starting index for the <code> input </code> array
     * @param nBytes number of bytes to read from the <code> input </code> array
     * @return a 32-bit Integer
     */
    private int readIntFromBytes(byte[] input, int pos, int nBytes) {
        int result = 0;
        for (int i = pos; i < pos + nBytes; i++) {
            result = (result << 8) | byteToUnsigned(input[i]);
        }
        return result;
    }

    /**
     * Takes the byte corresponding to the message type and converts it into the
     * {@link MessageType} enum.
     * 
     * @param header byte array containing the message header bytes
     * @return
     */
    private MessageType getMessageType(byte[] input) {
        // subtract 1 because enums start at index 0
        return MessageType.values()[byteToUnsigned(input[0]) - 1]; // converts int to MessageType enum
    }

     /**
     * Takes the 4 bytes corresponding to the message length (excluding the header)
     * and converts it into an Integer.
     * 
     * @param header byte array containing the message header bytes
     * @return a 32-bit Integer containing the length of the message
     */
    private int getMessageLength(byte[] input) {
        return readIntFromBytes(input, 1, 4);
    }

     /**
     * Sets the private <code> content </code> byte-array to the provided <code>
     * messageContent </code> byte-array.
     * 
     * @param messageContent
     */
    public void setMessageContent(byte[] messageContent) {
        for (int i = 0; i < contentLength; i++) {
            content[i] = messageContent[i];
        }
    }

    // ### GETTERS ##

    public MessageType getType() {
        return this.messageType;
    }

    public int getLength() {
        return this.contentLength;
    }

    /***
     * Converts the fully specified {@link Message} to a byte array that is ready to
     * be sent to a server.
     * 
     * @return a byte array containing the type of message, length of message as
     *         well as its content
     */
    public byte[] toByteArray() {
        byte[] output = new byte[contentLength + 5];
        output[0] = extractByteFromInt(messageType.ordinal() + 1, 3);
        for (int i = 0; i < 4; i++) {
            output[i + 1] = extractByteFromInt(contentLength, i);
        }
        for (int i = 0; i < contentLength; i++) {
            output[i + 5] = content[i];
        }
        return output;
    }

    @Override
    public String toString() {
        String output = "";
        for (byte b : this.toByteArray()) {
            output += String.format("%02X", b);
        }
        return output;
    }

    /**
     * Takes the message content bytes and appends them to a String which represents the game board.
     * @return the String containing the game board
     */
    public String getBoard() {
        String board = "";

        for (byte b : content) {
            board += (char) b;
        }
        return board;
    }

    public int getPlayerID() {
        return byteToUnsigned(content[0]);
    }

     /**
     * 
     * @return a 32-bit Integer containing the time limit for the current move in milliseconds
     */
    public int getTimeLimit() {
        return readIntFromBytes(content, 0, 4);
    }

    public int getMaximumSearchDepth() {
        return byteToUnsigned(content[4]);
    }

    /**
     * Constructs a {@link Move} object from a given message.
     * 
     * @return a fully specified {@link Move} object.
     */
    public Move getMove() {
        int x = readIntFromBytes(content, 0, 2);
        int y = readIntFromBytes(content, 2, 2);
        
        SpecialStoneType specialStone;

        switch (byteToUnsigned(content[4])) {
            case 0:
                specialStone = SpecialStoneType.NORMAL;
                break;
            case 20:
                specialStone = SpecialStoneType.BONUS_BOMB;
                break;
            case 21:
                specialStone = SpecialStoneType.BONUS_OVERWRITE;
                break;
            default:
                specialStone = SpecialStoneType.CHOICE;
                specialStone.setValue(byteToUnsigned(content[4]));
        }
        int playerID = byteToUnsigned(content[5]);
        return new Move(x, y, specialStone, playerID);
    }

    public int getDisqualifiedPlayerID() {
        return byteToUnsigned(content[0]);
    }

    // ### SETTERS ###
    public Message setGroupNumber(int groupNumber) {
        content[0] = extractByteFromInt(groupNumber, 3);
        return this;
    }

    /**
     * Converts the calculated move to a byte array that is ready to be sent to the server.
     * @param field the move to be sent to server
     */
    public void setMoveAnswer(BoardField field) {
        int x = field.getColumn(), y = field.getRow();

        content[0] = extractByteFromInt(x, 2);
        content[1] = extractByteFromInt(x, 3);
        content[2] = extractByteFromInt(y, 2);
        content[3] = extractByteFromInt(y, 3);

        content[4] = extractByteFromInt(field.getMessageContent(), 3);
    }
}
