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
    private boolean isPassMove = false;
    // Pointer to neighbour fields!
    // key = {output_dir_1, output_dir_2}
    private final NeighbourMap<BoardField> neighbours;

    private int communityId;
    private boolean visited;

    public BoardField(int row, int column, char character) {
        this.row = row;
        this.column = column;

        /* initializes this.character, this.fieldType and this.ownerId */
        setCharacter(character);

        this.neighbours = new NeighbourMap<>();
        this.visited = false;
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

        //this.characterType = other.getCharacterType();
        this.fieldType = other.getFieldType();
        this.threateningMovesCount = other.getThreateningMovesCount();
        this.capturedStonesCount = other.getCapturedStonesCount();

        // Initialisiere die NeighbourMap. Die Original verlinkungen bleiben bestehen. Keine Deep Copy
        this.neighbours = other.neighbours;

        this.communityId = other.getCommunityId();
        this.visited = other.isVisited();
    }

    @Override
    public String toString() {
        return "(" + column + ", " + row + ", " + communityId + ')';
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
        return 31 * row + column;
    }

    public BoardField(int row, int column) {
        this(row, column, '0');
    }

    public boolean isAFieldOfAPlayer() {
        return (Character.isDigit(character) && Character.getNumericValue(character) > 0 && Character.getNumericValue(character) <= 8) ||
                isFieldType(FieldType.EXPANSION);
    }

    public boolean isFieldOfPlayer(int player) {
        if (!isFieldType(FieldType.PLAYER) || !Character.isDigit(character))
            return false;

        int numericValue = Character.getNumericValue(character);
        return numericValue == player;
    }

    public boolean isEnemyOf(int player) {
        return (Character.isDigit(character) && Character.getNumericValue(character) > 0 && Character.getNumericValue(character) != player) ||
                isFieldType(FieldType.EXPANSION);
    }

    public boolean isEnemyOf(Player player) {
        return (isFieldType(FieldType.PLAYER) && Character.getNumericValue(character) != player.getId())
                || isFieldType(FieldType.EXPANSION);
    }

    public HashMap<DirectionPair, BoardField> getNeighbours() {
        return neighbours;
    }

    public void setNeighbour(int direction, BoardField boardField) {
        this.neighbours.put(new DirectionPair(direction, direction), boardField);
    }

    public void setNeighbour(DirectionPair direction, BoardField boardField) {
        this.neighbours.put(direction, boardField);
    }

    public static BoardField getPassField() {
        BoardField passMove = new BoardField(-1, -1);
        passMove.isPassMove = true;
        return passMove;
    }

    public boolean isPass() {
        return isPassMove;
    }

    public BoardField setPassMove(boolean passMove) {
        isPassMove = passMove;
        return this;
    }

   /*public void setNeighbour(int direction, BoardField boardField) {
        // Erstellen Sie ein DirectionPair, um es in der ursprünglichen Map zu speichern.
        // Der inDir-Wert muss hier einen Standardwert (z.B. 0 oder -1) haben,
        // da er in dieser Signatur nicht gegeben ist.
        DirectionPair newDirectionPair = new DirectionPair(direction, 0); // Annahme: inDir ist hier nicht relevant oder hat einen Standardwert
        setNeighbour(newDirectionPair, boardField); // Ruft die überladene Methode auf
    }*/

   /* public void setNeighbour(DirectionPair direction, BoardField boardField) {
        // Fügen Sie den Eintrag zu BEIDEN Maps hinzu
        this.neighbours.put(direction, boardField); // Nutzt die spezielle Logik der NeighbourMap
        this.neighboursByOutDir.put(direction.getOutDir(), boardField); // Schneller Zugriff über outDir
        boardField.setReachable(true);
    }

    // O(1)
    public BoardField getNeighbour(int direction) {
        return neighboursByOutDir.get(direction);
    }
*/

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
        // Diese Methode muss weiterhin über die ursprüngliche Map iterieren,
        // da sie ein BoardField als Eingabe nimmt und das DirectionPair finden muss.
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

    public void setCharacter(char character) {
        this.character = character;

        this.fieldType = FieldType.getFieldType(character);
        this.ownerId = Character.isDigit(character) && Character.getNumericValue(character) > 0 ?
                Character.getNumericValue(character) : isFieldType(FieldType.EXPANSION) ? 9 : -1;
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

    public int getCommunityId() {
        return communityId;
    }

    public void setCommunityId(int communityId) {
        this.communityId = communityId;
    }

    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }
}
