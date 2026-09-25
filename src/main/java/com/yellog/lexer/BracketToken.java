package com.yellog.lexer;

import java.util.ArrayList;
import java.util.List;

public class BracketToken extends Token {

    public final List<Token> tokens;

    public BracketToken(List<Token> tokens) {
        super(TokenType.BRACKETS);
        this.tokens = new ArrayList<>(tokens);
    }

    @Override
    public String toString() {
        return "BracketToken{" +
                "tokens=" + tokens +
                '}';
    }
}
