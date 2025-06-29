package de.oth.game;

import java.util.logging.Logger;

public class TreeStatistics {

    //test
    private final Logger logger = Logger.getLogger("Bob");

    private int totalNodes = 0;
    private int interiorNodes = 0;
    private int leafNodes = 0;
    private int totalMoves = 0;

    private double branchingFactor = 0;

    private long startTime, endTime;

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
        long totalTimeMs = System.currentTimeMillis() - startTime;
        double timePerStateUs = (totalNodes == 0) ? 0 : totalTimeMs / (double) totalNodes / 1_000.0;
        branchingFactor = (interiorNodes == 0) ? 0 : (totalNodes - 1.0) / interiorNodes;

        String stats = String.format("""
        =========== Minimax Statistics ==========
        %-30s %10d
        %-30s %10d
        %-30s %10d
        %-30s %10d
        %-30s %10.3f
        %-30s %10.3f
        %-30s %10d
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

    public void buildStatistics(int depth) {
        long totalTimeMs = System.currentTimeMillis() - startTime;
        double timePerStateUs = (totalNodes == 0) ? 0 : totalTimeMs / (double) totalNodes / 1_000.0;
        branchingFactor = (interiorNodes == 0) ? 0 : (totalNodes - 1.0) / interiorNodes;
    }


    @Override
    public String toString() {
        return "TreeStatistics{" +
                "totalNodes=" + totalNodes +
                ", interiorNodes=" + interiorNodes +
                ", leafNodes=" + leafNodes +
                ", totalMoves=" + totalMoves +
                ", startTime=" + startTime +
                '}';
    }


    public int getTotalNodes() {
        return totalNodes;
    }

    public void setTotalNodes(int totalNodes) {
        this.totalNodes = totalNodes;
    }

    public int getInteriorNodes() {
        return interiorNodes;
    }

    public void setInteriorNodes(int interiorNodes) {
        this.interiorNodes = interiorNodes;
    }

    public int getLeafNodes() {
        return leafNodes;
    }

    public void setLeafNodes(int leafNodes) {
        this.leafNodes = leafNodes;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public void setTotalMoves(int totalMoves) {
        this.totalMoves = totalMoves;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public double getBranchingFactor() {
        return branchingFactor;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
}
