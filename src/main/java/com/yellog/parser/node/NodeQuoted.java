package com.yellog.parser.node;

public class NodeQuoted extends Node {

    public NodeLink param;
    public Node inc;

    public NodeQuoted(Node leftNode, Node rightNode, int i, NodeLink param, Node inc) {
        super(leftNode, rightNode, i);
        this.param = param;
        this.inc = inc;

        assignParent(param);
        assignParent(inc);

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
