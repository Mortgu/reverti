package de.oth.board.triggers.utils;

import java.util.Objects;

public class DirectionPair {
    private final int outDir;
    private final int inDir;

    public DirectionPair(int outDir, int inDir) {
        this.outDir = outDir;
        this.inDir = inDir;
    }

    // Copy Constructor
    public DirectionPair(DirectionPair other) {
        this.inDir = other.inDir;
        this.outDir = other.outDir;
    }

    public int getOutDir() {
        return outDir;
    }

    public int getInDir() {
        return inDir;
    }

    @Override
    public String toString() {
        return "[" + outDir + "," + inDir + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DirectionPair)) return false;
        DirectionPair that = (DirectionPair) o;
        return outDir == that.outDir && inDir == that.inDir;
    }

    @Override
    public int hashCode() {
        return Objects.hash(outDir, inDir);
    }
}
