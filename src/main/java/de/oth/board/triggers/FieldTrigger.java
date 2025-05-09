package de.oth.board.triggers;

import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.Player;

import java.util.HashMap;
import java.util.HashSet;

/**
 * The 'FieldTrigger' class provides methods to execute specific actions on the board
 * based on the triggering player's actions. It supports both general execution and
 * targeted execution for specific player interactions.
 */
public class FieldTrigger {

    /**
     * Executes a general action on the board triggered by a specific player.
     *
     * @param boardManager the '{@link de.oth.board.BoardManager BoardManager}' instance managing the current game board
     * @param executor the identifier of the player triggering the action
     * @return a 'HashMap' where the key is the player identifier and the value is a
     *         'HashSet' of '{@link de.oth.board.BoardField BoardField}' objects affected by the action
     */
    public HashMap<Integer, HashSet<BoardField>> execute(BoardManager boardManager, Player executor) {
        return new HashMap<>();
    }

    /**
     * Executes a targeted action on the board triggered by a specific player, affecting
     * another player identified by the target parameter.
     *
     * <p>This method is primarily used for "Choice" actions, where a player interacts
     * with another player's fields. The target player is identified by the 'target'
     * parameter, which corresponds to the player identifier.</p>
     *
     * @param boardManager the '{@link de.oth.board.BoardManager BoardManager}' instance managing the current game board
     * @param executor the identifier of the player triggering the action
     * @param target the identifier of the target player affected by the action
     * @return a 'HashMap' where the key is the player identifier and the value is a
     *         'HashSet' of '{@link de.oth.board.BoardField BoardField}' objects affected by the action
     */
    public HashMap<Integer, HashSet<BoardField>> execute(BoardManager boardManager, Player executor, int payload) {
        return new HashMap<>();
    }
}