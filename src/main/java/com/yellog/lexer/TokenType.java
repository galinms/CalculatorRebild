package com.yellog.lexer;

public enum TokenType {

    PLUS('+', 2),
    MINUS('-', 2),

    MULTIPLY('*', 1),
    DIVIDE('/', 1),
    PERCENT('%', 1),

    POW('^', 0),
    QUOTE('\'', 0),

    LEFT_BRACKET('('),
    RIGHT_BRACKET(')'),

    LEFT_BRACKET_Q('['),
    RIGHT_BRACKET_Q(']'),

    LEFT_BRACKET_F('{'),
    RIGHT_BRACKET_F('}'),

    LESS('<'),
    MORE('>'),

    EQUALS('='),

    AND('&'),
    OR('|'),

    COMMA(','),
    COLON(':'),
    SEMICOLON(';'),

    NUMBER,
    STRING,

    BRACKETS;

    public final char value;
    public final int queue;

    TokenType(char value, int queue) {
        this.value = value;
        this.queue = queue;
    }

    TokenType(char value) {
        this(value, -1);
    }

    TokenType() {
        this('|');
    }
}
