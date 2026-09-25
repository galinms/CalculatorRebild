package com.yellog.parser.node;

public class NodeStorage extends Node {

    public NodeStorage(Node parent, Node name, Node rightNode) {
        super(parent, name, rightNode);
    }

    public NodeStorage(Node parent, Node name, Node rightNode, int i) {
        super(parent, name, rightNode, i);
    }

    @Override
    public String toString() {
        return "NodeStorage{" +
                "name='" + leftNode + '\'' +
                ", rightNode=" + rightNode +
                ", originalPosition=" + originalPosition +
                '}';
    }
}
