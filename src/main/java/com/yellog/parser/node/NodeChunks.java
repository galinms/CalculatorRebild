package com.yellog.parser.node;

import com.yellog.Evaluator;
import com.yellog.Returner;

import java.util.ArrayList;
import java.util.List;

import static com.yellog.Returner.Status.OK;

public class NodeChunks extends Node {

    public List<Chunk> chunks;
    public Chunk globalChunk;

    public NodeChunks(List<Chunk> chunks, Chunk globalChunk) {
        super(null, null);
        this.chunks = new ArrayList<>(chunks);
        this.globalChunk = globalChunk;
    }

    @Override
    public void calculate(List<NodeStorage> params) {

        if (this.rightNode != null) {
            this.result = this.rightNode.result;
            this.rightNode = null;
            this.isChecked = true;
            return;
        }

        if (chunks.isEmpty()) {
            this.rightNode = globalChunk.node;
            return;
        }
        for (NodeChunks.Chunk chunk : chunks) {
            Returner<Boolean> r = Evaluator.isApprove(chunk, 1, params);
            if (r.status != OK) return;
            if (r.value) {
                this.rightNode = chunk.node;
                return;
            }
        }
        if (globalChunk != null) this.rightNode = globalChunk.node;
    }

    @Override
    public String toString(String sp) {
        return "NodeChunks{" +
                "\n" + sp + "chunks=" + chunks +
                ",\n" + sp + "globalChunk=" + globalChunk +
                '}';
    }

    public static class Chunk {

        public List<Dimension> dimensions;
        public Node node;

        public Chunk(List<Dimension> dimensions, Node node) {
            this.dimensions = new ArrayList<>(dimensions);
            this.node = node;
        }

        @Override
        public String toString() {
            return "Chunk{" +
                    "dimensions=" + dimensions +
                    ", node=" + node.toString("") +
                    '}';
        }

    }

    public static class Dimension {

        public Node node;

        public int originalPosition;

        public Front left;
        public Front right;

        public Dimension(Front left, Front right, Node node, int originalPosition) {
            this.left = left;
            this.right = right;
            this.node = node;
            this.originalPosition = originalPosition;
        }

        @Override
        public String toString() {
            return "Dimension{" +
                    "node=" + node.toString("") +
                    ", left=" + left +
                    ", right=" + right +
                    '}';
        }
    }

    public static class DimensionAO extends Dimension {

        public AO ao;

        public DimensionAO(AO ao, int originalPosition) {
            super(null, null, null, originalPosition);
            this.ao = ao;
        }

        @Override
        public String toString() {
            return "DimensionAO{" + ao + '}';
        }

    }

    public enum AO {
        AND, OR
    }

    public static class NodeChunkLM extends Dimension {

        public List<Node> nodes;

        public NodeChunkLM(List<Node> nodes, int originalPosition) {
            super(null, null, null, originalPosition);
            this.nodes = new ArrayList<>(nodes);
        }

        @Override
        public String toString() {
            return "NodeChunkLM{" +
                    "nodes=" + Node.listToString(nodes) +
                    '}';
        }
    }

    public static class Front {

        public Node node;
        public boolean isStrict;

        public Front(Node node, boolean isStrict) {
            this.node = node;
            this.isStrict = isStrict;
        }

        @Override
        public String toString() {
            return "Front{" +
                    "node=" + node.toString("") +
                    ", isStrict=" + isStrict +
                    '}';
        }
    }

}
