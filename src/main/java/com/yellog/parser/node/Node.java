package com.yellog.parser.node;

public class Node {

    public Node parent;

    public Node leftNode;
    public Node rightNode;

    public int originalPosition = 0;

    public Node(Node leftNode, Node rightNode) {
        this.parent = null;
        this.leftNode = leftNode;
        this.rightNode = rightNode;
    }

    public Node(Node leftNode, Node rightNode, int originalPosition) {
        this.parent = null;
        this.leftNode = leftNode;
        this.rightNode = rightNode;
        this.originalPosition = originalPosition;
    }

    public Node(Node parent, Node leftNode, Node rightNode) {
        this.parent = parent;
        this.leftNode = leftNode;
        this.rightNode = rightNode;
    }

    public Node(Node parent, Node leftNode, Node rightNode, int originalPosition) {
        this.parent = parent;
        this.leftNode = leftNode;
        this.rightNode = rightNode;
        this.originalPosition = originalPosition;
    }

    @Override
    public String toString() {
        return "Node{" +
                "leftNode=" + leftNode +
                ", rightNode=" + rightNode +
                ", originalPosition=" + originalPosition +
                '}';
    }
}
