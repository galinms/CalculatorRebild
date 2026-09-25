package com.yellog.parser.node;

public class NodeConstant extends Node {

    public double constant;

    public NodeConstant(Node parent, double constant) {
        super(parent, null, null);
        this.constant = constant;
    }

    public NodeConstant(Node parent, double constant, int i) {
        super(parent, null, null, i);
        this.constant = constant;
    }

    @Override
    public String toString() {
        return "NodeConstant(" + (parent != null) + "){" +
                "constant=" + constant +
                ", originalPosition=" + originalPosition +
                '}';
    }
}
