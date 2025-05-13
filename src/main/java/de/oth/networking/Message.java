package de.oth.networking;

import de.oth.board.BoardField;
import de.oth.networking.Move.SpecialStoneType;

import java.io.IOException;
import java.io.OutputStream;

public class Message {
    public enum MessageType {
        GROUP_NUMBER(1),
        PLAYING_BOARD(777), // arbitrary value because never used
        PLAYER_NUMBER(1),
        MOVE_PROMPT(5),
        MOVE_ANSWER(5),
        MOVE(6),
        DISQUALIFY(1),
        END_FIRST_PHASE(0),
        END_SECOND_PHASE(0);
        // START(777); // initial message type; throw-away type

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

    private int readIntFromBytes(byte[] input, int pos, int nBytes) {
        int result = 0;
        for (int i = pos; i < pos + nBytes; i++) {
            result = (result << 8) | byteToUnsigned(input[i]);
        }
        return result;
    }

    private MessageType getMessageType(byte[] input) {
        // subtract 1 because enums start at index 0
        return MessageType.values()[byteToUnsigned(input[0]) - 1]; // converts int to MessageType enum
    }

    private int getMessageLength(byte[] input) {
        return readIntFromBytes(input, 1, 4);
    }

    public void setMessageContent(byte[] messageContent) {
        for (int i = 0; i < contentLength; i++) {
            content[i] = messageContent[i];
        }
    }

    // getters
    public MessageType getType() {
        return this.messageType;
    }

    public int getLength() {
        return this.contentLength;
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

    public String toString() {
        String output = "";
        for (byte b : this.toByteArray()) {
            output += String.format("%02X", b);
        }
        return output;
    }

    // NOTE:
    // Linux line endings are line feeds LF (0x0A)
    // Windows line endings are carriage returns + line feeds CRLF (0x0D0A)
    // TODO: implement windows line endings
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

    // returns 32 bit int as time limit in milliseconds
    public int getTimeLimit() {
        return readIntFromBytes(content, 0, 4);
    }

    public int getMaximumSearchDepth() {
        return byteToUnsigned(content[4]);
    }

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

    // setters
    public Message setGroupNumber(int groupNumber) {
        content[0] = extractByteFromInt(groupNumber, 3);
        return this;
    }

    public void setMoveAnswer(Move move) {
        int x = move.getX();
        int y = move.getY();
        content[0] = extractByteFromInt(x, 2);
        content[1] = extractByteFromInt(x, 3);
        content[2] = extractByteFromInt(y, 2);
        content[3] = extractByteFromInt(y, 3);

        content[4] = extractByteFromInt(move.getSpecialStoneType().getValue(), 3);
    }

    public void setMoveAnswer(BoardField field) {
        int x = field.getColumn(), y = field.getRow();

        content[0] = extractByteFromInt(x, 2);
        content[1] = extractByteFromInt(x, 3);
        content[2] = extractByteFromInt(y, 2);
        content[3] = extractByteFromInt(y, 3);

        content[4] = extractByteFromInt(field.getFieldProcessor().getMessageContent(), 3);
    }

    public void send(OutputStream output) {
        try {
            output.write(this.toByteArray());
        } catch (IOException e) {
            System.err.println("[Client] Failed to send message to server with error: " + e.getMessage());
            System.exit(1);
        }
    }
}
