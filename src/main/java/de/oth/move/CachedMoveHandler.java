package de.oth.move;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.game.TimeLimitExceeded;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class CachedMoveHandler extends MoveHandler {

    private List<BoardField> cachedMoves, cachedOverrideMoves;

    private int cachedMovesPlayerId = -1;

    private boolean movesCacheDirty = true, overrideMovesCacheDirty = true;

    public CachedMoveHandler(Board board) {
        super(board);
    }

    public CachedMoveHandler(MoveHandler moveHandler) {
        super(moveHandler);
    }

    @Override
    public List<BoardField> getMoves(Player player, long startTime, long timeLimit) {
        if (movesCacheDirty || cachedMovesPlayerId != player.getId() || cachedMoves == null) {
            cachedMoves = new ArrayList<>(super.getMoves(player, startTime, timeLimit));
            cachedMovesPlayerId = player.getId();
            movesCacheDirty = false;
        }

        return cachedMoves;
    }

    @Override
    public List<BoardField> getOverrideMoves(Player player, long startTime, long timeLimit) throws TimeLimitExceeded {
        if (overrideMovesCacheDirty || cachedMovesPlayerId != player.getId() || cachedOverrideMoves == null) {
            cachedOverrideMoves = new ArrayList<>(super.getOverrideMoves(player, startTime, timeLimit));
            cachedMovesPlayerId = player.getId();
            overrideMovesCacheDirty = false;
        }

        return cachedOverrideMoves;
    }

    @Override
    public void move(BoardField field, Player player) {
        super.move(field, player);

        movesCacheDirty = true;
        overrideMovesCacheDirty = true;
    }

    @Override
    public void undoMove() {
        super.undoMove();

        movesCacheDirty = true;
        overrideMovesCacheDirty = true;
    }

    public void invalidateCache() {
        movesCacheDirty = true;
        overrideMovesCacheDirty = true;
    }
}
