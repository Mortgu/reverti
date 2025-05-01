package de.oth.board;

import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldProcessor;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldTrigger;
import de.oth.board.utils.DirectionPair;
import de.oth.board.utils.NeighbourMap;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class BoardField {

    private final int row, column;
    private char character;
    private int score = 0;

    /// @deprecated
    private CharacterType characterType;

    // Replacement for CharacterType which will be removed
    private FieldTrigger fieldTrigger;

    /* Empty decides if a field is playable, meaning that a player can place on it  */
    private boolean empty = true, reachable = false;

    // Pointer to neighbour fields!
    // key = {output_dir_1, output_dir_2}
    private final NeighbourMap neighbours;

    public BoardField(int row, int column, char character) {
        this.row = row;
        this.column = column;
        this.character = character;

        this.characterType = CharacterType.getType(character);
        this.fieldTrigger = FieldProcessor.getTrigger(character);

        this.neighbours = new NeighbourMap();

        // Set empty to true if it is a placeable, free field type
        setEmpty(this.characterType.isFieldState(FieldState.FREE));
        setEmpty(FieldProcessor.getProcessor(character).isFieldState(FieldState.FREE));
    }

    public BoardField(BoardField other) {
        this(other, new HashMap<>()); // Startet die Rekursion mit einer leeren Map
    }

    public BoardField(BoardField other, Map<BoardField, BoardField> originalToCopyMap) {
        this.row = other.getRow();
        this.column = other.getColumn();

        this.character = other.getCharacter();
        this.score = other.getScore();

        this.characterType = other.getCharacterType();
        this.fieldTrigger = other.getFieldTrigger();

        this.empty = other.isEmpty();
        this.reachable = other.isReachable();

        // Initialisiere die NeighbourMap
        this.neighbours = new NeighbourMap();

        // Füge DIESE Kopie sofort in die Map ein, bevor Nachbarn kopiert werden
        originalToCopyMap.put(other, this);

        // Kopiere die Nachbarn unter Verwendung der Map
        for (Map.Entry<DirectionPair, BoardField> entry : other.neighbours.entrySet()) {
            DirectionPair originalDirection = entry.getKey();
            BoardField originalNeighbour = entry.getValue();

            // Verwende die Kopie des Nachbarn, falls vorhanden
            BoardField copiedNeighbour = originalToCopyMap.get(originalNeighbour);
            if (copiedNeighbour == null) {
                // Erstelle eine neue Kopie (rekursiv)
                copiedNeighbour = new BoardField(originalNeighbour, originalToCopyMap);
            }

            // Kopiere den DirectionPair
            DirectionPair copiedDirection = new DirectionPair(
                    originalDirection.getInDir(),
                    originalDirection.getOutDir()
            );

            // Füge den kopierten Nachbarn hinzu
            this.neighbours.put(copiedDirection, copiedNeighbour);
        }
    }

    @Override
    public String toString() {
        return "(" + column + ", " + row + ')';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BoardField field = (BoardField) obj;
        return column == field.column && row == field.row;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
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
        return (Character.isDigit(character) && Character.getNumericValue(character) > 0 && Character.getNumericValue(character) < 8) || isCharacterType(CharacterType.EXPANSION);
    }

    public boolean isFieldOfPlayer(int player) {
        // TODO: DOSE MOVE MANAGER WORK IF THIS IS NOT CHECKED?
        //if (isCharacterType(CharacterType.EXPANSION)) return true;
        //if (isFieldProcessor(FieldProcessor.EXPANSION)) return true;

        if (!isCharacterType(CharacterType.PLAYER) || !Character.isDigit(character))
            return false;
        if (!isFieldProcessor(FieldProcessor.PLAYER) || !Character.isDigit(character))
            return false;

        int numericValue = Character.getNumericValue(character);
        return numericValue == player;
    }

    public boolean isEnemyOf(int player) {
        return (Character.isDigit(character) && Character.getNumericValue(character) > 0 && Character.getNumericValue(character) != player) ||
                isCharacterType(CharacterType.EXPANSION) || isFieldProcessor(FieldProcessor.EXPANSION);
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
     * Gibt den DirectionPair zurück, der die Richtung zum übergebenen Nachbarfeld beschreibt.
     */
    public DirectionPair getDirectionPair(BoardField neighbour) {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getValue().equals(neighbour)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Gibt das Nachbarfeld zurück, das über die angegebene Eingangsrichtung (inDir) verbunden ist.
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

        this.setCharacterType(CharacterType.getType(character));
        this.setFieldTrigger(FieldProcessor.getTrigger(character));

        setEmpty(FieldProcessor.getProcessor(character).isFieldState(FieldState.FREE));
        setEmpty(this.characterType.isFieldState(FieldState.FREE));
    }

    public void setInteger(int player) {
        setCharacter((char) (player + '0'));
    }

    /*private Integer setOwner(char character) {
        return isAFieldOfAPlayer() ? isCharacterType(CharacterType.EXPANSION) ? 9 :
                Integer.parseInt(String.valueOf(character)) : -1;
    }*/

    public void setCharacterType(CharacterType characterType) {
        this.characterType = characterType;
    }

    public CharacterType getCharacterType() {
        return characterType;
    }

    public boolean isCharacterType(CharacterType characterType) {
        return this.characterType == characterType;
    }

    public boolean isFieldProcessor(FieldProcessor fieldProcessor) {
        return this.fieldTrigger == fieldProcessor.getFieldTrigger();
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

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public FieldTrigger getFieldTrigger() {
        return fieldTrigger;
    }

    public void setFieldTrigger(FieldTrigger fieldTrigger) {
        this.fieldTrigger = fieldTrigger;
    }
}
