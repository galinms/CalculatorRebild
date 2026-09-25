package com.yellog.lexer;

import com.yellog.Logger;

import java.util.ArrayList;
import java.util.List;

public class Lexer {

    public final String string;
    private final int size;
    public final List<Token> tokens = new ArrayList<>();

    private int point = 0;

    public Lexer(String string) {
        this.string = string;
        this.size = string.length();
    }

    public List<Token> tokenize() {
        Logger.lexer.tokenize.count++;

        while (checkPoint()) {
            char ch = getChar();

            if (ch != ' ') tokens.add(getToken(ch));

            nextPoint();

        }

        return tokens;
    }

    private Token getToken(char ch) {
        Logger.lexer.getToken.count++;
        return switch (ch) {
            case '+' -> new Token(TokenType.PLUS, point);
            case '-' -> new Token(TokenType.MINUS, point);
            case '*' -> new Token(TokenType.MULTIPLY, point);
            case '/' -> new Token(TokenType.DIVIDE, point);
            case '%' -> new Token(TokenType.PERCENT, point);
            case '^' -> new Token(TokenType.POW, point);
            case '\'' -> new Token(TokenType.QUOTE, point);
            case '=' -> new Token(TokenType.EQUALS, point);
            case '<' -> new Token(TokenType.LESS, point);
            case '>' -> new Token(TokenType.MORE, point);
            case '(' -> new Token(TokenType.LEFT_BRACKET, point);
            case ')' -> new Token(TokenType.RIGHT_BRACKET, point);
            case '[' -> new Token(TokenType.LEFT_BRACKET_Q, point);
            case ']' -> new Token(TokenType.RIGHT_BRACKET_Q, point);
            case '{' -> new Token(TokenType.LEFT_BRACKET_F, point);
            case '}' -> new Token(TokenType.RIGHT_BRACKET_F, point);
            case '&' -> new Token(TokenType.AND, point);
            case '|' -> new Token(TokenType.OR, point);
            case ',' -> new Token(TokenType.COMMA, point);
            case ';' -> new Token(TokenType.SEMICOLON, point);
            case ':' -> new Token(TokenType.COLON, point);

            case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' -> {

                StringBuilder sb = new StringBuilder();

                while (checkPoint()) {
                    char c = getChar();
                    if (c != '0' && c != '1' && c != '2' && c != '3' && c != '4' && c != '5' && c != '6' && c != '7' && c != '8' && c != '9' && c != '.') {
                        returnPoint();
                        break;
                    }
                    sb.append(c);
                    nextPoint();
                }

                yield new Token(TokenType.NUMBER, sb.toString(), point);

            }

            default -> {

                StringBuilder sb = new StringBuilder();

                while (checkPoint()) {
                    char c = getChar();
                    if (c == '+' || c == '-' || c == '*' || c == '/' || c == '%' || c == '^' || c == '\'' || c == '=' || c == '<' || c == '>' || c == '(' || c == ')' || c == '{' || c == '}' || c == '[' || c == ']' || c == '&' || c == '|' || c == ',' || c == ';' || c == ':' || c == ' ') {
                        returnPoint();
                        break;
                    }
                    sb.append(c);
                    nextPoint();
                }

                yield new Token(TokenType.STRING, sb.toString(), point);

            }
        };
    }

    private void returnPoint() {
        Logger.lexer.returnPoint.count++;
        if (point > 0) point--;
    }

    private void nextPoint() {
        Logger.lexer.nextPoint.count++;
        point++;
    }

    private boolean checkPoint() {
        Logger.lexer.checkPoint.count++;
        return point < size;
    }

    private char getChar() {
        Logger.lexer.getChar.count++;
        return string.charAt(point);
    }

}
