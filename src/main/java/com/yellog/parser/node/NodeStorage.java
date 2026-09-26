package com.yellog.parser.node;

public class NodeStorage extends Node {

    public NodeStorage(Node name, Node rightNode) {
        super(name, rightNode);
    }

    public NodeStorage(Node name, Node rightNode, int i) {
        super(name, rightNode, i);
    }

    @Override
    public String toString(String sp) {
        return "NodeStorage{" +
                "\n" + sp + "name='" + leftNode.toString(sp + " ") + '\'' +
                ",\n" + sp + "rightNode=" + rightNode +
                '}';
    }
}
