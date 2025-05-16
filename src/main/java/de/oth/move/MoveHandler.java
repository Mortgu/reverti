package de.oth.move;

import de.oth.board.*;
import de.oth.board.types.FieldProcessor;
import de.oth.board.types.FieldState;
import de.oth.board.triggers.FieldTrigger;
import de.oth.board.triggers.utils.DirectionPair;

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
    private final BoardEvaluator boardEvaluator;

    private int totalNodes = 0;
    private int interiorNodes = 0;
    private int leafNodes = 0;
    private int totalMoves = 0;

    private long startTime;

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
        this.boardEvaluator = new BoardEvaluator(board);
    }

    /**
     * Copy constructor for 'MoveHandler'.
     *
     * @param moveHandler the 'MoveHandler' instance to copy
     */
    // public MoveHandler(MoveHandler moveHandler) {
    // this.boardManager = new BoardManager(moveHandler.getBoardManager());
    // this.board = new Board(moveHandler.getBoard());
    // this.undoStack = new Stack<>();
    // this.totalNodes = moveHandler.getTotalNodes();
    // moveHandler.undoStack.forEach(snapshot -> this.undoStack.push(snapshot));
    // }

    /**
     * Calculates all valid moves for a player based on their current positions.
     *
     * @param player    the player identifier
     * @param positions the current positions of the player
     * @return a set of valid '{@link de.oth.board.BoardField BoardField}' moves
     *
     *         TODO: Als Argument reicht das Objekt des Spielers. Aus diesem lassen
     *         sich Positionen und id herauslesen!
     */
    public HashSet<BoardField> getMoves(Player player) {
        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : player.getPositions()) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (boardManager.hasTransition(position.getRow(), position.getColumn(), directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 0;

                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    /*if (board.getPlayers().get(player).hasOverrideStones() && count > 0) {
                        moves.add(neighbour);
                    }*/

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
                    neighbour = neighbour.getNeighbour(direction);
                }

                /*if (neighbour != null && count > 0 && board.getPlayer(player).hasOverrideStones()
                        && neighbour.isFieldOfPlayer(player)) {
                    moves.add(neighbour);
                    neighbour.addToScore(count * 10);
                    neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                }*/

                if (neighbour != null && count > 0 && neighbour.getFieldProcessor().isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);
                    neighbour.addToScore(count * 10);
                    neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                }
            }
        }

        /*if (board.getPlayers().get(player).hasOverrideStones()) {
            moves.addAll(board.getPositionsOf(9));
        }*/

        if (moves.isEmpty() && player.hasOverrideStones()) {
            return getOverrideMoves(player);
        }

        return moves;
    }

    /**
     * Diese Funktion soll nur alle validen Überschreibstein Züge berechnen. Evt. auch nur einen Zug pro Richtung?
     * @return
     */
    public HashSet<BoardField> getOverrideMoves(Player player) {
        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : player.getPositions()) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                if (entry.getValue().isFieldState(FieldState.FREE)) continue;

                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (boardManager.hasTransition(position.getRow(), position.getColumn(), directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 0;

                while (neighbour != null && neighbour.getNeighbour(direction) != null && neighbour.getNeighbour(direction).isEnemyOf(player)) {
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
                    neighbour = neighbour.getNeighbour(direction);
                }

                if (neighbour == null || count <= 0) {
                    continue;
                }

                if (neighbour.getNeighbour(direction) == null) {
                    moves.add(neighbour);
                    continue;
                }

                // Wen das Feld eine position von uns ist.
                if (player.getPositions().contains(neighbour.getNeighbour(direction))) {
                    moves.add(neighbour);
                    continue;
                }
            }
        }

        return moves;
    }

    public HashSet<BoardField> getAllMoves(Player player) {
        HashSet<BoardField> moves = new HashSet<>();

        for (BoardField position : player.getPositions()) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                DirectionPair directionPair = entry.getKey();
                int direction = directionPair.getOutDir();
                BoardField neighbour = position.getNeighbour(direction);

                if (boardManager.hasTransition(position.getRow(), position.getColumn(), directionPair.getOutDir())) {
                    direction = directionPair.getInDir();
                }

                int count = 0;

                while (neighbour != null && neighbour.isEnemyOf(player)) {
                    if (player.hasOverrideStones() && count > 0) {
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
                    neighbour = neighbour.getNeighbour(direction);
                }

                if (neighbour != null && count > 0 && player.hasOverrideStones()
                        && player.getPositions().contains(neighbour)) {
                    moves.add(neighbour);
                    neighbour.addToScore(count * 10);
                    neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                }

                if (neighbour != null && count > 0 && neighbour.getFieldProcessor().isFieldState(FieldState.FREE)) {
                    moves.add(neighbour);
                    neighbour.addToScore(count * 10);
                    neighbour.setCapturedStonesCount(neighbour.getCapturedStonesCount() + count);
                }
            }
        }

        if (player.hasOverrideStones()) {
            moves.addAll(board.getPositionsOf(9));
        }

        return moves;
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
    public void move(BoardField field, Player player, int payload) {
        if (field == null || player == null)
            return;

        MoveSnapshot snapshot = new MoveSnapshot(field);
        // snapshot.setField(field);

        // Save all players
        // TODO: Optimize so that only affected players are saved. BRAUCH 2,730 ms zum
        // executen
        snapshot.setPlayers(board.getPlayers());

        // HashSet<Integer> affectedPlayers = new HashSet<>();
        // affectedPlayers.add(player.getId()); // Spieler der den Zug gemacht hat

        // Schließt auch expansions steine ein
        if (field.isAFieldOfAPlayer()) {
            int previousOwner = field.isFieldProcessor(FieldProcessor.EXPANSION) ? 9
                    : Integer.parseInt(String.valueOf(field.getCharacter()));

            HashSet<BoardField> playerPositions = board.getPositionsOf(previousOwner);
            // snapshot.setPreviousPlayerPositions(playerPositions);
            playerPositions.remove(field);
        }

        // Überschreibsteine reduzieren, wenn ich am zug bin und es erforderlich ist
        if (field.isAFieldOfAPlayer())
            player.decreaseOverrideStoneCount();

        // Den Zug auf dem Board setzen -> Ursprüngliches Feld wurde oben im snapshot
        // gespeichert!
        board.get(field).setInteger(player.getId());

        // Ursprüngliche Spieler Positionen speichen und aktuelle Positionen um feld
        // erweitern
        // snapshot.setPlayerPositions(board.getPositionsOf(player));
        player.addPosition(field);

        // Eingeschlossene Steine umdrehen Spieler Positionen ergänzen
        HashSet<BoardField> enclosedFields = enclose(player.getId(), field);
        // Speichere ursprüngliche Felder
        snapshot.setEnclosedPreviousOwners(enclosedFields);

        // Eingeschlossene Steine auf dem Brett setzen
        for (BoardField enclosedField : enclosedFields) {
            // Wenn das Feld einem Spieler gehört hat oder ein Expansions stein ist ->
            // PlayerPositions updaten.
            if (enclosedField.isAFieldOfAPlayer()) {
                int previousOwner = enclosedField.isFieldProcessor(FieldProcessor.EXPANSION) ? 9
                        : Integer.parseInt(String.valueOf(enclosedField.getCharacter()));

                // Eingeschlossenes Feld von den Positionen vom alten Besitzer entfernen!
                board.getPlayer(previousOwner).removePosition(enclosedField);

                // Betroffenen Spieler in der 'affectedPlayers' liste speichern
                // affectedPlayers.add(previousOwner);
            }

            // Feld setzen
            board.get(enclosedField).setInteger(player.getId());

            // Position hinzufügen
            player.addPositions(enclosedFields);
        }

        // Nur betroffene Spieler Kopieren
        // snapshot.setAffectedPlayers(board.getPlayers(), affectedPlayers);

        FieldTrigger fieldTrigger = snapshot.getField().getFieldProcessor().getFieldTrigger();

        if (fieldTrigger != null) {
            // System.out.println("move: " + field + ", field trigger: " + fieldTrigger);
            HashMap<Integer, HashSet<BoardField>> triggerSnapshot = fieldTrigger.execute(boardManager, player,
                    snapshot.getField().getFieldProcessor().getMessageContent());

            snapshot.setTriggerSnapshot(triggerSnapshot);
        }

        undoStack.push(snapshot);
    }

    /**
     * Undoes the last move made, restoring the previous game state.
     */
    public void undoMove() {
        if (undoStack.isEmpty())
            return;

        MoveSnapshot snapshot = undoStack.pop();

        // Undo FieldTriggers
        snapshot.getTriggerSnapshot().forEach((player, fields) -> {
            fields.forEach(field -> {
                BoardField targetField = board.get(field.getRow(), field.getColumn());
                targetField.setInteger(player); // Setzt den ursprünglichen Besitzer
            });
        });

        // Undo field
        board.set(snapshot.getField());

        // Undo enclosed
        // snapshot.getEnclosedPreviousOwners().forEach(board::set);
        snapshot.getEnclosedPreviousOwners().forEach((field) -> {
            board.set(field);
        });

        // Undo Players
        // board.setPlayers(snapshot.getPlayers());

        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            entry.getValue().getPositions().clear();
        }

        for (Map.Entry<Integer, Player> entry : snapshot.getPlayers().entrySet()) {
            for (BoardField position : entry.getValue().getPositions()) {
                board.getPlayer(entry.getKey()).addPosition(position);
            }
            board.getPlayer(entry.getKey()).setOverrideStoneCount(entry.getValue().getOverrideStoneCount());
            board.getPlayer(entry.getKey()).setBombStoneCount(entry.getValue().getBombStoneCount());
        }

        /*
         * for (Map.Entry<Integer, Player> entry : snapshot.getPlayers().entrySet()) {
         * Player currentPlayer = board.getPlayer(entry.getKey());
         * currentPlayer.getPositions().clear();
         * currentPlayer.getPositions().addAll(entry.getValue().getPositions());
         *
         * currentPlayer.setOverrideStoneCount(entry.getValue().getOverrideStoneCount())
         * ;
         * currentPlayer.setBombStoneCount(entry.getValue().getBombStoneCount());
         * }
         */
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

        while (board.get(randomRow, randomColumn).isFieldProcessor(FieldProcessor.WALL)) {
            randomRow = random.nextInt(board.getHeight());
            randomColumn = random.nextInt(board.getWidth());
        }

        return board.get(randomRow, randomColumn);
    }

    // TODO: Bessere Lösung finden um zu bestimmen ob ein Spielende im Baum erreicht
    // wurde. Zum Beispiel durch eine
    // Funktion ähnlich zu getMoves die aber true return sobald auch nur 1 Zug
    // gefunden wurde. (evt. hasValidMove)
    public boolean isGameOver() {
        for (Player player : board.getPlayers().values()) {
            if (!player.isDisqualified() && !getMoves(player).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public boolean GameIsOver() {
        Player[] activePlayers = board.getActivePlayersAsArray();
        for (Player player : activePlayers) {
            // Annahme: Wenn Override Stone vorhanden gibt es eigentlich immer einen Zug
            return !player.hasOverrideStones();
        }

        for (Player player : activePlayers) {
            HashSet<BoardField> positions = player.getPositions();

            for (BoardField position : positions) {
                for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                    DirectionPair directionPair = entry.getKey();
                    int direction = directionPair.getOutDir();
                    BoardField neighbour = position.getNeighbour(direction);

                    if (boardManager.hasTransition(position.getRow(), position.getColumn(),
                            directionPair.getOutDir())) {
                        direction = directionPair.getInDir();
                    }
                    boolean hasEnemy = false;

                    while (neighbour != null) {
                        if (neighbour.isEnemyOf(player.getId())) {
                            hasEnemy = true; // angrenzender ist Gegner
                        } else if (hasEnemy && neighbour.getFieldProcessor().isFieldState(FieldState.FREE)) {
                            return false; // valid move gefunden
                        } else {
                            break; // kein Zug in die Richtung
                        }

                        if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
                            DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                    neighbour.getNeighbour(direction));
                            neighbour = neighbour.getNeighbour(direction);
                            if (dirPair != null) {
                                direction = dirPair.getInDir();
                            }
                        } else {
                            neighbour = neighbour.getNeighbour(direction);
                        }
                    }
                }
            }
        }
        return true;
    }

    public BoardField minimax(int depth, Player player) {
        startTime = System.nanoTime();
        undoStack.clear();

        HashSet<BoardField> validMoves = getMoves(player);
        // long startTime = System.nanoTime();
        // TODO: Schauen wie lange das sortieren braucht, besonders bei großen karten
        // mit überschreibsteinen
        List<BoardField> sortedMoves = validMoves.stream()
                .sorted(Comparator.comparingInt(field -> -field.getScore())) // Absteigend sortieren
                .limit(20)
                .toList();
        long duration = System.nanoTime() - startTime;
        System.out.println("duration: " + (duration / 1_000_000.0) + "ms.");

        BoardField bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        totalNodes = 1;
        leafNodes = 0;
        interiorNodes = 1;

        // boolean withPruning = Main.getArguments().get("-!ab") != null ? false : true;

        for (BoardField move : sortedMoves) {
            // MoveHandler copyMoveHandler = new MoveHandler(moveHandler);
            // Board boardCopy = copyMoveHandler.getBoard();
            // BoardEvaluator copyEvaluator = new BoardEvaluator(boardCopy);

            move(move, player, move.getFieldProcessor().getMessageContent());

            int result;

            if (true) {
                result = minimaxRecursivePruning(depth - 1, board.getNextNotDisqualified(player), getBoard(), alpha,
                        beta, false);
            } else {
                result = minimaxRecursive(depth - 1, board.getNextNotDisqualified(player), getBoard(), false);
            }

            undoMove();

            if (result > bestScore) {
                bestScore = result;
                bestMove = move;
            }

            alpha = Math.max(alpha, result);
        }

        printStatistics();
        return bestMove;
    }

    private int minimaxRecursivePruning(int depth, Player currentPlayer, Board board, int alpha, int beta, boolean isMaximizing) {
        totalNodes++;
        if (depth == 0 || GameIsOver()) {
            leafNodes++;
            return boardEvaluator.getScore(boardManager.getPlayerPlayingAs());
        }
        // isGameOver sollte eigener Fall sein

        if (currentPlayer.isDisqualified() || getMoves(currentPlayer).isEmpty()) {
            return minimaxRecursivePruning(depth, board.getNextNotDisqualified(currentPlayer), board, alpha, beta, isMaximizing);
        }
        interiorNodes++;

        HashSet<BoardField> validMoves = getMoves(currentPlayer);

        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : validMoves) {
            // MoveHandler copyMoveHandler = new MoveHandler(moveHandler);
            // Board boardCopy = copyMoveHandler.getBoard();
            // BoardEvaluator copyEvaluator = new BoardEvaluator(boardCopy);

            move(move, currentPlayer, move.getFieldProcessor().getMessageContent());

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            boolean nextIsMaximizing = nextPlayer.getId() == boardManager.getPlayerPlayingAs();

            int result = minimaxRecursivePruning(depth - 1, nextPlayer,
                    board, alpha, beta, nextIsMaximizing);

            undoMove();

            if (isMaximizing) {
                extremeEval = Math.max(extremeEval, result);
                alpha = Math.max(alpha, extremeEval);
            } else {
                extremeEval = Math.min(extremeEval, result);
                beta = Math.min(beta, extremeEval);
            }

            if ((beta <= alpha)) {
                break;
            }
        }

        return extremeEval;
    }

    private int minimaxRecursive(int depth, Player currentPlayer, Board board, boolean isMaximizing) {
        totalNodes++;
        if (depth == 0 || GameIsOver()) {
            leafNodes++;
            return boardEvaluator.getScore(boardManager.getPlayerPlayingAs());
        }
        // isGameOver sollte eigener Fall sein

        if (currentPlayer.isDisqualified()
                || getMoves(currentPlayer).isEmpty()) {
            return minimaxRecursive(depth, board.getNextNotDisqualified(currentPlayer), board,
                    isMaximizing);
        }
        interiorNodes++;

        HashSet<BoardField> validMoves = getMoves(currentPlayer);

        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : validMoves) {
            // MoveHandler copyMoveHandler = new MoveHandler(moveHandler);
            // Board boardCopy = copyMoveHandler.getBoard();
            // BoardEvaluator copyEvaluator = new BoardEvaluator(boardCopy);

            move(move, currentPlayer, move.getFieldProcessor().getMessageContent());

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            boolean nextIsMaximizing = nextPlayer.getId() == boardManager.getPlayerPlayingAs();

            int result = minimaxRecursive(depth - 1, nextPlayer,
                    board, nextIsMaximizing);

            undoMove();

            if (isMaximizing) {
                extremeEval = Math.max(extremeEval, result);
            } else {
                extremeEval = Math.min(extremeEval, result);
            }
        }

        return extremeEval;
    }

    private void printStatistics() {
        long totalTimeNano = System.nanoTime() - startTime;
        double totalTimeMs = totalTimeNano / 1_000_000.0;

        double timePerStateUs = (totalNodes == 0) ? 0 : totalTimeNano / (double) totalNodes / 1_000.0;

        double branchingFactor = (interiorNodes == 0) ? 0 : (totalNodes - 1.0) / interiorNodes;
        // double branchingFactor = (interiorNodes == 0) ? 0 : (double) (totalNodes -
        // leafNodes) / interiorNodes;

        System.out.println("");
        System.out.println("===== Minimax Statistics =====");
        System.out.println("Move " + ++totalMoves);
        System.out.printf("Total nodes: %d, Interior: %d, Leaf: %d\n",
                totalNodes, interiorNodes, leafNodes);
        System.out.printf("Branching factor: %.3f\n", branchingFactor);
        System.out.printf("Time per state (us): %.3f\n", timePerStateUs);
        System.out.printf("Total computation time (ms): %3f\n", totalTimeMs);
        System.out.println("==============================");
        System.out.println("");
    }

    public int getTotalNodes() {
        return totalNodes;
    }

    public void increaseCount() {
        totalNodes++;
    }

    public BoardManager getBoardManager() {
        return boardManager;
    }

    public Board getBoard() {
        return board;
    }

    public Stack<MoveSnapshot> getUndoStack() {
        return undoStack;
    }

    public BoardEvaluator getBoardEvaluator() {
        return boardEvaluator;
    }
}
