package de.oth.manager.move;


import com.sun.security.jgss.GSSUtil;
import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;
import de.oth.board.utils.DirectionPair;
import de.oth.board.utils.MoveField;

import java.util.HashSet;
import java.util.Map;

/**
 * MoveManager is initialized with a board.
 */
public class MoveHandler {

    private final BoardManager boardManager;
    private final Board board;

    public MoveHandler(BoardManager boardManager) {
        this.boardManager = boardManager;
        this.board = boardManager.getBoard();
    }

    public HashSet<BoardField> getMoves(int player, HashSet<BoardField> positions) {
        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : positions) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (boardManager.hasTransition(position.getRow(), position.getColumn(), directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 0;


                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    if (board.hasOverrideStones() && count > 0) {
                        moves.add(neighbour);
                    }

                    if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                        neighbour = neighbour.getNeighbour(direction);
                        direction = neighbour.getDirectionPair(neighbour.getNeighbour(direction)).getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    neighbour = neighbour.getNeighbour(direction);
                }

                if (neighbour != null && count > 0 && neighbour.getCharacterType().isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);
                }
            }
        }

        return moves;
    }

    private HashSet<BoardField> enclose(int player, BoardField start) {
        HashSet<BoardField> enclosed = new HashSet<>();

        for (Map.Entry<DirectionPair, BoardField> entry : start.getNeighbours().entrySet()) {
            HashSet<BoardField> enclosedDirection = new HashSet<>();

            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();

            BoardField neighbour = start.getNeighbour(direction);

            if (boardManager.hasTransition(start.getRow(), start.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            while (neighbour != null && neighbour.isEnemyOf(player)) {
                if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                    neighbour = neighbour.getNeighbour(direction);
                    direction = neighbour.getDirectionPair(neighbour.getNeighbour(direction)).getInDir();
                    enclosedDirection.add(neighbour);
                    continue;
                }

                enclosedDirection.add(neighbour);
                neighbour = neighbour.getNeighbour(direction);
            }

            if (neighbour != null && neighbour.isFieldOfPlayer(player)) {
                enclosed.addAll(enclosedDirection);
            }
        }
        return enclosed;
    }

    public void move(BoardField field, int player) {
        if (field == null || player < 0 || player > 8) return;

        // 1. PlayerPositions updaten & Zug setzen
        if (field.isAFieldOfAPlayer()) {
            int owner = Integer.parseInt(String.valueOf(field.getCharacter()));
            board.getPlayerPositions().get(owner).remove(field);
        }

        field.setInteger(player);
        board.getPlayerPositions().get(player).add(field);

        // 1.2 Überschreibsteine reduzieren, falls erforderlich
        if (field.isAFieldOfAPlayer())
            board.decreaseOverrideStoneCount();

        // 2. Steine umdrehen & PlayerPositions updaten
        HashSet<BoardField> enclosed = enclose(player, field);
        System.out.println("enclosed: " + enclosed);
        enclosed.forEach(enclose -> {
            if (enclose.isAFieldOfAPlayer()) {
                int owner = Integer.parseInt(String.valueOf(enclose.getCharacter()));
                board.getPlayerPositions().get(owner).remove(enclose);
            }
            enclose.setInteger(player);
            board.getPlayerPositions().get(player).add(enclose);
        });


        // 3. Special Stones ausführen
    }

    public BoardManager getBoardManager() {
        return boardManager;
    }

    public Board getBoard() {
        return board;
    }
}
