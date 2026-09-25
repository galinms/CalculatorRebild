package com.yellog.parser.node;

import java.util.ArrayList;
import java.util.List;

public class NodeChunks extends Node {

    public List<Chunk> chunks;
    public Chunk globalChunk;

    public NodeChunks(List<Chunk> chunks, Chunk globalChunk) {
        super(null, null);
        this.chunks = new ArrayList<>(chunks);
        this.globalChunk = globalChunk;
    }

    public NodeChunks(List<Chunk> chunks, Chunk globalChunk, int i) {
        super(null, null, i);
        this.chunks = new ArrayList<>(chunks);
        this.globalChunk = globalChunk;
    }

    @Override
    public String toString() {
        return "NodeChunks{" +
                "chunks=" + chunks +
                ", globalChunk=" + globalChunk +
                ", originalPosition=" + originalPosition +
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
                    ", node=" + node +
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
                    "node=" + node +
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
                    "nodes=" + nodes +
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
                    "node=" + node +
                    ", isStrict=" + isStrict +
                    '}';
        }
    }

}
