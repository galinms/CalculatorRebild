package com.yellog.parser.node;

public class NodeString extends Node {

    public String value;

    public NodeString(Node parent, String value, int originalPosition) {
        super(parent, null, null, originalPosition);
        this.value = value;
    }

    public NodeString(Node parent, String value) {
        this(parent, value, 0);
    }

    @Override
    public String toString() {
        return "NodeString{'" + value + '\'' + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof NodeString ns)) return false;
        return this.value.equals(ns.value);
    }
}
