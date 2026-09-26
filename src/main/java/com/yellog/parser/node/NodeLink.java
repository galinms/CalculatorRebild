package com.yellog.parser.node;

import com.yellog.Main;

import java.util.List;

public class NodeLink extends Node {

    public NodeLink(NodeString name, int i) {
        super(name, null, i);
    }

    @Override
    public void calculate(List<NodeStorage> params) {
        for (NodeStorage ns : params) if (!(ns instanceof NodeStorageFunction) && ns.leftNode.equals(leftNode)) {
            result = Main.ev(ns.rightNode, params);
            return;
        }
    }

    @Override
    public String toString(String sp) {
        return "NodeLink{'" + ((NodeString) leftNode).value + "'}";
    }
}
