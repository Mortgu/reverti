package de.oth.player;

import de.oth.map.Node;
import java.util.ArrayList;

public class Player {

    private final int id;
    private final ArrayList<Node> nodes;

    public Player(int id) {
        this.id = id;
        this.nodes = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public ArrayList<Node> getNodes() {
        return nodes;
    }
}
