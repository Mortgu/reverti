package de.oth.manager.move;


import com.sun.security.jgss.GSSUtil;
import de.oth.Main;
import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.EvaluationManager;
import de.oth.board.evaluation.InitialEvaluation;
import de.oth.board.evaluation.SituationEvaluation;
import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;
import de.oth.board.utils.DirectionPair;
import de.oth.board.utils.MoveField;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;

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

    public MoveHandler(MoveHandler moveHandler) {
        this.boardManager = new BoardManager(moveHandler.getBoardManager());
        this.board = new Board(moveHandler.getBoard());
    }

    /// COPY CONSTRUCTOR NEEDED FOR MINIMAX


    public HashSet<BoardField> getMoves(int player, HashSet<BoardField> positions) {
        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : positions) {
            if (position.getRow() == 11 && position.getColumn() == 6) {
                System.out.println(" ");
            }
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
                        DirectionPair dirPair = neighbour.getDirectionPair(neighbour.getNeighbour(direction));
                        neighbour = neighbour.getNeighbour(direction);
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    neighbour = neighbour.getNeighbour(direction);
                }

                if (neighbour != null && count > 0 && board.hasOverrideStones() && neighbour.isFieldOfPlayer(player)) {
                    moves.add(neighbour);
                }

                if (neighbour != null && count > 0 && neighbour.getCharacterType().isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);
                }
            }
        }

        if (board.hasOverrideStones()) {
            moves.addAll(board.getPlayerPositions().get(9));
        }

        return moves;
    }

    private HashSet<BoardField> enclose(int player, BoardField start) {
        HashSet<BoardField> enclosed = new HashSet<>();
        if (start.getRow() == 9 && start.getColumn() == 43) {
            System.out.println(" ");
        }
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
                    DirectionPair directionPair1 = neighbour.getDirectionPair(neighbour.getNeighbour(direction));
                    BoardField oldNeighbour = neighbour;
                    neighbour = neighbour.getNeighbour(direction);
                    if (directionPair1 != null) direction = directionPair1.getInDir();
                    enclosedDirection.add(oldNeighbour);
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
            int owner;
            if (field.isCharacterType(CharacterType.EXPANSION)) {
                owner = 9;
            } else {
                owner = Integer.parseInt(String.valueOf(field.getCharacter()));
            }
            board.getPlayerPositions().get(owner).remove(field);
        }
        // 1.2 Überschreibsteine reduzieren, wenn ich am zug bin und es erforderlich ist
        if (player == boardManager.getPlayerIdentifier() && field.isAFieldOfAPlayer())
            board.decreaseOverrideStoneCount();

        CharacterType characterType = field.getCharacterType();
        board.get(field).setInteger(player);
        board.getPlayerPositions().get(player).add(field);

        // 2. Steine umdrehen & PlayerPositions updaten
        HashSet<BoardField> enclosed = enclose(player, field);
        //System.out.println("enclosed: " + enclosed);
        enclosed.forEach(enclose -> {
            if (enclose.isAFieldOfAPlayer()) {
                int owner;

                if (enclose.isCharacterType(CharacterType.EXPANSION)) owner = 9;
                else owner = Integer.parseInt(String.valueOf(enclose.getCharacter()));

                board.getPlayerPositions().get(owner).remove(enclose);
            }
            board.get(enclose).setInteger(player);
            board.getPlayerPositions().get(player).add(enclose);
        });

        // TODO: 3. Special Stones ausführen
        characterType.run(boardManager, player);
    }

    // TODO::
    public void throwBomb(BoardField bombField) {
        bombField.setCharacter('-');
    }

    public BoardField getRandomBombPosition() {
        Random random = new Random();

        int randomRow = random.nextInt(board.getHeight());
        int randomColumn = random.nextInt(board.getWidth());

        while (board.get(randomRow, randomColumn).isCharacterType(CharacterType.WALL)) {
            randomRow = random.nextInt(board.getHeight());
            randomColumn = random.nextInt(board.getWidth());
        }

        return board.get(randomRow, randomColumn);
    }

    public BoardManager getBoardManager() {
        return boardManager;
    }

    public Board getBoard() {
        return board;
    }
}
