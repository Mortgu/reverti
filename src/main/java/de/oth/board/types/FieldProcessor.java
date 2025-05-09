package de.oth.board.types;

import de.oth.board.triggers.BonusField;
import de.oth.board.triggers.ChoiceField;
import de.oth.board.triggers.FieldTrigger;
import de.oth.board.triggers.InversionField;

/**
 * The 'FieldProcessor' enum defines various field types on the game board and their associated properties,
 * such as state and trigger logic. It provides methods for processing and identifying fields based on their symbols.
 */
public enum FieldProcessor {
    /**
     * Inversion field: Rotates all player stones.
     */
    INVERSION('i', FieldState.FREE, new InversionField(), 0),

    /**
     * Choice field: Allows the player to make a selection.
     */
    CHOICE('c', FieldState.FREE, new ChoiceField(), 2),

    /**
     * Bonus field: Grants eather a bonus bomb or a bonus override stone to the player.
     */
    BONUS('b', FieldState.FREE, new BonusField(), 20),

    /**
     * Expansion field: Counts a regular an enemy field, but can be sat on with an override stone.
     */
    EXPANSION('x', FieldState.BLOCKED, new FieldTrigger(), 0),

    /**
     * Empty field
     */
    EMPTY('0', FieldState.FREE, new FieldTrigger(), 0),

    /**
     * Wall field: Blocks the game board without any special logic.
     */
    WALL('-', FieldState.BLOCKED, new FieldTrigger(), 0),

    /**
     * Player field: Represents the position of a player.
     */
    PLAYER('?', FieldState.BLOCKED, new FieldTrigger(), 0);

    private char trigger;
    private final FieldState fieldState;
    private final FieldTrigger fieldTrigger;
    private int messageContent;

    /**
     * Constructor for the 'FieldProcessor' enum.
     *
     * @param trigger the symbol representing the field type
     * @param fieldState the state of the field (free or blocked)
     * @param fieldTrigger the logic executed when the field is triggered
     */
    FieldProcessor(char trigger, FieldState fieldState, FieldTrigger fieldTrigger, int messageContent) {
        this.trigger = trigger;
        this.fieldState = fieldState;
        this.fieldTrigger = fieldTrigger;
        this.messageContent = messageContent;
    }

    /**
     * Returns the corresponding 'FieldProcessor' based on the given symbol.
     *
     * @param trigger the symbol of the field
     * @return the corresponding 'FieldProcessor', or 'WALL' if no match is found
     */
    public static FieldProcessor getProcessor(char trigger) {
        if (Character.isDigit(trigger) && Character.getNumericValue(trigger) > 0)
            return PLAYER;

        for (FieldProcessor processor : values())
            if (processor.trigger == trigger) return processor;
        // Default value if no match is found
        return WALL;
    }

    /**
     * Returns the corresponding '{@link de.oth.board.triggers.FieldTrigger FieldTrigger}' based on the given symbol.
     *
     * @param trigger the symbol of the field
     * @return the corresponding '{@link de.oth.board.triggers.FieldTrigger FieldTrigger}', or a new '{@link de.oth.board.triggers.FieldTrigger FieldTrigger}' if no match is found
     */
    public static FieldTrigger getTrigger(char trigger) {
        if (Character.isDigit(trigger) && Character.getNumericValue(trigger) > 0)
            return PLAYER.getFieldTrigger();

        for (FieldProcessor processor : values())
            if (processor.trigger == trigger) return processor.getFieldTrigger();
        // Default trigger if no match is found
        return new FieldTrigger();
    }

    /**
     * Checks if the current field state matches the given state.
     *
     * @param fieldState the field state to check
     * @return 'true' if the state matches, otherwise 'false'
     */
    public boolean isFieldState(FieldState fieldState) {
        return this.fieldState == fieldState;
    }

    /**
     * Sets the symbol of the field.
     *
     * @param trigger the new symbol of the field
     */
    public void setTrigger(char trigger) {
        this.trigger = trigger;
    }

    /**
     * Returns the symbol of the field.
     *
     * @return the symbol of the field
     */
    public char getTrigger() {
        return trigger;
    }

    /**
     * Returns the state of the field.
     *
     * @return the state of the field
     */
    public FieldState getFieldState() {
        return fieldState;
    }

    /**
     * Returns the logic of the field.
     *
     * @return the logic of the field
     */
    public FieldTrigger getFieldTrigger() {
        return fieldTrigger;
    }

    public int getMessageContent() {
        return messageContent;
    }

    public void setMessageContent(int messageContent) {
        this.messageContent = messageContent;
    }
}