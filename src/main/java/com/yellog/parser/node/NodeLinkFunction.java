package com.yellog.parser.node;

import java.util.ArrayList;
import java.util.List;

public class NodeLinkFunction extends NodeLink {

    public List<Node> params;

    public NodeLinkFunction(Node parent, NodeString name, List<Node> params, int i) {
        super(parent, name, i);
        this.params = new ArrayList<>(params);
    }

    @Override
    public String toString() {
        return "NodeLinkFunction{" +
                "name='" + leftNode + '\'' +
                ", params=" + params +
                ", originalPosition=" + originalPosition +
                '}';
    }
}
