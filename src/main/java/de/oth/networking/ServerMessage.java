package de.oth.networking;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.MoveField;

public class ServerMessage {

    private final MessageType messageType;
    private final int contentLength;
    private final byte[] content;

    /**
     * Client constructs a message for the sever with full header
     * and empty placeholder content
     *
     * @param messageType enum with type of message
     */
    public ServerMessage(MessageType messageType) {
        this.messageType = messageType;

        this.contentLength = messageType.getContentLength();
        this.content = new byte[contentLength];
    }

    /**
     * Client decodes a message from the server with full header and empty placeholder content
     *
     * @param header byte array that holds the header of the server message (type, contentLength)
     */
    public ServerMessage(byte[] header) {
        this.messageType = decodeMessageType(header);
        this.contentLength = decodeMessageLength(header);

        this.content = new byte[contentLength];
    }

    /**
     * SETTERS
     **/

    public void setMoveAnswer(MoveField field) {
        int x = field.getBoardField().getColumn(),
                y = field.getBoardField().getRow();

        content[0] = extractByteFromInt(x, 2);
        content[1] = extractByteFromInt(x, 3);
        content[2] = extractByteFromInt(y, 2);
        content[3] = extractByteFromInt(y, 3);

        content[4] = extractByteFromInt(field.getPayload(), 3);
    }

    public ServerMessage setGroupNumber(int groupNumber) {
        content[0] = extractByteFromInt(groupNumber, 3);
        return this;
    }

    public void setMessageContent(byte[] messageContent) {
        if (contentLength >= 0) System.arraycopy(messageContent, 0, content, 0, contentLength);
    }

    /**
     * GETTERS
     **/
    public MoveField getMove(Board board) {
        int column = readIntFromBytes(content, 0, 2);
        int row = readIntFromBytes(content, 2, 2);

        int playerId = byteToUnsigned(content[5]);

        return new MoveField(board.get(row, column));
    }

    public int getPlayerId() {
        return byteToUnsigned(content[0]);
    }

    public int getLength() {
        return this.contentLength;
    }

    public MessageType getType() {
        return this.messageType;
    }

    // returns 32 bit int as time limit in milliseconds
    public int getTimeLimit() {
        return readIntFromBytes(content, 0, 4);
    }

    public int getMaximumSearchDepth() {
        return byteToUnsigned(content[4]);
    }

    // NOTE:
    // Linux line endings are line feeds LF (0x0A)
    // Windows line endings are carriage returns + line feeds CRLF (0x0D0A)
    public String getBoard() {
        StringBuilder board = new StringBuilder();

        for (byte b : content) {
            board.append((char) b);
        }
        return board.toString();
    }

    /**
     * HELPER FUNCTIONS
     **/

    private MessageType decodeMessageType(byte[] input) {
        return MessageType.values()[byteToUnsigned(input[0]) - 1];
    }

    private int decodeMessageLength(byte[] input) {
        return readIntFromBytes(input, 1, 4);
    }

    /**
     * Converts a given byte to an unsigned byte.
     * Extends the 8-bit byte to an 32-bit integer and cuts off the 24 bits at the
     * top.
     *
     * <p> Reason: If the byte is signed (i.e starts with a 1 bit), Java extends the
     * number with 1 bits, which as a result makes the int signed again.</p>
     *
     * @param b the byte to convert to an unsigned byte
     * @return an integer containing the unsigned byte
     */
    private int byteToUnsigned(byte b) {
        return b & 0XFF;
    }

    private int readIntFromBytes(byte[] input, int pos, int nBytes) {
        int result = 0;
        for (int i = pos; i < pos + nBytes; i++) {
            result = (result << 8) | byteToUnsigned(input[i]);
        }
        return result;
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
}
