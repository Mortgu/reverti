package de.oth.board;

import de.oth.board.types.FieldType;

public class BoardEvaluator {

    private final Board board;

    public BoardEvaluator(Board board) {
        this.board = board;

        evaluateStatic();

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                //System.out.printf("%3d(%c) ", board.get(row, column).getStaticScore(), board.get(row, column).getCharacter());
                System.out.printf("%3d ", board.get(row, column).getStaticScore());
            }
            System.out.println(" ");
        }
    }

    private void evaluateStatic() {
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField currentField = board.get(row, column);
                int fieldScore = 0;

                if (currentField.isFieldType(FieldType.BONUS) || currentField.isFieldType(FieldType.CHOICE)) {
                    fieldScore += 50;
                }

                for (int direction = 0; direction < 8; direction++) {
                    BoardField neighbour = currentField.getNeighbour(direction);
                    if (neighbour == null || neighbour.isFieldType(FieldType.WALL))
                        fieldScore += 15;
                    else fieldScore += 0;

                    if (neighbour == null) continue;

                    if (neighbour.isFieldType(FieldType.BONUS) || neighbour.isFieldType(FieldType.CHOICE)) {
                        fieldScore += 0;
                    }
                }

                currentField.setStaticScore(fieldScore);
            }
        }
    }

    /* This function evaluates the current board for a player */
    public int evaluate(int playerId) {
        return 0;
    }

    /* This function evaluates the given board for a player */
    public int evaluate(int playerId, Board board) {
        return 0;
    }
}
