package de.oth.board.utils;

import de.oth.board.BoardField;
import de.oth.board.snapshots.FieldTriggerSnapshot;
import de.oth.board.types.CharacterType;

import java.util.HashMap;
import java.util.Map;

/// USED FOR MOVE UNDO AND MINIMAX BACKTRACKING
public class MoveSnapshot {

    BoardField field;
    int previousOwner;
    char previousCharacter;
    int player;
    CharacterType characterType;
    int overrideStoneCountBefore;

    Map<BoardField, Integer> enclosedPreviousOwners = new HashMap<>();
    FieldTriggerSnapshot fieldTriggerSnapshot;

    public MoveSnapshot(BoardField field, int previousOwner, char previousCharacter, int player, CharacterType characterType, int overrideStoneCountBefore) {
        this.field = field;
        this.previousOwner = previousOwner;
        this.previousCharacter = previousCharacter;
        this.player = player;
        this.characterType = characterType;
        this.overrideStoneCountBefore = overrideStoneCountBefore;
    }

    public BoardField getField() {
        return field;
    }

    public void setField(BoardField field) {
        this.field = field;
    }

    public int getPreviousOwner() {
        return previousOwner;
    }

    public void setPreviousOwner(int previousOwner) {
        this.previousOwner = previousOwner;
    }

    public int getPlayer() {
        return player;
    }

    public void setPlayer(int player) {
        this.player = player;
    }

    public CharacterType getCharacterType() {
        return characterType;
    }

    public void setCharacterType(CharacterType characterType) {
        this.characterType = characterType;
    }

    public int getOverrideStoneCountBefore() {
        return overrideStoneCountBefore;
    }

    public void setOverrideStoneCountBefore(int overrideStoneCountBefore) {
        this.overrideStoneCountBefore = overrideStoneCountBefore;
    }

    public Map<BoardField, Integer> getEnclosedPreviousOwners() {
        return enclosedPreviousOwners;
    }

    public void setEnclosedPreviousOwners(Map<BoardField, Integer> enclosedPreviousOwners) {
        this.enclosedPreviousOwners = enclosedPreviousOwners;
    }

    public FieldTriggerSnapshot getFieldTriggerSnapshot() {
        return fieldTriggerSnapshot;
    }

    public void setFieldTriggerSnapshot(FieldTriggerSnapshot fieldTriggerSnapshot) {
        this.fieldTriggerSnapshot = fieldTriggerSnapshot;
    }

    public char getPreviousCharacter() {
        return previousCharacter;
    }

    public void setPreviousCharacter(char previousCharacter) {
        this.previousCharacter = previousCharacter;
    }
}
