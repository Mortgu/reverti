package de.oth.networking;

public class MessageParser {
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
        START;
    }

    public static enum SpecialStoneType {
        NORMAL(0),
        CHOICE(1),
        BONUS_BOMB(20),
        BONUS_OVERWRITE(21);

        int val;

        SpecialStoneType(int val) {
            this.val = val;
        }

        public int getValue() {
            return val;
        }

        public void setValue(int newVal) {
            val = newVal;
        }
    }

    public static int byteToUnsigned(byte b) {
        // convert signed byte to unsigned int by extending byte to int
        // but cutting off all digits except for the 8 relevant bits
        return b & 0xFF;
    }

    public static String byteArrayToString(byte[] input) {
        String output = "";
        for (byte b : input) {
            output += String.format("%02X", b);
        }
        return output;
    }

    // gets a single byte as a string (2 hex digits) from a hex string at a given
    // position
    public static String getByteString(String input, int pos) {
        // left most byte is at position 0
        int firstHexDigitPos = pos * 2;
        String singleByte = String.valueOf(input.charAt(firstHexDigitPos))
                + String.valueOf(input.charAt(firstHexDigitPos + 1));

        return singleByte;
    }

    // gets nBytes number of bytes of a a hex string input starting at a given
    // position
    // and returns the value as a decoded int
    public static int getHexValue(String input, int pos, int nBytes) {
        String hexString = "0x";
        for (int i = pos; i < pos + nBytes; i++) {
            hexString += getByteString(input, i);
        }
        return Integer.decode(hexString);
    }

    public static int readIntFromBytes(byte[] input, int pos) {
        int result = 0;
        for (int i = pos; i < pos + 4; i++) {
            result = (result << 8) | byteToUnsigned(input[i]);
        }
        return result;
    }

    public static MessageType getMessageType(byte[] input) {
        // subtract 1 because enums start at index 0
        return MessageType.values()[input[0] - 1]; // converts int to MessageType enum
    }

    // 01 23 45 67 89 AB
    public static int getMessageLength(byte[] input) {
        return readIntFromBytes(input, 1);
    }

    public static int getGroupNumber(byte[] input) {
        return byteToUnsigned(input[5]);
    }

    // NOTE:
    // Linux line endings are line feeds LF (0x0A)
    // Windows line endings are carriage returns + line feeds CRLF (0x0D0A)
    // TODO: implement windows line endings
    public static char[][] getBoard(byte[] input) {
        int width = 0;
        int messageLength = getMessageLength(input);
        // determine the width of the board by searching for the first line feed
        while (byteToUnsigned(input[5 + width]) != (byte) 0x0A) {
            width++;
        }
        int height = messageLength / (width + 1);
        char[][] board = new char[height][width];
        int row = 0;
        int col = 0;
        for (int i = 0; i < messageLength; i++) {
            int currentByte = byteToUnsigned(input[5 + i]);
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

    public static int getPlayerID(byte[] input) {
        return byteToUnsigned(input[5]);
    }

    // returns 32 bit int as time limit in milliseconds
    public static int getTimeLimit(byte[] input) {
        return readIntFromBytes(input, 5);
    }

    public static int getMaximumSearchDepth(byte[] input) {
        return byteToUnsigned(input[9]);
    }

    public static int[] getRowColumn(byte[] input) {
        int[] result = new int[2];
        int xy = readIntFromBytes(input, 5);
        result[0] = xy & 0x0000FFFF;
        result[1] = (xy & 0xFFFF0000) >> 16;
        return result;
    }

    // this is used for the move message
    // the player id comes comes after the special stone and the 2 byte x and y
    // coordinates
    public static int getMovePlayerID(byte[] input) {
        return byteToUnsigned(input[10]);
    }

    public static SpecialStoneType getSpecialStone(byte[] input) {
        int specialStone = byteToUnsigned(input[9]);
        switch (specialStone) {
            case 0:
                return SpecialStoneType.NORMAL;
            case 20:
                return SpecialStoneType.BONUS_BOMB;
            case 21:
                return SpecialStoneType.BONUS_OVERWRITE;
            default:
                // returns the player number to swap with
                SpecialStoneType.CHOICE.setValue(specialStone);
                return SpecialStoneType.CHOICE;
        }
    }
}