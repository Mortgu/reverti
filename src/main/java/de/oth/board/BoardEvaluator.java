package de.oth.board;

import de.oth.board.types.FieldType;
import de.oth.utils.TerminalColors;
import java.util.logging.Logger;
import java.util.Map;

import static de.oth.utils.BoardUtilities.directionToDelta;

public class BoardEvaluator {

    private final Logger logger = Logger.getLogger("Bob");
    private final Board board;

    public BoardEvaluator(Board board) {
        this.board = board;
        int[][] evaluationMap = initialize();

        for (int row = 0; row < evaluationMap.length; row++) {
            for (int column = 0; column < evaluationMap[0].length; column++) {
                board.get(row, column).setStaticScore(evaluationMap[row][column]);
            }
        }

        printMap(evaluationMap);
    }

    /**
     * KORRIGIERTE VERSION: Bewertet die Position aus Sicht des gegebenen Spielers
     */
    public int getScore(int playerId) {
        int totalScore = 0;

        // Bewerte alle Spieler (positiv für uns, negativ für Gegner)
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            int currentPlayerId = entry.getKey();
            Player currentPlayer = entry.getValue();

            // Skip neutral player (ID 9)
            if (currentPlayerId == 9) continue;

            int playerScore = calculatePlayerScore(currentPlayer);

            if (currentPlayerId == playerId) {
                // Unser Spieler: positiv bewerten
                totalScore += playerScore;
            } else {
                // Gegner: negativ bewerten
                totalScore -= playerScore;
            }
        }

        return totalScore;
    }

    /**
     * Berechnet den Score für einen einzelnen Spieler
     */
    private int calculatePlayerScore(Player player) {
        if (player.isDisqualified()) {
            return -10000; // Disqualifizierte Spieler sind sehr schlecht
        }

        int score = 0;

        // 1. Basis-Score: Anzahl Steine (wichtigster Faktor)
        score += player.getPositions().size() * 100;

        // 2. Spezialsteine
        score += player.getOverrideStoneCount() * 50;
        score += player.getBombStoneCount() * 30;

        // 3. Positionelle Bewertung
        score += calculatePositionalScore(player);

        // 4. Strategische Faktoren
        score += calculateStrategicScore(player);

        return score;
    }

    /**
     * Bewertet die Qualität der Positionen eines Spielers
     */
    private int calculatePositionalScore(Player player) {
        int score = 0;

        for (BoardField field : player.getPositions()) {
            // Nutze die berechneten statischen Scores
            score += field.getStaticScore();

            // Bewerte bedrohende Züge (je mehr desto schlechter für uns)
            score -= field.getThreateningMovesCount() * 5;

            // Ecken und Kanten sind wertvoll
            if (isCorner(field)) {
                score += 50;
            } else if (isEdge(field)) {
                score += 20;
            }
        }

        return score;
    }

    /**
     * Bewertet strategische Aspekte
     */
    private int calculateStrategicScore(Player player) {
        int score = 0;

        // Mobilität: Mehr mögliche Züge = besser
        // (Du könntest hier moveHandler.getMoves(player).size() verwenden,
        // aber das wäre langsam. Stattdessen approximieren wir:)

        // Zusammenhängende Gebiete sind wertvoller
        score += calculateConnectivityBonus(player);

        // Defensive Positionen
        score += calculateDefensiveScore(player);

        return score;
    }

    /**
     * Belohnt zusammenhängende Steingruppen
     */
    private int calculateConnectivityBonus(Player player) {
        // Vereinfachte Version: Zähle Nachbarschaften zwischen eigenen Steinen
        int connections = 0;

        for (BoardField field : player.getPositions()) {
            for (BoardField neighbor : field.getNeighbours().values()) {
                if (neighbor != null && player.getPositions().contains(neighbor)) {
                    connections++;
                }
            }
        }

        return connections * 2; // Jede Verbindung gibt 2 Punkte
    }

    /**
     * Bewertet defensive Stärke (Steine, die schwer zu erobern sind)
     */
    private int calculateDefensiveScore(Player player) {
        int defensiveScore = 0;

        for (BoardField field : player.getPositions()) {
            int protectedSides = 0;

            // Zähle geschützte Seiten (Wände oder eigene Steine)
            for (BoardField neighbor : field.getNeighbours().values()) {
                if (neighbor == null ||
                        neighbor.isFieldType(FieldType.WALL) ||
                        player.getPositions().contains(neighbor)) {
                    protectedSides++;
                }
            }

            // Je mehr geschützte Seiten, desto besser
            defensiveScore += protectedSides * 3;
        }

        return defensiveScore;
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

    /**
     * ALTERNATIVE: Einfachere, schnellere Version für bessere Performance
     */
    public int getScoreFast(int playerId) {
        Player ourPlayer = board.getPlayer(playerId);
        if (ourPlayer.isDisqualified()) {
            return -10000;
        }

        int ourStones = ourPlayer.getPositions().size();
        int enemyStones = 0;

        // Zähle Gegnersteine
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            if (entry.getKey() != playerId && entry.getKey() != 9 && !entry.getValue().isDisqualified()) {
                enemyStones += entry.getValue().getPositions().size();
            }
        }

        // Einfache Formel: Unsere Steine - Gegnersteine
        return (ourStones * 100) - (enemyStones * 100) +
                (ourPlayer.getOverrideStoneCount() * 50) +
                (ourPlayer.getBombStoneCount() * 30);
    }

    /*
     * Erstellt eine statische, über das Spiel gleichbleibende, Bewertungsarray,
     * welches als Grundlage für die Dynamischen maps fungiert.
     */
    public int[][] initialize() {
        int height = board.getHeight();
        int width = board.getWidth();
        int[][] map = new int[height][width];

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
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
                        map[row][column] += 5; // Expansion stones sind wertvoll
                    }
                    if (neighbour.isFieldType(FieldType.BONUS) ||
                            neighbour.isFieldType(FieldType.CHOICE) ||
                            neighbour.isFieldType(FieldType.INVERSION)) {
                        reduceSurrounding(nextRow, nextCol, map);
                        map[nextRow][nextCol] = 15; // Erhöht von 10 auf 15
                    }
                }

                // Wände können Schutz bieten, aber zu viele sind schlecht
                map[row][column] += Math.min(walls * 5, 25); // Gekappt bei 25
                //reduceSurrounding(row, column, map);

                // Ecken und Kanten bewerten
                if (isCornerPosition(row, column)) {
                    map[row][column] += 30;
                } else if (isEdgePosition(row, column)) {
                    map[row][column] += 10;
                }
            }
        }
        return map;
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
            BoardField field = board.get(row + delta[0], column + delta[1]);

            if (!board.inBounds(row + delta[0], column + delta[1]))
                return;
            if (field.isFieldType(FieldType.WALL)) continue;
            map[row + delta[0]][column + delta[1]] += -3; // Erhöht von -2 auf -3
        }
    }

    public void printMap(int[][] map) {
        String output = "";
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                int score = map[row][column];
                if (score == 0) {
                    output += "%04d ".formatted(score);
                } else if (score > 0) {
                    output += "%s%04d%s ".formatted(TerminalColors.ANSI_GREEN, score, TerminalColors.ANSI_RESET);
                } else {
                    output += "%s%04d%s ".formatted(TerminalColors.ANSI_RED, score, TerminalColors.ANSI_RESET);
                }
            }
            output += "\n";
        }
        logger.info("\n" + output);
    }
}