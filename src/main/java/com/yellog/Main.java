package com.yellog;

import com.yellog.lexer.Lexer;
import com.yellog.parser.Parser;
import com.yellog.parser.node.Node;
import com.yellog.parser.node.NodeStorage;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
//        Parser p = new Parser(new Lexer("f(2, 7); f(x, y) = [x+y: 1,9]&[x^2<=16] x^y, x*2"));
        Parser p = new Parser(new Lexer("f(2); f(x) = [x > 1] f(x-1)+x, 1"));
        p.parse();
//        System.out.println(Node.listToString(p.params));
//
//        long time = System.nanoTime();
//        for (int i = 0; i < 1; i++) ev(p);
//        double t2 = ((System.nanoTime() - time)/1d/1000000);
//        time = System.nanoTime();
//        for (int i = 0; i < 1; i++) Evaluator.evaluate(p);
//        double t1 = ((System.nanoTime() - time)/1d/1000000);
//
//        System.out.println(t1 + " | " + t2 + " | " + t1/t2);


        System.out.println(ev(p));

//        Utils.printList(p.params);
//        System.out.println(Returner.generateOriginalNode(p.parse()));
//        System.out.println(Returner.generateOriginalNode(p.params.get(4)));
//        System.out.println(Evaluator.evaluate(p));
        //Logger.print();
    }

    public static double ev(Parser parser) {
        return ev(parser.node, parser.params);
    }

    public static double ev(Node node, List<NodeStorage> params) {
        while (true) {

            if (isChecked(node.leftNode)) {
                node.leftNode.setParent(node);
                node = node.leftNode;
                continue;
            }
            if (isChecked(node.rightNode)) {
                node.rightNode.setParent(node);
                node = node.rightNode;
                continue;
            }

            node.calculate(params);

            if (!node.isChecked) continue;

            if (node.getParent() != null) {
                node.removeParent();
                node = node.getParent();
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
