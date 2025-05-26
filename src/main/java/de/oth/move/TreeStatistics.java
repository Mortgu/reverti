package de.oth.move;

import java.util.logging.Logger;

public class TreeStatistics {

    private final Logger logger = Logger.getLogger("Bob");

    private int totalNodes = 0;
    private int interiorNodes = 0;
    private int leafNodes = 0;
    private int totalMoves = 0;
    private long startTime;

    public void startTiming() {
        this.startTime = System.nanoTime();
    }

    public void reset() {
        totalNodes = 1;
        interiorNodes = 1;
        leafNodes = 0;
    }

    public void recordNode(boolean isLeaf) {
        totalNodes++;
        if (isLeaf) {
            leafNodes++;
        } else {
            interiorNodes++;
        }
    }

    public void printStatistics(int depth) {
        long totalTimeNano = System.nanoTime() - startTime;
        double totalTimeMs = totalTimeNano / 1_000_000.0;
        double timePerStateUs = (totalNodes == 0) ? 0 : totalTimeNano / (double) totalNodes / 1_000.0;
        double branchingFactor = (interiorNodes == 0) ? 0 : (totalNodes - 1.0) / interiorNodes;

        String stats = String.format("""
        =========== Minimax Statistics ==========
        %-30s %10d
        %-30s %10d
        %-30s %10d
        %-30s %10d
        %-30s %10.3f
        %-30s %10.3f
        %-30s %10.3f
        =========================================
        """,
                "Move:", ++totalMoves,
                "Total nodes:", totalNodes,
                "Interior:", interiorNodes,
                "Leaf:", leafNodes,
                "Branching factor:", branchingFactor,
                "Time per state (us):", timePerStateUs,
                "Total computation time (ms):", totalTimeMs
        );

        logger.info("\n" + stats);
    }

    public int getTotalNodes() {
        return totalNodes;
    }

    public int getInteriorNodes() {
        return interiorNodes;
    }

    public int getLeafNodes() {
        return leafNodes;
    }
}
