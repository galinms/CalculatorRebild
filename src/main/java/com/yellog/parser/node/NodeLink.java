package com.yellog.parser.node;

import java.util.List;

public class NodeLink extends Node {

    public NodeLink(NodeString name, int i) {
        super(name, null, i);
    }

    @Override
    public void calculate(List<NodeStorage> params) {
        if (this.rightNode != null) {
            this.result = rightNode.result;
            this.rightNode = null;
            isChecked = true;
            return;
        }
        for (NodeStorage ns : params) if (!(ns instanceof NodeStorageFunction) && ns.leftNode.equals(leftNode)) {
            this.rightNode = ns.rightNode;
            return;
        }
    }

    @Override
    public String toString(String sp) {
        return "NodeLink{'" + ((NodeString) leftNode).value + "'}";
    }
}
