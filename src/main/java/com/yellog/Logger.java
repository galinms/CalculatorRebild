package com.yellog;

public class Logger {

    public enum lexer {
        tokenize, getToken, returnPoint, nextPoint, checkPoint, getChar;
        public int count = 0;
    }
    public enum parser {
        parse, checkParams, addParam, getLinks, parseByQueue, get1Node, get2Node, getNodes, getNumberNode, checkBrackets;
        public int count = 0;
    }
    public enum evaluator {
        evaluate, evalLink, addParam, evalSimple, evalComplex;
        public int count = 0;
    }

    public static long lexerTime = 0;
    public static long parserTime = 0;
    public static long evaluatorTime = 0;
    public static long totalTime = 0;

    public static void print() {
        System.out.println();
        System.out.println("Lexer(" + lexerTime + "): ");
        for (lexer l : lexer.values()) System.out.println(l.name() + ": " + l.count);
        System.out.println();
        System.out.println("Parser(" + parserTime + "): ");
        for (parser l : parser.values()) System.out.println(l.name() + ": " + l.count);
        System.out.println();
        System.out.println("Evaluator(" + evaluatorTime + "): ");
        for (evaluator l : evaluator.values()) System.out.println(l.name() + ": " + l.count);
        System.out.println();
        System.out.println(totalTime);
    }

}
