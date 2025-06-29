package de.oth.board;

import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldType;

import java.util.HashMap;
import java.util.Map;

public class BoardField {

    private final int row, column;
    private char character;
    private int ownerId = -1;

    private int staticScore = 0, dynamicScore = 0;

    private FieldType fieldType;

    private int threateningMovesCount = 0;
    private int capturedStonesCount = 0;
    private boolean isPhiMove = false;

    private final BoardField[] neighbourArray;
    private final int[] directions;

    public BoardField(int row, int column, char character) {
        this.row = row;
        this.column = column;

        /* initializes this.character, this.fieldType and this.ownerId */
        setCharacter(character);

        this.neighbourArray = new BoardField[8];
        this.directions = new int[8];
    }

    public BoardField(BoardField other) {
        this(other, new HashMap<>());
    }

    public BoardField(BoardField other, Map<BoardField, BoardField> originalToCopyMap) {
        this.row = other.getRow();
        this.column = other.getColumn();

        this.character = other.getCharacter();
        this.ownerId = other.getOwnerId();

        this.staticScore = other.getStaticScore();
        this.dynamicScore = other.getDynamicScore();

        // this.characterType = other.getCharacterType();
        this.fieldType = other.getFieldType();
        this.threateningMovesCount = other.getThreateningMovesCount();
        this.capturedStonesCount = other.getCapturedStonesCount();

        // Initialisiere die NeighbourMap. Die Original verlinkungen bleiben bestehen.
        // Keine Deep Copy
        this.neighbourArray = other.neighbourArray;
        this.directions = other.directions;
    }

    @Override
    public String toString() {
        return "(" + column + ", " + row  + ')';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        BoardField field = (BoardField) obj;
        return column == field.column && row == field.row;
    }

    @Override
    public int hashCode() {
        return 31 * row + column;
    }

    public BoardField(int row, int column) {
        this(row, column, '0');
    }

    public boolean isAFieldOfAPlayer() {
        return (Character.isDigit(character) && Character.getNumericValue(character) > 0
                && Character.getNumericValue(character) <= 8) ||
                isFieldType(FieldType.EXPANSION);
    }

    public boolean isFieldOfPlayer(int player) {
        if (!isFieldType(FieldType.PLAYER) || !Character.isDigit(character))
            return false;

        int numericValue = Character.getNumericValue(character);
        return numericValue == player;
    }

    public boolean isEnemyOf(int player) {
        return getOwnerId() > 0 && getOwnerId() != player;
    }

    public boolean isEnemyOf(Player player) {
        return (isFieldType(FieldType.PLAYER) && Character.getNumericValue(character) != player.getId())
                || isFieldType(FieldType.EXPANSION);
    }

    public void setPhiMove(boolean phiMove) {
        isPhiMove = phiMove;
    }

    public BoardField getNeighbour(int direction) {
        if (direction == -1 || getNeighbourArray()[direction] == null) return null;
        return getNeighbourArray()[direction];
    }

    public void setCharacter(char character) {
        this.character = character;

        this.fieldType = FieldType.getFieldType(character);
        this.ownerId = Character.isDigit(character) && Character.getNumericValue(character) > 0
                ? Character.getNumericValue(character)
                : isFieldType(FieldType.EXPANSION) ? 9 : -1;
    }

    public boolean bordersWall(int direction) {
        BoardField neighbour = getNeighbour(direction);
        return neighbour != null && neighbour.isFieldType(FieldType.WALL);
    }

    public void setInteger(int player) {
        setCharacter((char) (player + '0'));
    }

    public boolean isFieldType(FieldType fieldType) {
        return this.fieldType == fieldType;
    }

    public void setMessageContent(int messageContent) {
        this.fieldType.setMessageContent(messageContent);
    }

    public int getMessageContent() {
        return fieldType.getMessageContent();
    }

    public boolean isFieldState(FieldState state) {
        return this.fieldType.isFieldState(state);
    }

    public char getCharacter() {
        return character;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getDynamicScore() {
        return dynamicScore;
    }

    public void setDynamicScore(int dynamicScore) {
        this.dynamicScore = dynamicScore;
    }

    public int getStaticScore() {
        return staticScore;
    }

    public void setStaticScore(int staticScore) {
        this.staticScore = staticScore;
    }

    public FieldType getFieldType() {
        return fieldType;
    }

    private void setFieldType(FieldType fieldType) {
        this.fieldType = fieldType;
    }

    public int getThreateningMovesCount() {
        return threateningMovesCount;
    }

    public void setThreateningMovesCount(int threateningMovesCount) {
        this.threateningMovesCount = threateningMovesCount;
    }

    public int getCapturedStonesCount() {
        return capturedStonesCount;
    }

    public void setCapturedStonesCount(int capturedStonesCount) {
        this.capturedStonesCount = capturedStonesCount;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public boolean isPhiMove() {
        return isPhiMove;
    }

    public BoardField[] getNeighbourArray() {
        return neighbourArray;
    }

    public int[] getDirections() {
        return directions;
    }
}

