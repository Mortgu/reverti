package de.oth.game.community;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldType;
import de.oth.game.TimeLimitExceeded;
import de.oth.move.MoveHandler;
import java.util.*;
import java.util.logging.Logger;

public class CommunityAnalyzer {

    private final Logger logger = Logger.getLogger("Bob");

    private final Board board;
    private final MoveHandler moveHandler;
    private final Map<Integer, Community> communities;

    public int currentCommunityId;

    public CommunityAnalyzer(Board board, MoveHandler moveHandler) {
        this.board = board;
        this.moveHandler = moveHandler;

        this.communities = new HashMap<>();
        this.currentCommunityId = 1;

        initializeCommunities();

        search();
    }

    public void search() {
        Player player = board.getPlayerPlayingAs();
        player.setDisqualified(false);

        for (BoardField position : player.getPositions()) {
            searchRecursive(position);
        }

        for (BoardField position : board.getPlayer(9).getPositions()) {
            searchRecursive(position);
        }
    }

    private void searchRecursive(BoardField start) {
        start.setVisited(true);

        if (start.isEnemyOf(board.getPlayerPlayingAs())) {
            board.getPlayer(start.getOwnerId()).setDisqualified(false);
        }

        for (Map.Entry<DirectionPair, BoardField> entry : start.getNeighbours().entrySet()) {
            if (!entry.getValue().isFieldType(FieldType.WALL) && !entry.getValue().isVisited()) {
                searchRecursive(entry.getValue());
            }
        }
    }


    public CommunityAnalyzer(CommunityAnalyzer other) {
        this.moveHandler = new MoveHandler(other.getMoveHandler());
        this.board = this.moveHandler.getBoard();

        this.communities = new HashMap<>(other.getCommunities());
        this.currentCommunityId = other.getCurrentCommunityId();
    }

    private void initializeCommunities() {
        boolean[][] visitedFields = new boolean[board.getHeight()][board.getWidth()];

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField field = board.get(row, column);

                if (!visitedFields[row][column] && field.getOwnerId() != -1) {
                    Community community = new Community(currentCommunityId++);
                    buildCommunity(field, community, visitedFields);

                    if (!community.getFields().isEmpty()) {
                        communities.put(community.getId(), community);
                        calculateReachabilityMap(community);
                    }
                }
            }
        }

        /* Set CommunityId to BoardFields */
        for (Community community : communities.values()) {
            for (BoardField field : community.getFields()) {
                field.setCommunityId(community.getId());
            }
        }
    }

    private void buildCommunity(BoardField startField, Community community, boolean[][] visited) {
        Queue<BoardField> queue = new LinkedList<>();
        queue.offer(startField);

        visited[startField.getRow()][startField.getColumn()] = true;

        while (!queue.isEmpty()) {
            BoardField current = queue.poll();
            community.addField(current);

            if (current.getOwnerId() != -1) {
                community.addPlayerStone(current.getOwnerId());
            }

            for (Map.Entry<DirectionPair, BoardField> entry : current.getNeighbours().entrySet()) {
                BoardField neighbour = entry.getValue();

                if (!visited[neighbour.getRow()][neighbour.getColumn()] && neighbour.getOwnerId() != -1) {
                    queue.offer(neighbour);
                    visited[neighbour.getRow()][neighbour.getColumn()] = true;
                }
            }
        }
    }

    private void calculateReachabilityMap(Community community) {
        if (community == null) return;

        boolean[][] reachable = new boolean[board.getHeight()][board.getWidth()];
        Queue<BoardField> queue = new LinkedList<>();

        for (BoardField field : community.getFields()) {
            queue.offer(field);
            reachable[field.getRow()][field.getColumn()] = true;
        }

        while (!queue.isEmpty()) {
            BoardField current = queue.poll();

            for (Map.Entry<DirectionPair, BoardField> entry : current.getNeighbours().entrySet()) {
                BoardField neighbour = entry.getValue();

                if (!reachable[neighbour.getRow()][neighbour.getColumn()] && !neighbour.isFieldType(FieldType.WALL)) {
                    reachable[neighbour.getRow()][neighbour.getColumn()] = true;
                    queue.offer(neighbour);
                }
            }
        }

        community.setReachabilityMap(reachable);
    }

    public CommunitySnapshot move(BoardField field, int playerId) {
        CommunitySnapshot snapshot = new CommunitySnapshot(playerId, field);

        Set<Integer> neighborCommunities = getNeighbouringCommunities(field);

        snapshot.setNeighborCommunities(new HashSet<>(neighborCommunities));

        if (neighborCommunities.isEmpty()) {
            Community newCommunity = new Community(currentCommunityId++);

            newCommunity.addField(field);
            newCommunity.addPlayerStone(playerId);

            communities.put(newCommunity.getId(), newCommunity);
            calculateReachabilityMap(newCommunity);

            field.setCommunityId(newCommunity.getId());

            snapshot.setAction(CommunitySnapshot.CommunityAction.CREATE);
            snapshot.setNewCommunityId(currentCommunityId);

            return snapshot;
        } else if (neighborCommunities.size() == 1) {
            int communityId = neighborCommunities.iterator().next();
            Community community = communities.get(communityId);

            snapshot.setAction(CommunitySnapshot.CommunityAction.EXPAND);
            snapshot.setTargetCommunityId(communityId);
            snapshot.setTargetCommunity(community);
            snapshot.setOldPlayerStones(community.getPlayerStones(playerId));

            community.addField(field);
            community.addPlayerStone(playerId);
            field.setCommunityId(communityId);

            return snapshot;
        } else {
            snapshot.setAction(CommunitySnapshot.CommunityAction.MERGE);

            for (int communityId : neighborCommunities) {
                Community community = communities.get(communityId);
                if (community != null) {
                    snapshot.addMergedCommunities(communityId, community);
                }
            }

            mergeCommunities(neighborCommunities, field, playerId);

            snapshot.setField(field);
            snapshot.setPlayerId(playerId);

            return snapshot;
        }
    }

    public void undoMove(CommunitySnapshot snapshot) {
        switch (snapshot.getAction()) {
            case CREATE -> {
                communities.remove(snapshot.getNewCommunityId());
                snapshot.getField().setCommunityId(-1);
                currentCommunityId--;
            }
            case EXPAND -> {
                Community community = communities.get(snapshot.getTargetCommunityId());
                community.removeField(snapshot.getField());
                community.setPlayerStones(snapshot.getPlayerId(), snapshot.getOldPlayerStones());
                snapshot.getField().setCommunityId(-1);
            }
            case MERGE -> {
                undoMerge(snapshot);
            }
        }
    }

    private void undoMerge(CommunitySnapshot snapshot) {
        snapshot.getField().setCommunityId(-1);

        for (Map.Entry<Integer, Community> entry : snapshot.getMergedCommunities().entrySet()) {
            communities.put(entry.getKey(), entry.getValue());

            // Setze Community-IDs der Felder zurück
            for (BoardField field : entry.getValue().getFields()) {
                field.setCommunityId(entry.getKey());
            }
        }
    }

    private void createCommunity(BoardField field, int playerId) {
        Community newCommunity = new Community(currentCommunityId++);

        newCommunity.addField(field);
        newCommunity.addPlayerStone(playerId);

        communities.put(newCommunity.getId(), newCommunity);
        calculateReachabilityMap(newCommunity);

        field.setCommunityId(newCommunity.getId());
    }

    public void expandCommunityWithMove(BoardField field, int playerId) {
        Set<Integer> neighborCommunities = getNeighbouringCommunities(field);

        if (neighborCommunities.isEmpty()) {
            createCommunity(field, playerId);
        } else if (neighborCommunities.size() == 1) {
            int communityId = neighborCommunities.iterator().next();
            Community community = communities.get(communityId);

            if (community != null) {
                community.addField(field);
                community.addPlayerStone(playerId);
                field.setCommunityId(communityId);
            } else {
                logger.warning("Community with id " + communityId + " was not found in neighborCommunities! communities contains " + neighborCommunities.size());
                createCommunity(field, playerId);
            }

        } else {
            mergeCommunities(neighborCommunities, field, playerId);
        }
    }

    public Set<Integer> getNeighbouringCommunities(BoardField field) {
        Set<Integer> communities = new HashSet<>();

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            int communityId = entry.getValue().getCommunityId();

            if (communityId > 0) {
                communities.add(communityId);
            }
        }

        return communities;
    }

    public Community getLargestCommunity(Set<Integer> communityIds) {
        Community largestCommunity = null;
        int maxSize = 0;

        for (int id : communityIds) {
            Community community = communities.get(id);

            if (community == null) continue;

            if (community.getFields().size() > maxSize) {
                maxSize = community.getFields().size();
                largestCommunity = community;
            }
        }

        return largestCommunity;
    }

    private void mergeCommunities(Set<Integer> communityIds, BoardField newField, int playerId) {
        Community largestCommunity = getLargestCommunity(communityIds);

        // Merge alle anderen Communities in die größte
        for (int id : communityIds) {
            if (largestCommunity != null && id != largestCommunity.getId()) {
                Community smallerCommunity = communities.get(id);

                if (smallerCommunity == null) continue;

                // Füge alle Felder hinzu
                for (BoardField field : smallerCommunity.getFields()) {
                    largestCommunity.addField(field);
                    field.setCommunityId(largestCommunity.getId());
                }

                // Merge Spielersteine
                for (int playerIdx = 1; playerIdx <= board.getPlayerCount(); playerIdx++) {
                    int stones = smallerCommunity.getPlayerStones(playerIdx);
                    for (int i = 0; i < stones; i++) {
                        largestCommunity.addPlayerStone(playerIdx);
                    }
                }

                // Entferne kleine Community
                communities.remove(id);
            }
        }

        // Füge neues Feld hinzu
        if (largestCommunity != null) {
            largestCommunity.addField(newField);
            largestCommunity.addPlayerStone(playerId);
            newField.setCommunityId(largestCommunity.getId());

            // Merge Reachability Maps
            mergeReachabilityMaps(largestCommunity, communityIds);
        }
    }

    private void mergeReachabilityMaps(Community targetCommunity, Set<Integer> sourceCommunityIds) {
        boolean[][] mergedReachability = new boolean[board.getHeight()][board.getWidth()];

        for (int id : sourceCommunityIds) {
            Community community = communities.get(id);
            if (community != null && community.getReachabilityMap() != null) {
                boolean[][] reachMap = community.getReachabilityMap();

                for (int row = 0; row < board.getHeight(); row++) {
                    for (int col = 0; col < board.getWidth(); col++) {
                        if (reachMap[row][col]) {
                            mergedReachability[row][col] = true;
                        }
                    }
                }
            }
        }

        targetCommunity.setReachabilityMap(mergedReachability);
    }

    public List<BoardField> enumerateMovesForPlayer(int playerId, long startTime, long timeLimit) throws TimeLimitExceeded {
        List<BoardField> moves = new ArrayList<>();

        for (Community community : communities.values()) {
            if ((System.currentTimeMillis() - startTime) > timeLimit) {
                return moves;
            }

            if (community.getPlayerStones(playerId) > 0 && isCommunityReachable(community)) {
                moves.addAll(enumerateMovesInCommunity(community, playerId, startTime, timeLimit));
            }
        }

        moves.addAll(enumerateSpecialFieldMoves(playerId));

        return moves;
    }

    private List<BoardField> enumerateSpecialFieldMoves(int playerId) throws TimeLimitExceeded {
        List<BoardField> moves = new ArrayList<>();
        Player player = board.getPlayer(playerId);
        List<BoardField> allMoves = moveHandler.getMoves(player, 0, 0);

        // Filtert Moves auf spezielle Felder
        for (BoardField move : allMoves) {
            if (isSpecialField(move)) {
                moves.add(move);
            }
        }

        return moves;
    }

    private boolean isSpecialField(BoardField field) {
        return field.isFieldType(FieldType.BONUS) ||
                field.isFieldType(FieldType.CHOICE) ||
                field.isFieldType(FieldType.INVERSION);
    }

    private CommunityMove findMoveToTarget(BoardField from, BoardField target, int playerId) {
        // Vereinfachte Pfadfindung - könnte mit A* optimiert werden
        for (int direction = 0; direction < 8; direction++) {
            if (canReachTarget(from, target, direction, playerId)) {
                return new CommunityMove(from, target, direction, calculateDistance(from, target));
            }
        }
        return null;
    }


    private boolean canReachTarget(BoardField from, BoardField target, int direction, int playerId) {
        BoardField current = from;

        while (current != null) {
            current = current.getNeighbour(direction);

            if (current == null || current.isFieldType(FieldType.WALL)) {
                return false;
            }

            if (current.equals(target)) {
                return true;
            }

            if (current.getOwnerId() != -1) {
                return false;
            }
        }

        return false;
    }

    private List<BoardField> enumerateMovesInCommunity(Community community, int playerId, long startTime, long timeLimit) {
        List<BoardField> moves = new ArrayList<>();
        Set<BoardField> playerStones = getPlayerStonesInCommunity(community, playerId);

        boolean[][] moveChecked = new boolean[board.getHeight()][board.getWidth()];

        for (BoardField playerStone : playerStones) {
            if ((System.currentTimeMillis() - startTime) > timeLimit) {
                logger.info("Time limit exeeded during enumerateMovesInCommunity!");
                return moves;
            }

            List<BoardField> validMovesFromPosition = moveHandler.getMovesForPosition(playerStone,
                    board.getPlayer(playerId));

            for (BoardField move : validMovesFromPosition) {
                if (!moveChecked[move.getRow()][move.getColumn()]) {
                    /*moves.add(new CommunityMove(playerStone, move, calculateDirection(playerStone, move),
                            calculateDistance(playerStone, move)));*/
                    moves.add(move);
                    moveChecked[move.getRow()][move.getColumn()] = true;
                }
            }
        }
        return moves;
    }

    private int calculateDistance(BoardField from, BoardField to) {
        return Math.abs(from.getRow() - to.getRow()) + Math.abs(from.getColumn() - to.getColumn());
    }

    private int calculateDirection(BoardField from, BoardField to) {
        int dRow = from.getRow() - to.getRow();
        int dCol = from.getColumn() - to.getColumn();

        if (dCol == 0 && dRow >= 1) return 0; // oben
        if (dCol <= -1 && dRow >= 1) return 1; // oben rechts
        if (dCol <= -1 && dRow == 0) return 2; // rechts
        if (dCol <= -1 && dRow <= -1) return 3; // unten rechts
        if (dCol == 0 && dRow <= -1) return 4; // unten
        if (dCol >= 1 && dRow <= -1) return 5; // unten links
        if (dCol >= 1 && dRow == 0) return 6; // links
        if (dCol >= 1 && dRow >= 1) return 7; // oben links

        return -1; // keine gültige Richtung
    }

    private Set<BoardField> getPlayerStonesInCommunity(Community community, int playerId) {
        Set<BoardField> playerStones = new HashSet<>();
        Set<BoardField> allPlayerStones = board.getPositionsOf(playerId);

        for (BoardField field : community.getFields()) {
            if (allPlayerStones.contains(field)) {
                playerStones.add(field);
            }
        }

        return playerStones;
    }

    public boolean isCommunityReachable(Community community) throws TimeLimitExceeded {
        int playersWithStones = 0;
        boolean hasExpansionStones = community.getPlayerStones(9) > 0;

        for (int playerId = 1; playerId <= board.getPlayerCount(); playerId++) {
            if (community.getPlayerStones(playerId) > 0) {
                playersWithStones++;
            }
        }

        if (playersWithStones >= 2) {
            return true;
        }

        if (playersWithStones == 1 && hasExpansionStones) {
            return hasMovesInCommunity(community);
        }

        return false;
    }

    private boolean hasMovesInCommunity(Community community) throws TimeLimitExceeded {
        Set<Integer> playersInCommunity = new HashSet<>();
        for (int playerId = 1; playerId <= board.getPlayerCount(); playerId++) {
            if (community.getPlayerStones(playerId) > 0) {
                playersInCommunity.add(playerId);
            }
        }

        for (int playerId : playersInCommunity) {
            Player player = board.getPlayer(playerId);
            List<BoardField> allMoves = moveHandler.getMoves(player, 0, 0);
            boolean[][] reachMap = community.getReachabilityMap();

            for (BoardField move : allMoves) {
                if (reachMap[move.getRow()][move.getColumn()]) {
                    return true;
                }
            }
        }

        return false;
    }

    public Map<Integer, Community> getCommunities() {
        return communities;
    }

    public void setCurrentCommunityId(int currentCommunityId) {
        this.currentCommunityId = currentCommunityId;
    }

    public int getCurrentCommunityId() {
        return currentCommunityId;
    }

    public Logger getLogger() {
        return logger;
    }

    public Board getBoard() {
        return board;
    }

    public MoveHandler getMoveHandler() {
        return moveHandler;
    }
}
