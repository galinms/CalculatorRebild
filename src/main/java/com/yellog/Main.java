package com.yellog;

import com.yellog.lexer.Lexer;
import com.yellog.parser.Parser;
import com.yellog.parser.node.Node;
import com.yellog.parser.node.NodeStorage;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
//        Parser p = new Parser(new Lexer("f(2 + 5); f(x, y) = [x+y: 1,9]&[x^2<=16] x^y, x*2"));
        Parser p = new Parser(new Lexer("f(f); f = 10; f(x) = x^2; f(x) = x^3"));
        p.parse();
//        System.out.println(Node.listToString(p.params));

//        System.out.println(ev(p.parse(), p.params));

//        Utils.printList(p.params);
//        System.out.println(Returner.generateOriginalNode(p.parse()));
//        System.out.println(Returner.generateOriginalNode(p.params.get(4)));
        System.out.println(Evaluator.evaluate(p));
        //Logger.print();
    }

    public static double ev(Parser parser) {
        return ev(parser.node, parser.params);
    }

    public static double ev(Node node, List<NodeStorage> params) {
        while (true) {

            if (isChecked(node.leftNode)) {
                node = node.leftNode;
                continue;
            }
            if (isChecked(node.rightNode)) {
                node = node.rightNode;
                continue;
            }

            node.calculate(params);

            if (node.parent != null) {
                node.isChecked = true;
                node = node.parent;
                continue;
            }

            break;

        }

        return node.result;

    }

    private static boolean isChecked(Node node) {
        return node != null && !node.isChecked;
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
