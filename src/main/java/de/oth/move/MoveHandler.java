package de.oth.move;

import de.oth.Main;
import de.oth.board.*;
import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;
import de.oth.board.triggers.FieldTrigger;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.utils.BoardUtilities;

import java.util.*;

/**
 * The 'MoveHandler' class manages player moves on the game board. It provides
 * methods to calculate valid moves,
 * execute moves, undo moves, and perform minimax calculations for AI
 * decision-making.
 */
public class MoveHandler {

    private final BoardManager boardManager;
    private final Board board;

    private int nodeCount = 0;

    private Stack<MoveSnapshot> undoStack = new Stack<>();

    /**
     * Constructs a 'MoveHandler' with the given '{@link de.oth.board.BoardManager
     * BoardManager}'.
     *
     * @param boardManager the '{@link de.oth.board.BoardManager BoardManager}'
     *                     instance managing the game board
     */
    public MoveHandler(BoardManager boardManager) {
        this.boardManager = boardManager;
        this.board = boardManager.getBoard();
    }

    /**
     * Copy constructor for 'MoveHandler'.
     *
     * @param moveHandler the 'MoveHandler' instance to copy
     */
    public MoveHandler(MoveHandler moveHandler) {
        this.boardManager = new BoardManager(moveHandler.getBoardManager());
        this.board = new Board(moveHandler.getBoard());
        this.undoStack = new Stack<>();
        moveHandler.undoStack.forEach(snapshot -> this.undoStack.push(new MoveSnapshot(snapshot)));
    }

    /**
     * Calculates all valid moves for a player based on their current positions.
     *
     * @param player    the player identifier
     * @param positions the current positions of the player
     * @return a set of valid '{@link de.oth.board.BoardField BoardField}' moves
     */
    public HashSet<BoardField> getMoves(int player, HashSet<BoardField> positions) {
        if (positions.isEmpty())
            return new HashSet<>();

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
                int accumulatedScore = 0;

                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    if (board.hasOverrideStones() && count > 0) {
                        moves.add(neighbour);
                    }

                    if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                neighbour.getNeighbour(direction));
                        neighbour = neighbour.getNeighbour(direction);
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        count++;
                        continue;
                    }

                    count++;
                    accumulatedScore += neighbour.getScore();
                    neighbour = neighbour.getNeighbour(direction);
                }

                // Dynamische Gewichtung für Inversionsfelder
                if (neighbour != null && neighbour.isCharacterType(CharacterType.INVERSION)) {
                    // Prüfe, ob der Spieler die meisten Steine hat
                    boolean hasMostStones = board.getPlayerPositions().values().stream()
                            .allMatch(other -> other.size() <= board.getPositionsOf(player).size());

                    // Reduziere den Score, wenn der Spieler führt
                    if (hasMostStones) {
                        accumulatedScore -= 50; // Anpassbarer Wert
                    }
                }

                if (neighbour != null && count > 0 && board.hasOverrideStones() && neighbour.isFieldOfPlayer(player)) {
                    moves.add(neighbour);
                    updateCapturePotential(neighbour, count);
                    neighbour.setScore(accumulatedScore);
                }

                if (neighbour != null && count > 0 && neighbour.getFieldProcessor().isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);
                    updateCapturePotential(neighbour, count);
                    neighbour.setScore(accumulatedScore);
                }
            }
        }

        if (board.hasOverrideStones()) {
            moves.addAll(board.getPositionsOf(9));
        }

        return moves;
    }

    private void updateCapturePotential(BoardField field, int potential) {
        field.setCapturedStonesCount(potential);

        HashSet<BoardField> enclosed = enclose(boardManager.getPlayerIdentifier(), field);
        for (BoardField enclosedField : enclosed) {
            enclosedField.setCapturedStonesCount(potential);
        }
    }

    /**
     * Calculates the best moves for a player, considering weights and scores.
     *
     * @param player    the player identifier
     * @param positions the current positions of the player
     * @return a list of the best weighted moves
     */
    public List<WeightedMove> getBestMoves(int player, HashSet<BoardField> positions) {
        Set<WeightedMove> moves = new HashSet<>();

        for (BoardField position : positions) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (boardManager.hasTransition(position.getRow(), position.getColumn(), direction))
                    direction = directionPair.getInDir();

                int enclosedEnemies = 0;
                int accumulatedScore = 0;

                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    WeightedMove weightedMove = new WeightedMove();
                    HashSet<BoardField> enclosed = enclose(player, neighbour);
                    weightedMove.setEnclosingEnemies(weightedMove.getEnclosingEnemies() + enclosed.size());

                    if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                        DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                neighbour.getNeighbour(direction));
                        neighbour = neighbour.getNeighbour(direction);
                        if (dirPair != null)
                            direction = dirPair.getInDir();
                        enclosedEnemies++;
                        continue;
                    }
                    weightedMove.setAccumulatedScore(accumulatedScore);
                    weightedMove.setBoardField(neighbour);

                    moves.add(weightedMove);

                    enclosedEnemies++;
                    accumulatedScore += neighbour.getScore();
                    neighbour = neighbour.getNeighbour(direction);
                }

                // Dynamische Gewichtung für Inversionsfelder
                if (neighbour != null && neighbour.isCharacterType(CharacterType.INVERSION)) {
                    // Prüfe, ob der Spieler die meisten Steine hat
                    boolean hasMostStones = board.getPlayerPositions().values().stream()
                            .allMatch(other -> other.size() <= board.getPositionsOf(player).size());

                    // Reduziere den Score, wenn der Spieler führt
                    if (hasMostStones) {
                        accumulatedScore -= 50; // Anpassbarer Wert
                    }
                }

                if (neighbour != null && neighbour.isFieldOfPlayer(player) && board.getOverrideStoneCount() > 0
                        && enclosedEnemies > 1)
                    neighbour = neighbour.getNeighbour(BoardUtilities.invertDirection(direction));

                if (neighbour != null && enclosedEnemies > 0 && board.getOverrideStoneCount() > 0)
                    moves.add(new WeightedMove(neighbour, accumulatedScore));

            }
        }

        List<WeightedMove> list = new ArrayList<>(moves);
        list.sort((a, b) -> Integer.compare(b.getEnclosingEnemies(), a.getEnclosingEnemies()));
        return list.subList(0, Math.min(4, moves.size()));
    }

    private HashSet<BoardField> enclose(int player, BoardField start) {
        HashSet<BoardField> enclosed = new HashSet<>();

        for (Map.Entry<DirectionPair, BoardField> entry : start.getNeighbours().entrySet()) {
            HashSet<BoardField> enclosedDirection = new HashSet<>();
            int threateningMoves = 0; // Zähler für bedrohende Züge

            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();

            BoardField neighbour = start.getNeighbour(direction);

            if (boardManager.hasTransition(start.getRow(), start.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            while (neighbour != null && neighbour.isEnemyOf(player)) {
                if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                    DirectionPair dirPair = neighbour.getDirectionPair(direction, neighbour.getNeighbour(direction));
                    BoardField oldNeighbour = neighbour;
                    neighbour = neighbour.getNeighbour(direction);
                    if (dirPair != null)
                        direction = dirPair.getInDir();
                    enclosedDirection.add(oldNeighbour);

                    threateningMoves++;
                    continue;
                }

                enclosedDirection.add(neighbour);
                threateningMoves++;
                neighbour = neighbour.getNeighbour(direction);
            }

            // TODO: isFieldOfPlayer Korrekt?
            if (neighbour != null && neighbour.isFieldOfPlayer(player) && !neighbour.equals(start)) {
                enclosed.addAll(enclosedDirection);
                for (BoardField enclosedField : enclosedDirection) {
                    enclosedField.setThreateningMovesCount(threateningMoves); // Setze threateningMovesCount
                }
            }
        }
        return enclosed;
    }

    /**
     * Executes a move for a player on the specified field.
     *
     * @param field  the '{@link de.oth.board.BoardField BoardField}' to move to
     * @param player the player identifier
     */
    public void move(BoardField field, int player) {
        if (field == null || player < 0 || player > 8)
            return;

        MoveSnapshot snapshot = new MoveSnapshot(field);
        snapshot.setField(field);
        snapshot.setOverrideStoneCount(board.getOverrideStoneCount());

        // Save all current player positions
        snapshot.setPlayerPositions(board.getPlayerPositions());

        // Schließt auch expansions steine ein
        if (field.isAFieldOfAPlayer()) {
            int previousOwner = field.isCharacterType(CharacterType.EXPANSION) ? 9
                    : Integer.parseInt(String.valueOf(field.getCharacter()));

            HashSet<BoardField> playerPositions = board.getPositionsOf(previousOwner);
            // snapshot.setPreviousPlayerPositions(playerPositions);
            playerPositions.remove(field);
        }

        // TODO: NEEDS WORK
        if (field.isFieldOfPlayer(player) || field.isAFieldOfAPlayer())
            board.getPlayerOverrides().put(player, board.getPlayerOverrides().get(player) - 1);

        // Überschreibsteine reduzieren, wenn ich am zug bin und es erforderlich ist
        if (player == boardManager.getPlayerIdentifier() && field.isAFieldOfAPlayer())
            board.decreaseOverrideStoneCount();

        // Den Zug auf dem Board setzen -> Ursprüngliches Feld wurde oben im snapshot
        // gespeichert!
        board.get(field).setInteger(player);

        // Ursprüngliche Spieler Positionen speichen und aktuelle Positionen um feld
        // erweitern
        // snapshot.setPlayerPositions(board.getPositionsOf(player));
        board.getPositionsOf(player).add(field);

        // Eingeschlossene Steine umdrehen Spieler Positionen ergänzen
        HashSet<BoardField> enclosedFields = enclose(player, field);
        // Speichere ursprüngliche Felder
        snapshot.setEnclosedPreviousOwners(enclosedFields);

        // Eingeschlossene Steine auf dem Brett setzen
        for (BoardField enclosedField : enclosedFields) {
            // Wenn das Feld einem Spieler gehört hat oder ein Expansions stein ist ->
            // PlayerPositions updaten.
            if (enclosedField.isAFieldOfAPlayer()) {
                int previousOwner = enclosedField.isCharacterType(CharacterType.EXPANSION) ? 9
                        : Integer.parseInt(String.valueOf(enclosedField.getCharacter()));

                // Eingeschlossenes Feld von den Positionen vom alten Besitzer entfernen!
                board.getPositionsOf(previousOwner).remove(enclosedField);
            }

            // Feld setzen
            board.get(enclosedField).setInteger(player);

            // Position ergänzen
            board.getPlayerPositions().get(player).add(enclosedField);
        }

        HashMap<Integer, HashSet<BoardField>> triggerSnapshot;
        FieldTrigger fieldTrigger = snapshot.getField().getFieldProcessor().getFieldTrigger();

        if (snapshot.getField().isCharacterType(CharacterType.CHOICE)) {
            System.out.println("Choice triggered! On " + snapshot.getField());
            triggerSnapshot = fieldTrigger.execute(boardManager, player,
                    snapshot.getField().getCharacterType().getServerByte());
            snapshot.setTriggerSnapshot(triggerSnapshot);
        } else if (snapshot.getField().isCharacterType(CharacterType.INVERSION)) {
            System.out.println("Inversion triggered! On " + snapshot.getField());
            triggerSnapshot = fieldTrigger.execute(boardManager, player);
            snapshot.setTriggerSnapshot(triggerSnapshot);
        } else if (snapshot.getField().isCharacterType(CharacterType.BONUS)) {
            System.out.println("Bonus triggered! On " + snapshot.getField());
            triggerSnapshot = fieldTrigger.execute(boardManager, player);
            snapshot.setTriggerSnapshot(triggerSnapshot);
        }

        undoStack.push(snapshot);
    }

    /**
     * Undoes the last move made, restoring the previous game state.
     */
    public void undoMove() {
        // System.out.println("-> undoMove");
        if (undoStack.isEmpty())
            return;

        MoveSnapshot snapshot = undoStack.pop();

        // Undo FieldTriggers
        /*
         * HashMap<Integer, HashSet<BoardField>> triggerSnapshot =
         * snapshot.getTriggerSnapshot();
         * triggerSnapshot.forEach((previousOwner, fields) -> {
         * fields.forEach(board::set);
         * });
         */
        snapshot.getTriggerSnapshot().forEach((player, fields) -> {
            fields.forEach(field -> {
                BoardField targetField = board.get(field.getRow(), field.getColumn());
                targetField.setInteger(player); // Setzt den ursprünglichen Besitzer
            });
        });

        // Undo field
        board.set(snapshot.getField());

        // Undo enclosed
        snapshot.getEnclosedPreviousOwners().forEach(board::set);

        // Undo overrideStoneCount
        board.setOverrideStoneCount(snapshot.getOverrideStoneCount());

        // Undo PlayerPositions TODO:
        HashMap<Integer, HashSet<BoardField>> originalPositions = snapshot.getPlayerPositions();
        board.setPlayerPositions(originalPositions);
    }

    /**
     * Throws a bomb on the specified field, setting it as a wall.
     *
     * @param bombField the '{@link de.oth.board.BoardField BoardField}' where the
     *                  bomb is thrown
     */
    public void throwBomb(BoardField bombField) {
        bombField.setCharacter('-');
    }

    /**
     * Gets a random valid position for placing a bomb.
     *
     * @return a random '{@link de.oth.board.BoardField BoardField}' for the bomb
     */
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

    /**
     * Performs the minimax algorithm to calculate the best move for a player.
     *
     * @param depth       the depth of the minimax tree
     * @param player      the player identifier
     * @param moveHandler the 'MoveHandler' instance to use
     * @return the result of the minimax calculation
     */
    public TreeResult minimax(int depth, int player, MoveHandler moveHandler) {
        // Startzeit erfassen
        nodeCount = 0;

        long startTime = System.currentTimeMillis();
        boolean isCurrentPlayer = (boardManager.getPlayerIdentifier() == player);
        // immer max player
        TreeResult result = minimaxRecursive(depth, player, moveHandler, isCurrentPlayer, 0, 0);
        long duration = System.currentTimeMillis() - startTime;

        result.setVisitedNodes(nodeCount);
        result.setTime(duration);

        return result;

    }

    /**
     * Recursive helper method for the minimax algorithm.
     *
     * @param depth        the depth of the minimax tree
     * @param player       the player identifier
     * @param moveHandler  the 'MoveHandler' instance to use
     * @param isMaximizing whether the current player is maximizing
     * @param alpha        the alpha value for pruning
     * @param beta         the beta value for pruning
     * @return the result of the minimax calculation
     */
    private TreeResult minimaxRecursive(int depth, int player, MoveHandler moveHandler, boolean isMaximizing, int alpha,
            int beta) {
        // System.out.println("-> Minimax");

        // 1. Alle Validen Züge für das aktuelle board und den aktuellen spieler
        // berechnen
        // Kopiert den MoveHandler und das Board
        // HashSet<BoardField> validMoves = moveHandler.getMoves(player,
        // moveHandler.getBoard().getPlayerPositions().get(player));

        if (depth == 0) {
            return new TreeResult(null,
                    Main.getBoardEvaluator().getScore(Main.getBoardManager().getPlayerIdentifier()));
        }

        nodeCount++; // Zähler erhöhen

        int nextPlayer = (player % board.getPlayerCount()) + 1;

        /**
         * Überspringt disqualifizierte Spieler, nicht Spieler die nur keine Steine mehr
         * haben, aber noch überschreibstein!
         */
        while (board.getPlayerDisqualified().get(player) && nextPlayer != player) {
            nextPlayer = (nextPlayer % board.getPlayerCount()) + 1;
        }

        HashSet<BoardField> validMoves = moveHandler.getMoves(player,
                moveHandler.getBoard().getPlayerPositions().get(player));

        if (validMoves.isEmpty()) {
            player = (player % boardManager.getBoard().getPlayerCount()) + 1;
            if (boardManager.getPlayerIdentifier() == player) {
                isMaximizing = true;
            } else {
                isMaximizing = false;
            }
            return minimaxRecursive(depth, player, moveHandler, isMaximizing, alpha, beta);
        }

        TreeResult bestResult = null;
        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField field : validMoves) {
            // schlechte benennung

            moveHandler.move(field, player);

            TreeResult result = minimaxRecursive(depth - 1, nextPlayer, moveHandler,
                    (boardManager.getPlayerIdentifier() == nextPlayer), alpha, beta);
            // ohne objekte lösen
            // board.print(); // oder eigene printMap

            moveHandler.undoMove();

            /*
             * if (result == null)
             * continue;
             */
            // wenn dann exception hier, aber Fall wahrscheinlich nicht möglich

            // Besuchte Knoten für diesen Zug: Differenz aus globaler Zählung

            if (isMaximizing) {
                if (result.getScore() > extremeEval) {
                    extremeEval = result.getScore();
                    bestResult = new TreeResult(field, extremeEval);

                }
                alpha = Math.max(alpha, extremeEval);
            } else {
                if (result.getScore() < extremeEval) {
                    extremeEval = result.getScore();
                    bestResult = new TreeResult(field, extremeEval);

                }
                beta = Math.min(beta, extremeEval);
            }

            // Alpha-Beta Pruning
            if (alpha >= beta) {
                // break;
            }
        }

        return bestResult;
    }

    public int getNodeCount() {
        return nodeCount;
    }

    public void increaseCount() {
        nodeCount++;
    }

    public BoardManager getBoardManager() {
        return boardManager;
    }

    public Board getBoard() {
        return board;
    }
}
