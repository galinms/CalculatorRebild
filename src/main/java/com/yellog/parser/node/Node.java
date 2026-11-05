package com.yellog.parser.node;

import java.util.List;

public class Node {

    private Node parent = null;

    public Node leftNode;
    public Node rightNode;

    public int originalPosition = 0;

    public double result = 0;
    public boolean isChecked = false;

    public Node(Node leftNode, Node rightNode) {
        this.leftNode = leftNode;
        this.rightNode = rightNode;

        assignParent(leftNode);
        assignParent(rightNode);

    }

    public Node(Node leftNode, Node rightNode, int originalPosition) {
        this(leftNode, rightNode);
        this.originalPosition = originalPosition;
    }

    public void calculate(List<NodeStorage> params) {

    }

    public Node getParent() {
        return parent;
    }

    public void setParent(Node parent) {
        this.parent = parent;
    }

    public void removeParent() {}

    protected final void assignParent(Node node) {
        if (node != null) node.parent = this;
    }

    protected final void assignParent(List<? extends Node> nodes) {
        if (nodes != null) for (Node n : nodes) assignParent(n);
    }

    public String toString(String sp) {
        return"Node{\n" +
                sp + "leftNode=" + (leftNode == null ? "null" : leftNode.toString(sp+ " ")) +
                ",\n" + sp + "rightNode=" + (rightNode == null ? "null" : rightNode.toString(sp + " ")) +
                '\n' + sp + "}";
    }

    public static String listToString(List<? extends Node> list) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');

        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i).toString(""));

            if (i < list.size() - 1) sb.append(',');
        }

        sb.append(']');
        return sb.toString();
    }

}
