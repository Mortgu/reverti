package de.oth.move;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * A specialized MoveHandler that caches the results of move calculations
 * to improve performance by avoiding redundant computations.
 */
public class CachedMoveHandler extends MoveHandler {

    /**
     * Cached list of valid moves for the current player.
     */
    private List<BoardField> cachedMoves, cachedOverrideMoves;

    /**
     * The ID of the player for whom the moves are currently cached.
     */
    private int cachedMovesPlayerId = -1;

    /**
     * Flags indicating whether the move caches are outdated.
     */
    private boolean movesCacheDirty = true, overrideMovesCacheDirty = true;

    /**
     * Constructs a CachedMoveHandler with the specified board.
     *
     * @param board The game board to be used by this handler.
     */
    public CachedMoveHandler(Board board) {
        super(board);
    }

    /**
     * Constructs a CachedMoveHandler by copying the state of another MoveHandler.
     *
     * @param moveHandler The MoveHandler to copy.
     */
    public CachedMoveHandler(MoveHandler moveHandler) {
        super(moveHandler);
    }

    /**
     * Retrieves the list of valid moves for the specified player.
     * If the cache is outdated, it recalculates the moves and updates the cache.
     *
     * @param player The player for whom to retrieve valid moves.
     * @return A list of valid moves for the player.
     */
    @Override
    public List<BoardField> getMoves(Player player) {
        if (movesCacheDirty || cachedMovesPlayerId != player.getId() || cachedMoves == null) {
            cachedMoves = super.getMoves(player);
            cachedMovesPlayerId = player.getId();
            movesCacheDirty = false;
        }

        return cachedMoves;
    }

    /**
     * Retrieves the list of override moves for the specified player.
     * If the cache is outdated, it recalculates the override moves and updates the cache.
     *
     * @param player The player for whom to retrieve override moves.
     * @return A list of override moves for the player.
     */
    @Override
    public List<BoardField> getOverrideMoves(Player player) {
        if (overrideMovesCacheDirty || cachedMovesPlayerId != player.getId() || cachedOverrideMoves == null) {
            cachedOverrideMoves = super.getOverrideMoves(player);
            cachedMovesPlayerId = player.getId();
            overrideMovesCacheDirty = false;
        }

        return cachedOverrideMoves;
    }

    /**
     * Executes a move for the specified player and invalidates the move caches.
     *
     * @param field  The field where the move is made.
     * @param player The player making the move.
     */
    @Override
    public int move(BoardField field, Player player) {
        int flipped = super.move(field, player);

        movesCacheDirty = true;
        overrideMovesCacheDirty = true;

        return flipped;
    }

    /**
     * Undoes the last move and invalidates the move caches.
     */
    @Override
    public void undoMove() {
        super.undoMove();

        movesCacheDirty = true;
        overrideMovesCacheDirty = true;
    }

    /**
     * Invalidates all cached move data, forcing recalculation on the next access.
     */
    public void invalidateCache() {
        movesCacheDirty = true;
        overrideMovesCacheDirty = true;
    }
}