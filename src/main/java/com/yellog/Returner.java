package com.yellog;

import com.yellog.parser.node.*;

import java.util.ArrayList;
import java.util.List;

public class Returner<T> {

    public T value;
    public Status status;
    public String error;

    public Returner(Status status, String error) {
        this.status = status;
        this.error = error;
    }

    public Returner(T value) {
        this.value = value;
        this.status = Status.OK;
    }

    public Returner(Returner r) {
        this.status = r.status;
        this.error = r.error;
    }

    public static String generateOriginalNode(Node node) {
        StringBuilder sb = new StringBuilder();
        if (node instanceof NodeConstant nc) sb.append(nc.constant);
        else if (node instanceof NodeLinkFunction nlf && nlf.leftNode instanceof NodeString name) {
            sb.append(name.value).append('(');
            if (!nlf.params.isEmpty()) {
                int last = nlf.params.get(0).originalPosition;
                appendNode(sb, nlf.params.get(0), last);
                for (int i = 1; i < nlf.params.size(); i++) {
                    sb.append(',');
                    appendNode(sb, nlf.params.get(i), last+1);
                    last = nlf.params.get(i).originalPosition;
                }
            }
            sb.append(')');
        }
        else if (node instanceof NodeLink nl && nl.leftNode instanceof NodeString name) sb.append(name.value);
        else if (node instanceof NodeSimpleFunction nsf) {
            appendNode(sb, nsf.leftNode);
            sb.append(" ".repeat(nsf.originalPosition - nsf.leftNode.originalPosition - 1));
            sb.append(nsf.type.value);
            appendNode(sb, nsf.rightNode, nsf.originalPosition);
        }
        else if (node instanceof NodeStorageFunction nsf && nsf.leftNode instanceof NodeString name) {
            System.out.println(node);
            sb.append(name.value).append('(');
            int last = name.originalPosition + name.value.length() + 1;
            if (!nsf.params.isEmpty()) {
                last = nsf.params.get(0).originalPosition;
                appendNode(sb, nsf.params.get(0), last);
                for (int i = 1; i < nsf.params.size(); i++) {
                    sb.append(',');
                    appendNode(sb, nsf.params.get(i), last+1);
                    last = nsf.params.get(i).originalPosition;
                }
            }
            last++;
            sb.append(')');
            sb.append(" ".repeat(nsf.originalPosition - last - 1));
            sb.append('=');
            appendNode(sb, nsf.right, nsf.originalPosition);
        }
        else if (node instanceof NodeStorage ns) {
            appendNode(sb, ns.leftNode);
            sb.append(" ".repeat(ns.originalPosition - ns.leftNode.originalPosition - 1));
            sb.append('=');
            appendNode(sb, ns.rightNode, ns.originalPosition + 1);
        }
        else if (node instanceof NodeString ns) sb.append(ns.value);
        else a: if (node instanceof NodeChunks nc) {
            List<NodeChunks.Chunk> chunks = new ArrayList<>(nc.chunks);
            if (nc.globalChunk != null) {
                if (chunks.isEmpty()) {
                    chunks.add(nc.globalChunk);
                    break a;
                }
                for (int i = 0; i < chunks.size(); i++) if (nc.globalChunk.node.originalPosition > chunks.get(i).node.originalPosition) {
                    chunks.add(i + 1, nc.globalChunk);
                    break;
                }
            }
            if (chunks.isEmpty()) break a;
            int last;
            for (NodeChunks.Chunk chunk : chunks) {

            }
        }
        return sb.toString();
    }

    private static void appendNode(StringBuilder sb, Node node) {
        appendNode(sb, node, node.originalPosition);
    }

    private static void appendNode(StringBuilder sb, Node node, int last) {
        sb.append(" ".repeat(Math.max(0, node.originalPosition - last - 1)));
        sb.append(generateOriginalNode(node));
    }

    @Override
    public String toString() {
        if (status == Status.OK) return String.valueOf(value);
        return "Returner{" +
                "status=" + status +
                ", error='" + error + '\'' +
                '}';
    }

    public enum Status {

        OK, LEXER, PARSER, EVALUATOR

    }

}
