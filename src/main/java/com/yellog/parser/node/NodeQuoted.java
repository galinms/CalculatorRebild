package com.yellog.parser.node;

public class NodeQuoted extends Node {

    public NodeLink param;
    public Node inc;

    public NodeQuoted(Node parent, Node leftNode, Node rightNode, int i, NodeLink param, Node inc) {
        super(parent, leftNode, rightNode, i);
        this.param = param;
        this.inc = inc;
    }

    @Override
    public String toString() {
        return "NodeQuoted{" +
                "leftNode=" + leftNode +
                ", inc=" + inc +
                ", param=" + param +
                '}';
    }
}
