package com.yellog.lexer;

import java.util.List;

public class BracketQToken extends BracketToken {

    public Token left;
    public Token right;

    public BracketQToken(List<Token> tokens, Token left, Token right) {
        super(tokens);
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() {
        return "BracketQToken{" +
                "left=" + left +
                ", right=" + right +
                ", tokens=" + tokens +
                '}';
    }
}
