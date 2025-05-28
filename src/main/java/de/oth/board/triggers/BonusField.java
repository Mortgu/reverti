package de.oth.board.triggers;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.Player;

import java.util.HashMap;
import java.util.HashSet;

public class BonusField extends FieldTrigger {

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
