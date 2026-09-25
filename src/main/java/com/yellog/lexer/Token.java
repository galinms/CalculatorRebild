package com.yellog.lexer;

public class Token {

    public final TokenType type;
    public final String text;

    public int originalPosition;

    public Token(TokenType type, String text) {
        this.type = type;
        this.text = text;
    }

    public Token(TokenType type) {
        this(type, String.valueOf(type.value));
    }

    public Token(TokenType type, String text, int originalPosition) {
        this(type, text);
        this.originalPosition = originalPosition;
    }

    public Token(TokenType type, int originalPosition) {
        this(type, String.valueOf(type.value));
        this.originalPosition = originalPosition;
    }

    @Override
    public String toString() {
        return "Token{" +
                "type=" + type +
                ", text='" + text + '\'' +
                '}';
    }

}
