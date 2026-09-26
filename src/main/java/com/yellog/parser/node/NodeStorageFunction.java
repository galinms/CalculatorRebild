package com.yellog.parser.node;

import java.util.ArrayList;
import java.util.List;

public class NodeStorageFunction extends NodeStorage {

    public final List<NodeLink> params;

    public NodeChunks right;

    public NodeStorageFunction(NodeString name, NodeChunks rightNode, List<NodeLink> params, int i) {
        super(name, null, i);
        this.params = new ArrayList<>(params);
        this.right = rightNode;

        assignParent(right);
        assignParent(this.params);

    }

    @Override
    public String toString(String sp) {
        return "NodeStorageFunction{" +
                "\n" + sp + "name='" + leftNode.toString(sp + " ") + '\'' +
                ",\n" + sp + "right=" + right.toString(sp + " ") +
                ",\n" + sp + "params=" + listToString(params) +
                '}';
    }
}
