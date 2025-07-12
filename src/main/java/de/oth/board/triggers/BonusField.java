package de.oth.board.triggers;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;

import java.util.HashMap;
import java.util.HashSet;

/**
 * Represents a bonus field trigger on the board.
 * When activated, it grants a bonus to the player based on the payload value.
 */
public class BonusField extends FieldTrigger {

    /**
     * Executes the bonus field trigger.
     * Depending on the payload value, the player receives a specific bonus:
     * - Payload 20: Increases the player's bomb count.
     * - Payload 21: Increases the player's override stone count.
     *
     * @param board    The game board where the trigger is executed.
     * @param executor The player who activated the trigger.
     * @param payload  The value determining the type of bonus to apply.
     * @return An empty map, as this trigger does not affect board fields directly.
     */
    @Override
    public HashMap<Integer, HashSet<BoardField>> execute(Board board, Player executor, int payload) {
        if (payload == 20) {
            executor.increaseBombCount();
        } else if (payload == 21) {
            executor.increaseOverrideStoneCount();
        }

        return new HashMap<>();
    }
}