package de.oth.board;

import de.oth.map.Node;

import java.util.Set;

public class Path {

    private Set<Node> nodes;
    private Node destination;

    public Path(Set<Node> nodes, Node destination) {
        this.nodes = nodes;
        this.destination = destination;
    }

    @Override
    public String toString() {
        return "Path{" +
                "nodes=" + nodes +
                ", destination=" + destination +
                '}';
    }

    public Set<Node> getNodes() {
        return nodes;
    }

    public void setNodes(Set<Node> nodes) {
        this.nodes = nodes;
    }

    public Node getDestination() {
        return destination;
    }

    public void setDestination(Node destination) {
        this.destination = destination;
    }
}
