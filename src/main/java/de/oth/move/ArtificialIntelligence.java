package de.oth.move;

import de.oth.board.Board;
import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ArtificialIntelligence {

    private final Logger logger = Logger.getLogger("Bob");
    private final ClientConfiguration configuration;

    private final MoveHandler moveHandler;
    private final BoardEvaluator boardEvaluator;
    private final Board board;

    private final TreeStatistics statistics;

    public ArtificialIntelligence(MoveHandler moveHandler, ClientConfiguration configuration) {
        this.moveHandler = moveHandler;
        this.configuration = configuration;

        this.board = moveHandler.getBoard();
        this.boardEvaluator = new BoardEvaluator(moveHandler.getBoard());

        this.statistics = new TreeStatistics();
    }

    // TODO: Bessere Lösung finden um zu bestimmen ob ein Spielende im Baum erreicht
    // wurde. Zum Beispiel durch eine
    // Funktion ähnlich zu getMoves die aber true return sobald auch nur 1 Zug
    // gefunden wurde. (evt. hasValidMove)
    public boolean isGameOver() {
        for (Player player : board.getPlayers().values()) {
            if (player.getId() == 9) continue;
            if (!player.isDisqualified() && !moveHandler.getAllMoves(player).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // Korrigierte Version der kritischen Methoden

    public BoardField iterativeDeepening(Player player, long timeLimit) {
        BoardField bestMove = null;
        long globalStartTime = System.currentTimeMillis(); // Globale Startzeit

        // Sicherheitsmaßnahme: Erst einen gültigen Zug finden
        List<BoardField> validMoves = moveHandler.getMoves(player);

        if (validMoves.isEmpty()) {
            return null;
        }

        logger.info("ValidMoves before iterative: " + validMoves);

        bestMove = validMoves.iterator().next(); // Fallback-Zug

        for (int depth = 1; depth <= GameConstants.MAX_SEARCH_DEPTH; depth++) { // Start bei 1, nicht 0
            try {
                // Prüfe Zeit BEVOR der nächste Minimax-Aufruf
                long elapsed = System.currentTimeMillis() - globalStartTime;
                if (elapsed > timeLimit - GameConstants.TIME_BUFFER_MS) { // Mehr Puffer
                    logger.info("Time limit approaching, stopping at depth " + (depth - 1));
                    logger.info("elapsed: " + elapsed);
                    break;
                }

                SearchContext context = new SearchContext(globalStartTime, timeLimit, player.getId(), configuration);
                BoardField currentBest = minimax(depth, player, context);

                if (currentBest != null) {
                    bestMove = currentBest;
                    logger.info("Completed depth " + depth + " with move: " + bestMove);
                }

            } catch (TimeLimitExceeded e) {
                logger.info("Time limit exceeded at depth " + depth + ", using best move " + bestMove + " from depth " + (depth - 1));
                break;
            }
        }

        return bestMove;
    }

    public BoardField minimax(int depth, Player player, SearchContext context) throws TimeLimitExceeded {
        if (context.shouldCheckTime() && context.isTimeUp()) {
            throw new TimeLimitExceeded(Integer.MIN_VALUE);
        }

        statistics.reset();
        statistics.startTiming();

        BoardField bestMove = null;

        List<BoardField> validMoves = moveHandler.getMoves(player).stream()
                .sorted(Comparator.comparingInt(k -> -k.getCapturedStonesCount())).toList();

        if (depth <= 0 || isGameOver()) {
            return validMoves.get(0);
        }

        if (validMoves.isEmpty()) {
            return null;
        }

        logger.info("validMoves: " + validMoves);
        logger.info("position: " + player.getPositions());

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int bestScore = Integer.MIN_VALUE;
        boolean timeLimitReached = false;

        for (BoardField move : validMoves) {
            moveHandler.move(move, player);

            int evaluation = 0;

            if (configuration.isAlphaBetaEnabled()) {
                try {
                    evaluation = minimaxRecursivePruning(depth - 1, board.getNextNotDisqualified(player),
                            alpha, beta, false, context);
                } catch (TimeLimitExceeded exception) {
                    for (int i = moveHandler.getUndoStack().size(); i > 1; i--) {
                        moveHandler.undoMove();
                    }

                    evaluation = exception.getResult();
                    logger.warning("minimax(): time limit exceeded!");
                    timeLimitReached = true;
                }
            } else {
                try {
                    evaluation = minimaxRecursive(depth - 1, board.getNextNotDisqualified(player), false, context);
                } catch (TimeLimitExceeded exception) {
                    evaluation = exception.getResult();
                    logger.warning("minimax(): time limit exceeded!");
                    timeLimitReached = true;
                }
            }

            logger.info(move + " " + evaluation);

            moveHandler.undoMove();

            if (evaluation > bestScore) {
                bestScore = evaluation;
                bestMove = move;
            }

            if (bestMove == null) {
                bestMove = move;
            }

            if ((context.shouldCheckTime() && context.isTimeUp()) || timeLimitReached) {
                logger.warning("Time limit reched end of loop");
                //return bestMove;
                throw new TimeLimitExceeded(0);
            }
        }
        statistics.printStatistics(depth);

        return bestMove;
    }

    private int minimaxRecursivePruning(int depth, Player executingPlayer, int alpha, int beta, boolean isMaximizing, SearchContext context) throws TimeLimitExceeded {
        if (context.shouldCheckTime() && context.isTimeUp()) {
            throw new TimeLimitExceeded(isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE);
            //moveHandler.getBoardEvaluator().getScore(context.getTargetPlayerId())
            //return moveHandler.getBoardEvaluator().getScore(context.getTargetPlayerId());
        }

        statistics.recordNode(false);

        if (depth <= 0 || isGameOver()) {
            statistics.recordNode(true);
            return boardEvaluator.getScore(board.getPlayerPlayingAsId());
        }

        List<BoardField> validMoves = moveHandler.getMoves(executingPlayer);

        if (configuration.isMoveSortingEnabled() && isMaximizing) {
            validMoves = validMoves.stream().sorted(Comparator.comparingInt(k -> -k.getCapturedStonesCount())).toList();
        } else if (configuration.isMoveSortingEnabled() && !isMaximizing) {
            validMoves = validMoves.stream().sorted(Comparator.comparingInt(BoardField::getCapturedStonesCount)).toList();
        }

        if (context.shouldCheckTime() && context.isTimeUp()) {
            return isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        }

        if (validMoves.isEmpty()) {
            Player nextPlayer = board.getNextNotDisqualified(executingPlayer);
            return minimaxRecursivePruning(depth, nextPlayer, alpha, beta,
                    nextPlayer.equals(board.getPlayerPlayingAs()), context);
        }

        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : validMoves) {
            moveHandler.move(move, executingPlayer);

            Player nextPlayer = board.getNextNotDisqualified(executingPlayer);
            int result = minimaxRecursivePruning(depth - 1, nextPlayer, alpha, beta,
                    nextPlayer.equals(board.getPlayerPlayingAs()), context);

            moveHandler.undoMove();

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

            if (context.shouldCheckTime() && context.isTimeUp()) {
                throw new TimeLimitExceeded(extremeEval);
                //return extremeEval;
            }
        }

        return extremeEval;
    }

    private int minimaxRecursive(int depth, Player currentPlayer, boolean isMaximizing, SearchContext context) throws TimeLimitExceeded {
        statistics.recordNode(false);

        if (depth == 0 || isGameOver()) {
            statistics.recordNode(true);
            return boardEvaluator.getScore(board.getPlayerPlayingAsId());
        }
        // isGameOver sollte eigener Fall sein

        if (currentPlayer.isDisqualified() || moveHandler.getMoves(currentPlayer).isEmpty()) {
            return minimaxRecursive(depth, board.getNextNotDisqualified(currentPlayer), isMaximizing, context);
        }

        List<BoardField> validMoves = moveHandler.getMoves(currentPlayer);

        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : validMoves) {
            moveHandler.move(move, currentPlayer);

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            boolean nextIsMaximizing = nextPlayer.equals(board.getPlayerPlayingAs());

            int result = minimaxRecursive(depth - 1, nextPlayer,
                    nextIsMaximizing, context);

            moveHandler.undoMove();

            if (isMaximizing) {
                extremeEval = Math.max(extremeEval, result);

            } else {
                extremeEval = Math.min(extremeEval, result);
            }
        }

        return extremeEval;
    }

    public void throwingBomb() {
        if (board.getBombStrength() <= 0) {
            throwSingleFieldBomb();
            return;
        }

        BoardField bestBombSpot = findBestBombPositionDetailed();

        bombIt(board.getBombStrength(), bestBombSpot);
        board.print();
    }

    public BoardField findBestBombPosition() {
        BoardField bestPosition = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        // Check every position on the board
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField position = board.get(row, column);

                // Skip walls - can't throw bombs there
                if (position == null || position.isFieldType(FieldType.WALL)) {
                    continue;
                }

                // Calculate score for bombing this position
                double score = calculateBombScore(position);

                if (score > bestScore) {
                    bestScore = score;
                    bestPosition = position;
                }
            }
        }

        return bestPosition;
    }

    private double calculateBombScore(BoardField bombPosition) {
        // Get all fields affected by the bomb
        List<BoardField> affectedFields = new ArrayList<>();
        calculateSurroundingFieldCoordinates(board.getBombStrength(), bombPosition, affectedFields);

        int enemiesDestroyed = 0;
        int ownStonesDestroyed = 0;

        // Count what gets destroyed
        for (Map.Entry<Integer, Player> playerEntry : board.getPlayers().entrySet()) {
            int playerId = playerEntry.getKey();
            Player player = playerEntry.getValue();

            // Skip neutral player (ID 9)
            if (playerId == 9) {
                continue;
            }

            // Count how many of this player's stones would be destroyed
            int stonesHit = (int) affectedFields.stream()
                    .distinct()
                    .filter(field -> player.getPositions().contains(field))
                    .count();

            if (playerId == board.getPlayerPlayingAsId()) {
                // This is our player - we want to minimize our losses
                ownStonesDestroyed = stonesHit;
            } else {
                // This is an enemy - we want to maximize their losses
                enemiesDestroyed += stonesHit;
            }
        }

        // Score formula: prioritize enemy destruction, penalize own losses
        // Adjust weights as needed for your strategy
        double enemyWeight = 10.0;  // High value for destroying enemies
        double ownLossWeight = -5.0; // Penalty for destroying own stones

        return (enemiesDestroyed * enemyWeight) + (ownStonesDestroyed * ownLossWeight);
    }

    // Alternative version with more detailed scoring
    public BoardField findBestBombPositionDetailed() {
        BoardField bestPosition = null;
        BombResult bestResult = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField position = board.get(row, column);

                if (position == null || position.isFieldType(FieldType.WALL)) {
                    continue;
                }

                BombResult result = simulateBomb(position);
                double score = calculateDetailedScore(result);

                if (score > bestScore) {
                    bestScore = score;
                    bestPosition = position;
                    bestResult = result;
                }
            }
        }

        // Optional: Print details of the best choice
        if (bestResult != null) {
            System.out.println("Best bomb position: " + bestPosition);
            System.out.println("Enemies destroyed: " + bestResult.enemiesDestroyed);
            System.out.println("Own stones lost: " + bestResult.ownStonesDestroyed);
            System.out.println("Score: " + bestScore);
        }

        return bestPosition;
    }

    private BombResult simulateBomb(BoardField position) {
        List<BoardField> affectedFields = new ArrayList<>();
        calculateSurroundingFieldCoordinates(board.getBombStrength(), position, affectedFields);

        BombResult result = new BombResult();

        for (Map.Entry<Integer, Player> playerEntry : board.getPlayers().entrySet()) {
            int playerId = playerEntry.getKey();
            Player player = playerEntry.getValue();

            if (playerId == 9) continue; // Skip neutral

            int stonesHit = (int) affectedFields.stream()
                    .distinct()
                    .filter(field -> player.getPositions().contains(field))
                    .count();

            if (playerId == board.getPlayerPlayingAsId()) {
                result.ownStonesDestroyed = stonesHit;
            } else {
                result.enemiesDestroyed += stonesHit;
                result.enemyPlayersHit += (stonesHit > 0) ? 1 : 0;
            }
        }

        return result;
    }

    private double calculateDetailedScore(BombResult result) {
        // Advanced scoring that considers multiple factors
        double score = 0;

        // Base points for each enemy stone destroyed
        score += result.enemiesDestroyed * 10;

        // Bonus for hitting multiple players (disrupts multiple opponents)
        score += result.enemyPlayersHit * 5;

        // Penalty for destroying own stones
        score -= result.ownStonesDestroyed * 5;

        // Big penalty if we destroy too many of our own stones
        if (result.ownStonesDestroyed > 2) {
            score -= result.ownStonesDestroyed * 3; // Additional penalty
        }

        return score;
    }

    // Helper class to store bomb simulation results
    private static class BombResult {
        int enemiesDestroyed = 0;
        int ownStonesDestroyed = 0;
        int enemyPlayersHit = 0;
    }

    // Optimized version that early-exits for obviously bad positions
    public BoardField findBestBombPositionOptimized() {
        BoardField bestPosition = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField position = board.get(row, column);

                if (position == null || position.isFieldType(FieldType.WALL)) {
                    continue;
                }

                // Quick check: if no enemies nearby, skip detailed calculation
                if (!hasEnemiesInRange(position)) {
                    continue;
                }

                double score = calculateBombScore(position);

                if (score > bestScore) {
                    bestScore = score;
                    bestPosition = position;
                }
            }
        }

        return bestPosition;
    }

    private boolean hasEnemiesInRange(BoardField position) {
        List<BoardField> affectedFields = new ArrayList<>();
        calculateSurroundingFieldCoordinates(board.getBombStrength(), position, affectedFields);

        // Quick check: do any affected fields contain enemies?
        for (BoardField field : affectedFields) {
            if (field.isEnemyOf(board.getPlayerPlayingAs())) {
                return true;
            }
        }

        return false;
    }

    public void bombPattern(int strength, BoardField center) {
        center.setCharacter('-');
        bombIt(strength, center);
    }

    public void bombIt(int strengthRemaining, BoardField field) {
//        board.print();
        if (strengthRemaining <= 0) {
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            if (board.hasTransition(field.getRow(), field.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            neighbour.setCharacter('-');

            bombIt(strengthRemaining - 1, neighbour);
        }
    }

    public BoardField throwSingleFieldBomb() {
        BoardField position = null;
        List<Player> sortedPlayers = new ArrayList<>();
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() == 9) continue;
            sortedPlayers.add(entry.getValue());
        }

        sortedPlayers = sortedPlayers.stream().filter(k -> !k.equals(board.getPlayerPlayingAs()))
                .sorted(Comparator.comparingInt(positions -> -positions.getPositions().size())).toList();

        if (sortedPlayers.isEmpty())
            position = board.getNextNotDisqualified(board.getPlayerPlayingAs()).getPositions().iterator().next();

        else position = sortedPlayers.get(0).getPositions().iterator().next();

        board.getPlayer(Character.getNumericValue(position.getCharacter())).removePosition(position);

        return position;
    }

    public void calculateSurroundingFieldCoordinates(int strengthRemaining, BoardField field, List<BoardField> list) {
        if (strengthRemaining <= 0) {
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            if (board.hasTransition(field.getRow(), field.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            if (!list.contains(neighbour) && !neighbour.isFieldType(FieldType.WALL)) {
                list.add(neighbour);
            }

            calculateSurroundingFieldCoordinates(strengthRemaining - 1, neighbour, list);
        }
    }

    public MoveHandler getMoveHandler() {
        return moveHandler;
    }

    public BoardEvaluator getBoardEvaluator() {
        return boardEvaluator;
    }
}
