package com.yellog.parser.node;

import java.util.ArrayList;
import java.util.List;

public class NodeStorageFunction extends NodeStorage {

    public final List<NodeLink> params;

    public NodeChunks right;

    public NodeStorageFunction(Node parent, NodeString name, NodeChunks rightNode, List<NodeLink> params, int i) {
        super(parent, name, null, i);
        this.params = new ArrayList<>(params);
        this.right = rightNode;
    }

    @Override
    public String toString() {
        return "NodeStorageFunction{" +
                "name='" + leftNode + '\'' +
                ", right=" + right +
                ", params=" + params +
                ", originalPosition=" + originalPosition +
                '}';
    }
}
