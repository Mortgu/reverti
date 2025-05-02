package de.oth.board.evaluation.methods;

import de.oth.Main;
import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.evaluation.EvaluationMethod;
import de.oth.board.types.CharacterType;

import static de.oth.utils.BoardUtilities.directionToDelta;

public class SituationEvaluation implements EvaluationMethod {

    private Board board;

    private final int enemyValue = 20;
    private final int specialFieldValue = 50;
    private final int specialProtectionValue = -40;

    @Override
    public int[][] evaluation(Board board) {
        this.board = board;
        int width = board.getWidth(), height = board.getHeight();

        int[][] map = new int[height][width];

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                // when enemy stone, all free fields around the enemy are considered more valuable
                BoardField currentField = board.get(row, column);

                if (currentField.isEnemyOf(Main.getBoardManager().getPlayerIdentifier())) {
                    for (int i = 0; i < 8; i++) {
                        int[] deltaDirections = directionToDelta(i);

                        int next_row = row + deltaDirections[0];
                        int next_column = column + deltaDirections[1];

                        // Skip direction if next field is out of bounds!
                        if (!board.inBounds(next_row, next_column)) continue;

                        currentField = board.get(next_row, next_column);

                        if (currentField != null && currentField.isCharacterType(CharacterType.EMPTY)) {
                            map[next_row][next_column] += enemyValue;
                        }
                    }
                }
                // if the field is a special field, it gets a higher value
                // TODO: protection of special fields
                else if (isSpecialField(currentField)) {
                    map[row][column] += specialFieldValue;

                    for (int i = 0; i < 8; i++) {
                        int[] deltaDirections = directionToDelta(i);

                        int next_row = row + deltaDirections[0];
                        int next_column = column + deltaDirections[1];

                        // Skip direction if next field is out of bounds!
                        if (!board.inBounds(next_row, next_column)) continue;

                        currentField = board.get(next_row, next_column);

                        // Check if the position is within bounds
                        if (currentField != null && !isSpecialField(currentField)) {
                            map[next_row][next_column] += specialProtectionValue;
                        }
                    }
                }
            }
        }

        return map;
    }

    private boolean isSpecialField(BoardField field) {
        return field.isCharacterType(CharacterType.CHOICE) || field.isCharacterType(CharacterType.INVERSION) || field.isCharacterType(CharacterType.BONUS);
    }

    @Override
    public String name() {
        return "SituationMap";
    }
}
