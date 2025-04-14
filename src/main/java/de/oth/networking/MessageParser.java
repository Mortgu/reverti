package de.oth.networking;

public class MessageParser {
    public static enum MessageType {
        GROUP_NUMBER,
        PLAYING_FIELD,
        PLAYER_NUMBER,
        MOVE_PROMPT,
        MOVE_ANSWER,
        MOVE,
        DISQUALIFY,
        END_FIRST,
        END_SECOND;
    }

    // left most byte is a position 0
    public static int getByte(String input, int pos) {
        int firstHexDigitPos = pos * 2;
        String singleByte = "0x" + String.valueOf(input.charAt(firstHexDigitPos))
                + String.valueOf(input.charAt(firstHexDigitPos + 1));
        return Integer.decode(singleByte);
    }

    public static MessageType getMessageType(String input) {
        int value = getByte(input, 0);
        return MessageType.values()[value - 1]; // converts int to MessageType enum
    }

    // 01 23 45 67 89 AB
    public static int getMessageLength(String input) {
        String output = "0x";
        for (int i = 2; i <= 9; i++) {
            output += String.valueOf(input.charAt(i));
        }
        return Integer.decode(output);
    }
}
