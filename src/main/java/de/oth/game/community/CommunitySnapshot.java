package de.oth.game.community;

import de.oth.board.BoardField;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CommunitySnapshot {

    public enum CommunityAction { CREATE, MERGE, EXPAND };

    private int playerId;
    private BoardField field;

    private Set<Integer> neighbourCommunities;
    private int newCommunityId, targetCommunityId;
    private Community targetCommunity;
    private int oldPlayerStones;

    private CommunityAction communityAction;

    private Set<Integer> neighborCommunities;
    private Map<Integer, Community> mergedCommunities;

    public CommunitySnapshot(int playerId, BoardField field) {
        this.playerId = playerId;
        this.field = field;

        this.neighborCommunities = new HashSet<>();
        this.mergedCommunities = new HashMap<>();
    }

    @Override
    public String toString() {
        return "CommunitySnapshot{" +
                "playerId=" + playerId +
                ", field=" + field +
                ", neighbourCommunities=" + neighbourCommunities +
                ", newCommunityId=" + newCommunityId +
                ", targetCommunityId=" + targetCommunityId +
                ", targetCommunity=" + targetCommunity +
                ", oldPlayerStones=" + oldPlayerStones +
                ", communityAction=" + communityAction +
                ", neighborCommunities=" + neighborCommunities +
                ", mergedCommunities=" + mergedCommunities +
                '}';
    }

    public int getPlayerId() {
        return playerId;
    }

    public BoardField getField() {
        return field;
    }

    public Set<Integer> getNeighbourCommunities() {
        return neighbourCommunities;
    }

    public void setNeighbourCommunities(Set<Integer> neighbourCommunities) {
        this.neighbourCommunities = neighbourCommunities;
    }

    public CommunityAction getAction() {
        return communityAction;
    }

    public void setAction(CommunityAction communityAction) {
        this.communityAction = communityAction;
    }

    public int getNewCommunityId() {
        return newCommunityId;
    }

    public void setNewCommunityId(int newCommunityId) {
        this.newCommunityId = newCommunityId;
    }

    public int getTargetCommunityId() {
        return targetCommunityId;
    }

    public void setTargetCommunityId(int targetCommunityId) {
        this.targetCommunityId = targetCommunityId;
    }

    public int getOldPlayerStones() {
        return oldPlayerStones;
    }

    public void setOldPlayerStones(int oldPlayerStones) {
        this.oldPlayerStones = oldPlayerStones;
    }

    public Map<Integer, Community> getMergedCommunities() {
        return mergedCommunities;
    }

    public void setMergedCommunities(Map<Integer, Community> mergedCommunities) {
        this.mergedCommunities = mergedCommunities;
    }

    public void addMergedCommunities(int id, Community community) {
        this.mergedCommunities.put(id, new Community(community));
    }

    public Set<Integer> getNeighborCommunities() {
        return neighborCommunities;
    }

    public void setNeighborCommunities(Set<Integer> neighborCommunities) {
        this.neighborCommunities = neighborCommunities;
    }

    public CommunityAction getCommunityAction() {
        return communityAction;
    }

    public void setCommunityAction(CommunityAction communityAction) {
        this.communityAction = communityAction;
    }

    public Community getTargetCommunity() {
        return targetCommunity;
    }

    public void setTargetCommunity(Community targetCommunity) {
        this.targetCommunity = new Community(targetCommunity);
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public void setField(BoardField field) {
        this.field = field;
    }
}
