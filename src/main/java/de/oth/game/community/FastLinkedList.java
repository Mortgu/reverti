package de.oth.game.community;

import de.oth.board.BoardField;

import java.util.HashSet;
import java.util.Set;

public class FastLinkedList {

    private Node first;
    private Node last;
    private int size;

    public FastLinkedList() {
        this.first = null;
        this.last = null;
        this.size = 0;
    }

    /**
     * Shallow copy constructor - teilt sich first/last pointer
     */
    public FastLinkedList(FastLinkedList other) {
        this.first = other.first;
        this.last = other.last;
        this.size = other.size;
    }

    public void addFirst(BoardField field) {
        Node newNode = new Node(field);

        if (first == null) {
            first = last = newNode;
        } else {
            newNode.next = first;
            first = newNode;
        }

        size++;
    }

    public boolean remove(BoardField field) {
        Node prev = null;
        Node current = first;
        while (current != null) {
            if (current.field.equals(field)) {
                if (prev == null) {
                    first = current.next;
                } else {
                    prev.next = current.next;
                }
                if (current == last) {
                    last = prev;
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    public Set<BoardField> toSet() {
        Set<BoardField> result = new HashSet<>();
        Node current = first;

        while (current != null) {
            result.add(current.field);
            current = current.next;
        }

        return result;
    }

    public int size() {
        return size;
    }

    private static class Node {
        BoardField field;
        Node next;

        Node(BoardField field) {
            this.field = field;
            this.next = null;
        }
    }

}
