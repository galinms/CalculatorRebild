package com.yellog.parser.node;

import java.util.List;

public class NodeConstant extends Node {

    public double constant;

    public NodeConstant(double constant) {
        super(null, null);
        this.constant = constant;
    }

    public NodeConstant(double constant, int i) {
        super(null, null, i);
        this.constant = constant;
    }

    @Override
    public void calculate(List<NodeStorage> params) {
        this.result = constant;
        isChecked = true;
    }

    @Override
    public String toString(String sp) {
        return "NodeConstant(" + (getParent() != null) + ") {" + constant + '}';
    }
}
