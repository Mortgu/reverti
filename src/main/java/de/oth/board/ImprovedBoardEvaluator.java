package de.oth.board;

import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldType;
import de.oth.utils.TerminalColors;

import javax.swing.plaf.IconUIResource;
import java.util.logging.Logger;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import static de.oth.utils.BoardUtilities.directionToDelta;

public class ImprovedBoardEvaluator {

    private final Logger logger = Logger.getLogger("Bob");
    private final Board board;

    // Gewichtungen für verschiedene Spielphasen
    private static final double EARLY_GAME_THRESHOLD = 0.3;  // 30% des Bretts besetzt
    private static final double MID_GAME_THRESHOLD = 0.7;    // 70% des Bretts besetzt

    // Strategische Gewichte
    private static final int STONE_VALUE = 100;
    private static final int MOBILITY_WEIGHT = 15;
    private static final int STABILITY_WEIGHT = 25;
    private static final int CORNER_VALUE = 100;
    private static final int EDGE_VALUE = 30;
    private static final int SPECIAL_STONE_BONUS = 200;

    public ImprovedBoardEvaluator(Board board) {
        this.board = board;

        evaluateStatic();

        /*for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                System.out.printf("%3d ", board.get(row, column).getStaticScore());
            }
            System.out.println(" ");
        }*/
    }

    /**
     * Hauptbewertungsfunktion - passt sich an Spielphase an
     */
    public int getScore(Player player, Board board) {
        GamePhase phase = determineGamePhase();

        return switch (phase) {
            case EARLY -> evaluateEarlyGame(player, board);
            case MID -> evaluateMidGame(player, board);
            case LATE -> evaluateLateGame(player, board);
            default -> evaluateStandard(player, board);
        };
    }

    /**
     * Frühe Spielphase: Fokus auf Mobilität und Positionierung
     */
    private int evaluateEarlyGame(Player player, Board board) {
        int totalScore = 0;

        if (player.isDisqualified()) return -50000;

        // Mobilität ist in der frühen Phase sehr wichtig
        int mobility = calculateMobility(player);
        totalScore += mobility * MOBILITY_WEIGHT * 2; // Doppelte Gewichtung

        // Positionelle Bewertung
        totalScore += (int) (calculatePositionalScore(player) * 1.5);

        // Spezialsteine sammeln
        totalScore += (player.getOverrideStoneCount() + player.getBombStoneCount()) * SPECIAL_STONE_BONUS;

        // Gegner bewerten
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() != player.getId() && entry.getKey() != 9 && !entry.getValue().isDisqualified()) {
                Player enemy = entry.getValue();
                totalScore -= calculateMobility(enemy) * MOBILITY_WEIGHT;
                totalScore -= (int) (calculatePositionalScore(enemy) * 0.8);
            }
        }

        return totalScore;
    }

    /**
     * Mittlere Spielphase: Ausgeglichene Bewertung
     */
    private int evaluateMidGame(Player player, Board board) {
        int playerId = player.getId(), totalScore = 0;

        if (player.isDisqualified()) return -50000;

        // Steinanzahl wird wichtiger
        totalScore += player.getPositions().size() * STONE_VALUE;

        // Stabilität und Kontrolle
        totalScore += calculateStability(player) * STABILITY_WEIGHT;
        totalScore += calculateTerritoryControl(player) * 20;

        // Mobilität bleibt wichtig
        totalScore += calculateMobility(player) * MOBILITY_WEIGHT;

        // Strategischer Einsatz von Spezialsteinen
        totalScore += evaluateSpecialStoneStrategy(player);

        // Gegner bewerten
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() != playerId && entry.getKey() != 9 && !entry.getValue().isDisqualified()) {
                Player enemy = entry.getValue();
                totalScore -= (int) (enemy.getPositions().size() * STONE_VALUE * 0.9);
                totalScore -= (int) (calculateStability(enemy) * STABILITY_WEIGHT * 0.8);
            }
        }

        return totalScore;
    }

    /**
     * Späte Spielphase: Fokus auf Steinanzahl und Stabilität
     */
    private int evaluateLateGame(Player player, Board board) {
        if (player.isDisqualified()) return -50000;

        // In der Endphase zählt hauptsächlich die Steinanzahl
        int ourStones = player.getPositions().size();
        int enemyStones = 0;

        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() != player.getId() && entry.getKey() != 9 && !entry.getValue().isDisqualified()) {
                enemyStones += entry.getValue().getPositions().size();
            }
        }

        int stoneAdvantage = (ourStones - enemyStones) * STONE_VALUE * 2;
        System.out.println("{ ourStones=" + ourStones + ", enemyStones=" + enemyStones + ", stonesAdvantage=" + stoneAdvantage + " }");

        // Stabilität für sichere Positionen
        int stability = calculateStability(player) * STABILITY_WEIGHT;
        System.out.println("{ calculateStability()=" + calculateStability(player) + ", stability=" + stability + " }");

        // Spezialsteine für entscheidende Züge
        int specialStones = (player.getOverrideStoneCount() * 100 + player.getBombStoneCount() * 150);
        System.out.println("{ specialStones=" + specialStones + " }");

        return stoneAdvantage + stability + specialStones;
    }

    /**
     * Berechnet die Mobilität eines Spielers (Anzahl möglicher Züge)
     */
    private int calculateMobility(Player player) {
        if (player.isDisqualified()) return 0;

        Set<BoardField> possibleMoves = new HashSet<>();

        for (BoardField position : player.getPositions()) {
            for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                BoardField neighbor = entry.getValue();

                if (!neighbor.isFieldType(FieldType.WALL) && neighbor.getOwnerId() != player.getId()) {
                    possibleMoves.add(neighbor);
                }
            }
        }
        //System.out.println("{ possibleMoves=" + possibleMoves + " }");

        return possibleMoves.size();
    }

    /**
     * Bewertet die Stabilität der Positionen
     */
    private int calculateStability(Player player) {
        int stability = 0;

        for (BoardField field : player.getPositions()) {
            stability += calculateFieldStability(field, player);
        }

        return stability;
    }

    /**
     * Bewertet die Stabilität eines einzelnen Feldes
     */
    private int calculateFieldStability(BoardField field, Player player) {
        int stability = 0;
        int protectedSides = 0;

        // Zähle geschützte Seiten
        for (BoardField neighbor : field.getNeighbours().values()) {
            if (neighbor == null || // Außerhalb des Bretts
                    neighbor.isFieldType(FieldType.WALL) || // Wand
                    (neighbor.getOwnerId() != -1 && player.getPositions().contains(neighbor))) { // Eigener Stein
                protectedSides++;
            }
        }

        // Eckfelder sind extrem stabil
        if (isCorner(field)) {
            stability += 50;
        }
        // Kantenfelder sind moderat stabil
        else if (isEdge(field)) {
            stability += 20;
        }

        // Mehr geschützte Seiten = stabiler
        stability += protectedSides * 5;

        return stability;
    }

    /**
     * Bewertet Gebietskontrolle
     */
    private int calculateTerritoryControl(Player player) {
        int control = 0;
        Set<BoardField> controlledArea = new HashSet<>();

        for (BoardField position : player.getPositions()) {
            // Erweitere Kontrollbereich um eigene Positionen
            for (int direction = 0; direction < 8; direction++) {
                BoardField neighbor = position.getNeighbour(direction);
                if (neighbor != null && !neighbor.isFieldType(FieldType.WALL)) {
                    controlledArea.add(neighbor);
                }
            }
        }

        return controlledArea.size();
    }

    /**
     * Strategische Bewertung von Spezialsteinen
     */
    private int evaluateSpecialStoneStrategy(Player player) {
        int playerId = player.getId(), score = 0;

        // Override-Steine: Wertvoll für Verteidigung wichtiger Positionen
        int overrideStones = player.getOverrideStoneCount();
        score += overrideStones * 80;

        // Bonus für das Aufsparen von Override-Steinen in kritischen Phasen
        if (overrideStones > 0 && isUnderPressure(player, playerId)) {
            score += overrideStones * 50;
        }

        // Bomb-Steine: Wertvoll für Angriffe
        int bombStones = player.getBombStoneCount();
        score += bombStones * 120;

        // Bonus für Bomb-Steine wenn Gegner große zusammenhängende Gebiete hat
        if (bombStones > 0 && enemyHasLargeGroups(playerId)) {
            score += bombStones * 80;
        }

        return score;
    }

    /**
     * Prüft ob der Spieler unter Druck steht
     */
    private boolean isUnderPressure(Player player, int playerId) {
        int ourStones = player.getPositions().size();
        int enemyStones = 0;

        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() != playerId && entry.getKey() != 9 && !entry.getValue().isDisqualified()) {
                enemyStones += entry.getValue().getPositions().size();
            }
        }

        return ourStones < enemyStones * 0.8; // Unter Druck wenn 20% weniger Steine
    }

    /**
     * Prüft ob Gegner große zusammenhängende Gruppen hat
     */
    private boolean enemyHasLargeGroups(int playerId) {
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() != playerId && entry.getKey() != 9 && !entry.getValue().isDisqualified()) {
                if (entry.getValue().getPositions().size() > 10) { // Große Gruppe
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Bestimmt die aktuelle Spielphase
     */
    private GamePhase determineGamePhase() {
        int totalFields = board.getHeight() * board.getWidth();
        int occupiedFields = 0;

        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() != 9) { // Neutral player ausschließen
                occupiedFields += entry.getValue().getPositions().size();
            }
        }

        double occupation = (double) occupiedFields / totalFields;

        if (occupation < EARLY_GAME_THRESHOLD) {
            return GamePhase.EARLY;
        } else if (occupation < MID_GAME_THRESHOLD) {
            return GamePhase.MID;
        } else {
            return GamePhase.LATE;
        }
    }

    /**
     * Standard-Bewertung als Fallback
     */
    private int evaluateStandard(Player player, Board board) {
        int totalScore = 0;

        if (player.isDisqualified()) return -50000;

        // Basis-Bewertung
        totalScore += player.getPositions().size() * STONE_VALUE;
        totalScore += calculatePositionalScore(player);
        totalScore += calculateStability(player) * STABILITY_WEIGHT;
        totalScore += (player.getOverrideStoneCount() * 80 + player.getBombStoneCount() * 120);

        // Gegner abziehen
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() != player.getId() && entry.getKey() != 9 && !entry.getValue().isDisqualified()) {
                Player enemy = entry.getValue();
                totalScore -= (int) (enemy.getPositions().size() * STONE_VALUE * 0.9);
                totalScore -= (int) (calculateStability(enemy) * STABILITY_WEIGHT * 0.8);
            }
        }

        return totalScore;
    }

    private int calculatePositionalScore(Player player) {
        int score = 0;

        for (BoardField field : player.getPositions()) {
            score += field.getStaticScore();

            if (isCorner(field)) {
                score += CORNER_VALUE;
            } else if (isEdge(field)) {
                score += EDGE_VALUE;
            }
        }

        return score;
    }

    // Hilfsmethoden
    private boolean isCorner(BoardField field) {
        int row = field.getRow();
        int col = field.getColumn();
        return (row == 0 || row == board.getHeight() - 1) &&
                (col == 0 || col == board.getWidth() - 1);
    }

    private boolean isEdge(BoardField field) {
        int row = field.getRow();
        int col = field.getColumn();
        return row == 0 || row == board.getHeight() - 1 ||
                col == 0 || col == board.getWidth() - 1;
    }

    private enum GamePhase {
        EARLY, MID, LATE
    }

    // Ihre ursprüngliche initialize() Methode bleibt gleich
    private void evaluateStatic() {
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                int fieldScore = 0;
                BoardField currentField = board.get(row, column);

                if (currentField.isFieldType(FieldType.WALL))
                    continue;

                int walls = 0;
                for (int direction = 0; direction < 8; direction++) {
                    int[] delta = directionToDelta(direction);
                    int nextRow = row + delta[0], nextCol = column + delta[1];
                    BoardField neighbour = currentField.getNeighbour(direction);

                    if (!board.inBounds(nextRow, nextCol)
                            || (neighbour != null && neighbour.isFieldType(FieldType.WALL))) {
                        walls++;
                        continue;
                    }
                    if (neighbour == null)
                        continue;

                    if (neighbour.isFieldType(FieldType.EXPANSION)) {
                        fieldScore += 8; // Erhöht von 5 auf 8
                    }
                    if (neighbour.isFieldType(FieldType.BONUS) ||
                            neighbour.isFieldType(FieldType.CHOICE) ||
                            neighbour.isFieldType(FieldType.INVERSION)) {
                       // reduceSurrounding(nextRow, nextCol, map);
                        fieldScore = 20; // Erhöht von 15 auf 20
                    }
                }

                fieldScore += Math.min(walls * 6, 30); // Erhöht

                if (isCornerPosition(row, column)) {
                    fieldScore += 50; // Erhöht von 30
                } else if (isEdgePosition(row, column)) {
                    fieldScore += 15; // Erhöht von 10
                }

                currentField.setStaticScore(fieldScore);
            }
        }
    }

    private boolean isCornerPosition(int row, int col) {
        return (row == 0 || row == board.getHeight() - 1) &&
                (col == 0 || col == board.getWidth() - 1);
    }

    private boolean isEdgePosition(int row, int col) {
        return row == 0 || row == board.getHeight() - 1 ||
                col == 0 || col == board.getWidth() - 1;
    }

    private void reduceSurrounding(int row, int column, int[][] map) {
        if (!board.inBounds(row, column))
            return;
        for (int direction = 0; direction < 8; direction++) {
            int[] delta = directionToDelta(direction);
            if (!board.inBounds(row + delta[0], column + delta[1]))
                continue;
            BoardField field = board.get(row + delta[0], column + delta[1]);
            if (field.isFieldType(FieldType.WALL)) continue;
            map[row + delta[0]][column + delta[1]] += -4; // Erhöht von -3
        }
    }
}
