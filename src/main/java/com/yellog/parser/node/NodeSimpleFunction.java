package com.yellog.parser.node;

import com.yellog.lexer.Token;
import com.yellog.lexer.TokenType;

public class NodeSimpleFunction extends Node {

    public FunctionType type;

    public NodeSimpleFunction(Node parent, Node left, Node right, Token token, int i) {
        this(parent, left, right, FunctionType.getType(token.type), i);
    }

    public NodeSimpleFunction(Node parent, Node left, Node right, FunctionType type, int i) {
        super(parent, left, right, i);
        this.type = type;
    }

    @Override
    public String toString() {
        return "NodeSimpleFunction(" + (parent != null) + "){" +
                "type=" + type +
                ", leftNode=" + leftNode +
                ", rightNode=" + rightNode +
                ", originalPosition=" + originalPosition +
                '}';
    }

    public enum FunctionType {
        PLUS('+'), MINUS('-'), MULTIPLY('*'), DIVIDE('/'), PERCENT('%'), POW('^'), QUOTE('\'');

        public final char value;

        FunctionType(char ch) {
            this.value = ch;
        }

        static FunctionType getType(TokenType type) {
            return switch (type) {
                case MINUS -> MINUS;
                case MULTIPLY -> MULTIPLY;
                case DIVIDE -> DIVIDE;
                case PERCENT -> PERCENT;
                case POW -> POW;
                case QUOTE -> QUOTE;
                default -> PLUS;
            };
        }

    }

}
