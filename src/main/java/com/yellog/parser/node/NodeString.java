package com.yellog.parser.node;

public class NodeString extends Node {

    public String value;

    public NodeString(String value, int originalPosition) {
        super(null, null, originalPosition);
        this.value = value;
        isChecked = true;
    }

    public NodeString(String value) {
        this(value, 0);
    }

    @Override
    public String toString(String sp) {
        return "NodeString{'" + value + '\'' + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof NodeString ns)) return false;
        return this.value.equals(ns.value);
    }
}
