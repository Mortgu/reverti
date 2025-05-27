package de.oth.board;

import de.oth.board.types.FieldProcessor;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;

import java.util.HashMap;
import java.util.Map;

public class BoardField {

    private final int row, column;
    private char character;
    private int staticScore = 0, dynamicScore = 0;

    // private CharacterType characterType;

    // Replacement for CharacterType which will be removed
    private FieldProcessor fieldProcessor;

    /*
     * Empty decides if a field is playable, meaning that a player can place on it
     */
    private boolean empty = true, reachable = false;

    private int threateningMovesCount = 0;
    private int capturedStonesCount = 0;

    // Pointer to neighbour fields!
    // key = {output_dir_1, output_dir_2}
    private final NeighbourMap neighbours;

    public BoardField(int row, int column, char character) {
        this.row = row;
        this.column = column;
        this.character = character;

        // this.characterType = CharacterType.getType(character);
        this.fieldProcessor = FieldProcessor.getProcessor(character);

        this.neighbours = new NeighbourMap();

        // Set empty to true if it is a placeable, free field type
        // TODO: setEmpty(this.characterType.isFieldState(FieldState.FREE));
        setEmpty(FieldProcessor.getProcessor(character).isFieldState(FieldState.FREE));
    }

    public BoardField(BoardField other) {
        this(other, new HashMap<>());
    }

    public BoardField(BoardField other, Map<BoardField, BoardField> originalToCopyMap) {
        this.row = other.getRow();
        this.column = other.getColumn();

        this.character = other.getCharacter();
        this.staticScore = other.getStaticScore();
        this.dynamicScore = other.getDynamicScore();

        // this.characterType = other.getCharacterType();
        this.fieldProcessor = other.getFieldProcessor();
        this.threateningMovesCount = other.getThreateningMovesCount();
        this.capturedStonesCount = other.getCapturedStonesCount();

        this.empty = other.isEmpty();
        this.reachable = other.isReachable();

        // Initialisiere die NeighbourMap. Die orginalen verlinkungen bleiben bestehen.
        // Keine Deep Copy
        this.neighbours = other.neighbours;

        /*
         * // Füge DIESE Kopie sofort in die Map ein, bevor Nachbarn kopiert werden
         * originalToCopyMap.put(other, this);
         * 
         * // Kopiere die Nachbarn unter Verwendung der Map
         * for (Map.Entry<DirectionPair, BoardField> entry :
         * other.neighbours.entrySet()) {
         * DirectionPair originalDirection = entry.getKey();
         * BoardField originalNeighbour = entry.getValue();
         * 
         * // Verwende die Kopie des Nachbarn, falls vorhanden
         * BoardField copiedNeighbour = originalToCopyMap.get(originalNeighbour);
         * if (copiedNeighbour == null) {
         * // Erstelle eine neue Kopie (rekursiv)
         * copiedNeighbour = new BoardField(originalNeighbour, originalToCopyMap);
         * }
         * 
         * // Kopiere den DirectionPair
         * DirectionPair copiedDirection = new DirectionPair(originalDirection);
         * 
         * // Füge den kopierten Nachbarn hinzu
         * this.neighbours.put(copiedDirection, copiedNeighbour);
         * }
         */
    }

    @Override
    public String toString() {
        return "(" + column + ", " + row + ')';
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
        // -> Objects.hash(row, column); ineffizent? 1,550 ms
        return 31 * row + column;
    }

    public int getInt(int player) {
        return ((row & 0xFF) << 16)
                + ((column & 0xFF) << 8)
                + (player & 0xFF);
    }

    public static int[] intToObj(int i) {
        int[] b = new int[]{
                (i >> 16) & 0xFF,
                (i >> 8) & 0xFF,
                i & 0xFF,
        };

        return b;
    }

    public BoardField(int row, int column) {
        this(row, column, '0');
    }

    public void setNeighbour(int direction, BoardField boardField) {
        this.neighbours.put(new DirectionPair(direction, direction), boardField);
        boardField.setReachable(true);
    }

    public void setNeighbour(DirectionPair direction, BoardField boardField) {
        this.neighbours.put(direction, boardField);
        boardField.setReachable(true);
    }

    public boolean isAFieldOfAPlayer() {
        return (Character.isDigit(character) && Character.getNumericValue(character) > 0
                && Character.getNumericValue(character) <= 8) ||
                isFieldProcessor(FieldProcessor.EXPANSION);
    }

    public boolean isFieldOfPlayer(int player) {
        // TODO: DOSE MOVE MANAGER WORK IF THIS IS NOT CHECKED?
        // if (isCharacterType(CharacterType.EXPANSION)) return true;

        if (!isFieldProcessor(FieldProcessor.PLAYER) || !Character.isDigit(character))
            return false;

        int numericValue = Character.getNumericValue(character);
        return numericValue == player;
    }

    public boolean isEnemyOf(int player) {
        return (Character.isDigit(character) && Character.getNumericValue(character) > 0
                && Character.getNumericValue(character) != player) ||
                isFieldProcessor(FieldProcessor.EXPANSION);
    }

    public boolean isEnemyOf(Player player) {
        return (isFieldProcessor(FieldProcessor.PLAYER) && Character.getNumericValue(character) != player.getId())
                || isFieldProcessor(FieldProcessor.EXPANSION);
    }

    public HashMap<DirectionPair, BoardField> getNeighbours() {
        return neighbours;
    }

    public BoardField getNeighbour(int direction) {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getKey().getOutDir() == direction) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * Gibt den DirectionPair zurück, der die Richtung zum übergebenen Nachbarfeld
     * beschreibt.
     */
    public DirectionPair getDirectionPair(BoardField neighbour) {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getValue().equals(neighbour)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public DirectionPair getDirectionPair(int outputDir, BoardField neighbour) {
        for (Map.Entry<DirectionPair, BoardField> entry : this.getNeighbours().entrySet()) {
            if (entry.getValue().equals(neighbour) && entry.getKey().getOutDir() == outputDir) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Gibt das Nachbarfeld zurück, das über die angegebene Eingangsrichtung (inDir)
     * verbunden ist.
     */
    public BoardField getNeighbourByInDir(int inDir) {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getKey().getInDir() == inDir) {
                return entry.getValue();
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return empty;
    }

    public void setEmpty(boolean empty) {
        this.empty = empty;
    }

    public void setCharacter(char character) {
        this.character = character;

        // this.setCharacterType(CharacterType.getType(character));
        this.setFieldProcessor(FieldProcessor.getProcessor(character));
        // logger.info(this + " character changed to " +
        // FieldProcessor.getProcessor(character));

        setEmpty(FieldProcessor.getProcessor(character).isFieldState(FieldState.FREE));
    }

    public void setInteger(int player) {
        setCharacter((char) (player + '0'));
    }

    public boolean isFieldProcessor(FieldProcessor fieldProcessor) {
        return this.fieldProcessor == fieldProcessor;
    }

    public boolean isFieldState(FieldState state) {
        return this.fieldProcessor.isFieldState(state);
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

    public boolean isReachable() {
        return reachable;
    }

    public void setReachable(boolean reachable) {
        this.reachable = reachable;
    }

    public int getStaticScore() {
        return staticScore;
    }

    public void setStaticScore(int staticScore) {
        this.staticScore = staticScore;
        this.dynamicScore = staticScore;
    }

    public void addToScore(int value) {
        this.staticScore += value;
    }

    public FieldProcessor getFieldProcessor() {
        return fieldProcessor;
    }

    public void setFieldProcessor(FieldProcessor fieldProcessor) {
        this.fieldProcessor = fieldProcessor;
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

    public BoardField[] getPlayableNeighbors() {
        return neighbours.values().stream()
                .filter(neighbour -> neighbour != null) // Ensure the neighbor exists
                .filter(neighbour -> !neighbour.isFieldProcessor(FieldProcessor.WALL)) // Exclude walls
                .toArray(BoardField[]::new); // Collect the filtered neighbors into an array
    }

    public int getDynamicScore() {
        return dynamicScore;
    }

    public void setDynamicScore(int dynamicScore) {
        this.dynamicScore = dynamicScore;
    }
}
