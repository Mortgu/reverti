package de.oth.game.engine;

import de.oth.board.BoardField;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldType;
import de.oth.game.IntelligenceEngine;
import de.oth.move.TimeLimitExceeded;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class BombEngine extends IntelligenceEngine {

    private final Logger logger = Logger.getLogger("Bob");

    @Override
    public BoardField run(long timeLimit, double buffer) throws TimeLimitExceeded {
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < Math.max(0, timeLimit - buffer)) {
            System.out.println("time not exceeded");
            //throw new TimeLimitExceeded("Time limit exceeded!");
        }
        return null;
    }
}
