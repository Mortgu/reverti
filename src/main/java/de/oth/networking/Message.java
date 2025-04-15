package de.oth.networking;
import de.oth.networking.Move;
import de.oth.networking.Move.SpecialStoneType;

public class Message {
    public enum MessageType {
        GROUP_NUMBER,
        PLAYING_BOARD,
        PLAYER_NUMBER,
        MOVE_PROMPT,
        MOVE_ANSWER,
        MOVE,
        DISQUALIFY,
        END_FIRST_PHASE,
        END_SECOND_PHASE,
        START; // initial message type; throw-away type
    }

    // ### HELPER FUNCTIONS ###
    private int byteToUnsigned(byte b) {
        // convert signed byte to unsigned int by extending byte to 4 byte int
        // but cutting off all digits except for the 8 relevant bits
        return b & 0xFF;
    }

    private byte intToByte(int i) {
        return (byte) (i & 0xFF);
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
        return MessageType.values()[input[0] - 1]; // converts int to MessageType enum
    }

    // 01 23 45 67 89 AB
    private int getMessageLength(byte[] input) {
        return readIntFromBytes(input, 1, 4);
    }

    private MessageType messageType;
    private int contentLength; // n bytes
    private byte[] content;

    // client constructs a message for the server
    public Message(MessageType messageType, int contentLength) {
        this.messageType = messageType;
        this.contentLength = contentLength;
        content = new byte[contentLength];
    }

    // client decodes message from the server
    public Message(byte[] input) {
        messageType = getMessageType(input);
        contentLength = getMessageLength(input);
        content = new byte[contentLength];
        for (int i = 0; i < contentLength; i++) {
            content[i] = input[i + 5];
        }
    }

    // getters
    public MessageType getType() {
        return this.messageType;
    }

    public int getLength() {
        return this.contentLength;
    }

    // NOTE:
    // Linux line endings are line feeds LF (0x0A)
    // Windows line endings are carriage returns + line feeds CRLF (0x0D0A)
    // TODO: implement windows line endings
    // TODO: curerntly only parsing the board itself; still need to implement all of the stuff around the map (transitions, bomb count etc.)
    public char[][] getBoard() {
        int width = 0;
        // determine the width of the board by searching for the first line feed
        while (byteToUnsigned(content[width]) != (byte) 0x0A) {
            width++;
        }
        int height = contentLength / (width + 1);
        char[][] board = new char[height][width];
        int row = 0;
        int col = 0;
        for (int i = 0; i < contentLength; i++) {
            int currentByte = byteToUnsigned(content[i]);
            // go to the next row of the matrix when reaching a line feed
            if (currentByte == (byte) 0x0A) {
                row++;
                col = 0;
            } else {
                board[row][col] = (char) currentByte;
                col++;
            }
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

    public int getDisqualifiedPlayerID() {
        return byteToUnsigned(content[0]);
    }

    public Move getMove() {
        int x = readIntFromBytes(content, 0, 2);
        int y = readIntFromBytes(content, 2, 2);
        SpecialStoneType specialStone = SpecialStoneType.values()[byteToUnsigned(content[4])];
        int playerID = byteToUnsigned(content[5]);
        return new Move(x, y, specialStone, playerID);
    }

    // setters
    public void setGroupNumber(int groupNumber) {
        content[0] = intToByte(groupNumber);
    }

    public void setMoveAnswer(Move move) {
        int x = move.getX();
        int y = move.getY();
        content[0] = (byte) (x & ( 0x0000FF00 >> 8));
        content[1] = (byte) (x & 0x000000FF);
        content[2] = (byte) (y & ( 0x0000FF00 >> 8));
        content[3] = (byte) (y & 0x000000FF);

        content[4] = intToByte(move.geSpecialStoneType().getValue());
    }

}
