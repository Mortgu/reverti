package de.oth.board.types;

import de.oth.board.triggers.BonusField;
import de.oth.board.triggers.ChoiceField;
import de.oth.board.triggers.FieldTrigger;
import de.oth.board.triggers.InversionField;

public enum FieldProcessor {
    INVERSION('i', FieldState.FREE, new InversionField()),
    CHOICE('c', FieldState.FREE, new ChoiceField()),
    BONUS('b', FieldState.FREE, new BonusField()),
    EXPANSION('x', FieldState.BLOCKED, new FieldTrigger()),

    EMPTY('0', FieldState.FREE, new FieldTrigger()),
    WALL('-', FieldState.BLOCKED, new FieldTrigger()),
    PLAYER('?', FieldState.BLOCKED, new FieldTrigger());

    private char trigger;
    private final FieldState fieldState;
    private final FieldTrigger fieldTrigger;

    FieldProcessor(char trigger, FieldState fieldState, FieldTrigger fieldTrigger) {
        this.trigger = trigger;
        this.fieldState = fieldState;
        this.fieldTrigger = fieldTrigger;
    }

    public static FieldProcessor getProcessor(char trigger) {
        if (Character.isDigit(trigger) && Character.getNumericValue(trigger) > 0)
            return PLAYER;

        for (FieldProcessor processor : values())
            if (processor.trigger == trigger) return processor;
        // If not found return a default Processor! Dose nothing!
        return WALL;
    }

    public static FieldTrigger getTrigger(char trigger) {
        if (Character.isDigit(trigger) && Character.getNumericValue(trigger) > 0)
            return PLAYER.getFieldTrigger();

        for (FieldProcessor processor : values())
            if (processor.trigger == trigger) return processor.getFieldTrigger();
        // If not found return a default trigger! Dose nothing!
        return new FieldTrigger();
    }

    public boolean isFieldState(FieldState fieldState) {
        return this.fieldState == fieldState;
    }

    public void setTrigger(char trigger) {
        this.trigger = trigger;
    }

    public char getTrigger() {
        return trigger;
    }

    public FieldState getFieldState() {
        return fieldState;
    }

    public FieldTrigger getFieldTrigger() {
        return fieldTrigger;
    }
}