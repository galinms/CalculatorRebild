package com.yellog.parser.node;

import com.yellog.lexer.Token;
import com.yellog.lexer.TokenType;

import java.util.List;

public class NodeSimpleFunction extends Node {

    public FunctionType type;

    public NodeSimpleFunction(Node left, Node right, Token token, int i) {
        this(left, right, FunctionType.getType(token.type), i);
    }

    public NodeSimpleFunction(Node left, Node right, FunctionType type, int i) {
        super(left, right, i);
        this.type = type;
    }

    @Override
    public void calculate(List<NodeStorage> params) {
        result = switch (type) {
            case PLUS -> leftNode.result + rightNode.result;
            case MINUS -> leftNode.result - rightNode.result;
            case MULTIPLY -> leftNode.result * rightNode.result;
            case DIVIDE -> leftNode.result / rightNode.result;
            case PERCENT -> leftNode.result % rightNode.result;
            case POW -> Math.pow(leftNode.result, rightNode.result);
            case QUOTE -> 0;
        };
        isChecked = true;
    }

    @Override
    public String toString(String sp) {
        return "NodeSimpleFunction(" + (getParent() != null) + ") {" +
                "\n" + sp + "type = " + type +
                ",\n" + sp + "leftNode = " + leftNode.toString(sp + " ") +
                ",\n" + sp + "rightNode = " + rightNode.toString(sp + " ") +
                "\n" + sp + "}";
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
