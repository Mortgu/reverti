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
            System.out.println(position + "=");
            position.getNeighbours().forEach(((directionPair, boardField) -> {
                HashSet<BoardField> temp = new HashSet<>();
                int count = 0;

                BoardField neighbour = position.getNeighbour(directionPair.getOutDir());

                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    System.out.println(neighbour);
                    if (board.hasOverrideStones() && count > 0) {
                        temp.add(neighbour);
                    }

                    count++;
                    neighbour = neighbour.getNeighbour(directionPair.getOutDir());
                }

                if (neighbour != null && neighbour.getNeighbour(directionPair.getOutDir()) == null) {
                    if (board.hasOverrideStones() && count > 0) {
                        moves.addAll(temp);
                    }
                }

                if (neighbour != null && count > 0 && neighbour.getCharacterType().isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);
                }
            }));
        }

        return moves;
    }

    private HashSet<BoardField> enclose(int player, BoardField start) {
        HashSet<BoardField> enclosed = new HashSet<>();

        start.getNeighbours().forEach((directionPair, field) -> {
            HashSet<BoardField> directionEnclosed = new HashSet<>();

            BoardField next = field;

            while (next != null && next.isEnemyOf(player)) {
                directionEnclosed.add(next);
                next = next.getNeighbour(directionPair.getOutDir());
            }

            enclosed.addAll(directionEnclosed);
        });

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
