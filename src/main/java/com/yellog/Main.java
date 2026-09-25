package com.yellog;

import com.yellog.lexer.Lexer;
import com.yellog.parser.Parser;
import com.yellog.parser.node.Node;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
//        Parser p = new Parser(new Lexer("f(2 + 5); f(x, y) = [x+y: 1,9]&[x^2<=16] x^y, x*2"));
        Parser p = new Parser(new Lexer("1 + 2*3"));
        Node node = p.parse();

        System.out.println(node);

//        Utils.printList(p.params);
//        System.out.println(Returner.generateOriginalNode(p.parse()));
//        System.out.println(Returner.generateOriginalNode(p.params.get(4)));
//        System.out.println(Evaluator.evaluate(p));
        //Logger.print();
    }

    public static void main2(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String s;
        while (!(s = scanner.next()).equals("exit")) {
            //Parser p = new Parser(new Lexer("acos(cos(3.3));y(x)=g(x)^2 - 10*g(x) + 25, g(h) = h*2").tokenize());
            System.out.println(Evaluator.evaluate(new Parser(new Lexer(s))));
        }
    }

}
