package com.yellog.parser.node;

public class NodeLink extends Node {

    public NodeLink(Node parent, NodeString name, int i) {
        super(parent, name, null, i);
    }

    @Override
    public String toString() {
        return "NodeLink{" +
                "name='" + leftNode + '\'' +
                ", originalPosition=" + originalPosition +
                '}';
    }
}
