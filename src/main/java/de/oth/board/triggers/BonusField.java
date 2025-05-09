package de.oth.board.triggers;

import de.oth.board.BoardField;
import de.oth.board.BoardManager;

import java.util.HashMap;
import java.util.HashSet;

public class BonusField extends FieldTrigger {

    @Override
    public HashMap<Integer, HashSet<BoardField>> execute(BoardManager boardManager, int executor, int target) {
        if (target == 20) {
            boardManager.getBoard().getPlayer(executor).increaseBombCount();
        } else if (target == 21) {
            boardManager.getBoard().getPlayer(executor).increaseOverrideStoneCount();
        }

        return new HashMap<>();
    }
}
