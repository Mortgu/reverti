package de.oth.networking;

import de.oth.networking.Move.SpecialStoneType;

public class Message {
    public static enum MessageType {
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

    private void writeIntToByteArr(byte[] arr, int num, int pos) {
        for (int i = pos; i < pos + 4; i++) {
            arr[i] = (byte) (num & (0xFF000000 >> (8 * (i - pos))));
        }
    }

    private MessageType getMessageType(byte[] input) {
        // subtract 1 because enums start at index 0
        return MessageType.values()[byteToUnsigned(input[0]) - 1]; // converts int to MessageType enum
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
    public Message(byte[] header) {
        messageType = getMessageType(header);
        contentLength = getMessageLength(header);
        content = new byte[contentLength];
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
        output[0] = intToByte(messageType.ordinal() + 1);
        for (int i = 1; i < 5; i++) {
            output[i] = (byte) ((contentLength & (0xFF000000 >> 8 * (4 - 1))) >> (8 * (4 - i)));
        }
        // writeIntToByteArr(output, 1, contentLength);
        for (int i = 0; i < contentLength; i++) {
            output[i + 5] = content[i];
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
        }
        int playerID = byteToUnsigned(content[5]);
        return new Move(x, y, specialStone, playerID);
    }

    public int getDisqualifiedPlayerID() {
        return byteToUnsigned(content[0]);
    }

    // setters
    public void setGroupNumber(int groupNumber) {
        content[0] = intToByte(groupNumber);
    }

    public void setMoveAnswer(Move move) {
        int x = move.getX();
        int y = move.getY();
        content[0] = (byte) ((x & 0x0000FF00) >> 8);
        content[1] = (byte) (x & 0x000000FF);
        content[2] = (byte) ((y & 0x0000FF00) >> 8);
        content[3] = (byte) (y & 0x000000FF);

        content[4] = intToByte(move.geSpecialStoneType().getValue());
    }

}
