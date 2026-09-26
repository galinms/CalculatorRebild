package com.yellog;

import com.yellog.lexer.Lexer;
import com.yellog.parser.Parser;
import com.yellog.parser.node.Node;
import com.yellog.parser.node.NodeChunks;
import com.yellog.parser.node.NodeConstant;
import com.yellog.parser.node.NodeLM;
import com.yellog.parser.node.NodeLink;
import com.yellog.parser.node.NodeLinkFunction;
import com.yellog.parser.node.NodeQuoted;
import com.yellog.parser.node.NodeSimpleFunction;
import com.yellog.parser.node.NodeStorage;
import com.yellog.parser.node.NodeStorageFunction;
import com.yellog.parser.node.NodeString;

import java.util.ArrayList;
import java.util.List;

import static com.yellog.Returner.Status.EVALUATOR;
import static com.yellog.Returner.Status.OK;

public class Evaluator {

    public static Returner<Double> evaluate(String string) {
        Logger.evaluator.evaluate.count++;
        Logger.totalTime = System.currentTimeMillis();
        Logger.lexerTime = System.currentTimeMillis();
        Lexer lexer = new Lexer(string);
        lexer.tokenize();
        Logger.lexerTime = System.currentTimeMillis() - Logger.lexerTime;

        Logger.parserTime = System.currentTimeMillis();
        Parser parser = new Parser(lexer);
        parser.parse();
        Logger.parserTime = System.currentTimeMillis() - Logger.parserTime;

        Logger.evaluatorTime = System.currentTimeMillis();
        Returner<Double> d = evaluate(parser);
        Logger.evaluatorTime = System.currentTimeMillis() - Logger.evaluatorTime;
        Logger.totalTime = System.currentTimeMillis() - Logger.totalTime;
        return d;
    }

    public static Returner<Double> evaluate(Parser parser) {
        if (parser.node == null) return evaluate(parser.parse(), parser.params);
        return evaluate(parser.node, parser.params);
    }

    public static Returner<Double> evaluate(Node node, List<NodeStorage> params) {
        if (node instanceof NodeConstant ncd) return new Returner<>(ncd.constant);
        if (node instanceof NodeLink nl) return evalLink(nl, params);

        if (node instanceof NodeSimpleFunction nsf) return evalSimple(nsf, params);
        if (node instanceof NodeQuoted nq) return evalQuoted(nq, params);
        return new Returner<>(Returner.Status.EVALUATOR, node + ": Unknown node");
    }

    public static Returner<Double> evaluate(Node node) {
        return evaluate(node, new ArrayList<>());
    }

    private static Returner<Double> evalQuoted(NodeQuoted nq, List<NodeStorage> params) {
        Returner<Double> rParam = evaluate(nq.param, params);
        Returner<Double> rInc = evaluate(nq.inc, params);

        if (rParam.status != OK) return rParam;
        if (rInc.status != OK) return rInc;

        double param = rParam.value;
        double inc = rInc.value;

        List<NodeStorage> pars = new ArrayList<>(params);

        addParam(pars, new NodeStorage(nq.param.leftNode, new NodeConstant(param + inc)));

        Returner<Double> rp = evaluate(nq.leftNode, params);
        Returner<Double> rpi = evaluate(nq.leftNode, pars);

        if (rp.status != OK) return rp;
        if (rpi.status != OK) return rpi;

        return new Returner<>((rpi.value - rp.value) / inc);
    }

    private static Returner<Double> evalChunks(NodeChunks node, double par, List<NodeStorage> params) {
        if (node.chunks.isEmpty()) return evaluate(node.globalChunk.node, params);
        for (NodeChunks.Chunk chunk : node.chunks) {
            Returner<Boolean> r = isApprove(chunk, par, params);
            if (r.status != OK) return new Returner<>(r);
            if (r.value) {
                return evaluate(chunk.node, params);
            }
        }
        if (node.globalChunk != null) return evaluate(node.globalChunk.node, params);
        return new Returner<>(Returner.Status.EVALUATOR, node + ": Chunk error");
    }

    public static Returner<Boolean> isApprove(NodeChunks.Chunk chunk, double d, List<NodeStorage> params) {
        for (int i = 0; i < chunk.dimensions.size() - 2; i += 2) if (chunk.dimensions.get(i+1) instanceof NodeChunks.DimensionAO dao) {
            Returner<Boolean> r1 = isApprove(chunk.dimensions.get(i), d, params);
            Returner<Boolean> r2 = isApprove(chunk.dimensions.get(i+2), d, params);
            if (r1.status != OK) return r1;
            if (r2.status != OK) return r2;

            boolean b1 = r1.value;
            boolean b2 = r2.value;

            if (switch (dao.ao) {
                case AND -> b1 && b2;
                case OR -> b1 || b2;
            }) continue;
            return new Returner<>(false);

        }
        if (chunk.dimensions.size() == 1 && chunk.dimensions.get(0) instanceof NodeChunks.NodeChunkLM nclm)
            return isApprove(nclm, params);
        return new Returner<>(true);
    }

    private static Returner<Boolean> isApprove(NodeChunks.Dimension dimension, double d, List<NodeStorage> params) {
        if (dimension instanceof NodeChunks.NodeChunkLM nclm) return isApprove(nclm, params);
        Returner<Double> rl = evaluate(dimension.left.node, params);
        Returner<Double> rr = evaluate(dimension.right.node, params);
        if (rl.status != OK) return new Returner<>(rl);
        if (rr.status != OK) return new Returner<>(rr);

        double left = rl.value;
        double right = rr.value;
        if (dimension.node != null) {
            Returner<Double> rd = evaluate(dimension.node, params);
            if (rd.status != OK) return new Returner<>(rd);
            d = rd.value;
        }
        return new Returner<>((dimension.left.isStrict ? left < d : left <= d) && (dimension.right.isStrict ? d < right : d <= right));
    }

    private static Returner<Boolean> isApprove(NodeChunks.NodeChunkLM nclm, List<NodeStorage> params) {
        List<Node> nds = nclm.nodes;
        for (int i = 0; i < nds.size() - 2; i += 2) if (nds.get(i+1) instanceof NodeLM nlm) {
            Returner<Boolean> r =  isApprove(nlm.sign, nds.get(i), nds.get(i+2), params);
            if (r.status != OK) return r;
            if (!r.value) return new Returner<>(false);
        } else return new Returner<>(false);
        return new Returner<>(true);
    }

    private static Returner<Boolean> isApprove(NodeLM.Sign sign, Node left, Node right, List<NodeStorage> params) {
        Returner<Double> r1 = evaluate(left, params);
        Returner<Double> r2 = evaluate(right, params);

        if (r1.status != OK) return new Returner<>(r1);
        if (r2.status != OK) return new Returner<>(r2);

        double d1 = r1.value;
        double d2 = r2.value;

        return new Returner<>(switch (sign) {
            case LESS -> d1 <= d2;
            case LESS_S -> d1 < d2;
            case MORE -> d1 >= d2;
            case MORE_S -> d1 > d2;
        });
    }

    private static Returner<Double> evalLink(NodeLink node, List<NodeStorage> params) {
        Logger.evaluator.evalLink.count++;
        for (NodeStorage storage : params)
            if (storage.leftNode.equals(node.leftNode)) {
                if (storage instanceof NodeStorageFunction nsf && node instanceof NodeLinkFunction nlf) {
                    if (nsf.params.size() != nlf.params.size()) continue;
                    List<NodeStorage> pars = new ArrayList<>(params);
                    double d = 0;
                    for (int i = 0; i < nsf.params.size(); i++) {
                        Returner<Double> r = evaluate(nlf.params.get(i), params);
                        if (r.status != OK) return r;
                        d = r.value;
                        addParam(pars, new NodeStorage(nsf.params.get(i).leftNode, new NodeConstant(d)));
                    }
                    return evalChunks(nsf.right, d, pars);
                }
                else if (!(storage instanceof NodeStorageFunction) && !(node instanceof NodeLinkFunction)) return evaluate(storage.rightNode, params);
            }
        if (node instanceof NodeLinkFunction nlf) return evalComplex(nlf, params);
        return new Returner<>(Returner.Status.EVALUATOR, node.leftNode + ": Unknown");
    }

    private static void addParam(List<NodeStorage> params, NodeStorage node) {
        Logger.evaluator.addParam.count++;
        for (int i = 0; i < params.size(); i++) if (params.get(i).leftNode.equals(node.leftNode)) {
            params.remove(i);
            break;
        }
        params.add(node);
    }

    private static Returner<Double> evalSimple(NodeSimpleFunction node, List<NodeStorage> params) {
        Logger.evaluator.evalSimple.count++;

        Returner<Double> r1 = evaluate(node.leftNode, params);
        Returner<Double> r2 = evaluate(node.rightNode, params);

        if (r1.status != OK) return r1;
        if (r2.status != OK) return r2;

        double d1 = r1.value;
        double d2 = r2.value;

        return new Returner<>(switch (node.type) {
            case PLUS -> d1 + d2;
            case MINUS -> d1 - d2;
            case MULTIPLY -> d1 * d2;
            case DIVIDE -> d1 / d2;
            case PERCENT -> d1 % d2;
            case QUOTE -> 0d;
            case POW -> Math.pow(d1, d2);
        });
    }

    private static Returner<Double> evalComplex(NodeLinkFunction node, List<NodeStorage> params) {
        Logger.evaluator.evalComplex.count++;

        if (!(node.leftNode instanceof NodeString name)) return new Returner<>(EVALUATOR, "");

        if (name.value.equals("sum")) {
            if (node.params.size() >= 4 && node.params.get(1) instanceof NodeLink nl) {
                Returner<Double> r1 = evaluate(node.params.get(2), params);
                Returner<Double> r2 = evaluate(node.params.get(3), params);
                if (r1.status != OK) return r1;
                if (r2.status != OK) return r2;
                double a = r1.value;
                double b = r2.value;
                double d = 0;
                List<NodeStorage> pars = new ArrayList<>(params);
                addParam(pars, new NodeStorage(nl.leftNode, null));

                if (node.params.size() == 5) {
                    Returner<Double> r3 = evaluate(node.params.get(4), params);
                    if (r3.status != OK) return r3;
                    double c = r3.value;
                    for (double i = a; i < b; i += c) {
                        pars.set(pars.size() - 1, new NodeStorage(nl.leftNode, new NodeConstant(i)));
                        Returner<Double> r4 = evaluate(node.params.get(0), pars);
                        if (r4.status != OK) return r4;
                        d += r4.value;
                    }
                    return new Returner<>(d);
                }
                else if (node.params.size() > 5) return new Returner<>(Returner.Status.EVALUATOR, node + ": Unknown params");

                int ai = (int) a, bi = (int) b;
                for (int i = ai; i < bi; i++) {
                    pars.set(pars.size() - 1, new NodeStorage(nl.leftNode, new NodeConstant(i)));
                    Returner<Double> r4 = evaluate(node.params.get(0), pars);
                    if (r4.status != OK) return r4;
                    d += r4.value;
                }
                return new Returner<>(d);
            }
            return new Returner<>(Returner.Status.EVALUATOR, node + ": Unknown params");
        }
        if (name.value.equals("max") || name.value.equals("min")) {
            if (node.params.isEmpty()) return new Returner<>(Returner.Status.EVALUATOR, node + ": params is empty");
            Returner<Double> r4 = evaluate(node.params.get(0), params);
            if (r4.status != OK) return r4;
            double d = r4.value;
            if (name.value.equals("max")) for (int i = 1; i < node.params.size(); i++) {
                Returner<Double> r = evaluate(node.params.get(i), params);
                if (r.status != OK) return r;
                d = Math.max(d, r.value);
            }
            else for (int i = 1; i < node.params.size(); i++) {
                Returner<Double> r = evaluate(node.params.get(i), params);
                if (r.status != OK) return r;
                d = Math.min(d, r.value);
            }
            return new Returner<>(d);
        }

        Returner<Double> r = evaluate(node.params.get(0), params);
        if (r.status != OK) return r;

        double d = r.value;

        return (switch (name.value) {
            case "sin" -> new Returner<>(Math.sin(d));
            case "cos" -> new Returner<>(Math.cos(d));
            case "tan" -> new Returner<>(Math.tan(d));
            case "asin" -> new Returner<>(Math.asin(d));
            case "acos" -> new Returner<>(Math.acos(d));
            case "atan" -> new Returner<>(Math.atan(d));
            case "abs" -> new Returner<>(Math.abs(d));
            case "exp" -> new Returner<>(Math.exp(d));
            case "log" -> new Returner<>(Math.log(d));
            case "sqrt" -> new Returner<>(Math.sqrt(d));
            case "ceil" -> new Returner<>(Math.ceil(d));
            case "floor" -> new Returner<>(Math.floor(d));
            case "round" -> new Returner<>((double) Math.round(d));
            case "random", "rand" -> new Returner<>(Math.random() * d);
            case "signum", "sign" -> new Returner<>(Math.signum(d));
            case "cot" -> new Returner<>(1 / Math.tan(d));
            case "acot" -> new Returner<>(Math.PI / 2 - Math.atan(d));
            case "del" -> new Returner<>(1 / d);
            case "log10" -> new Returner<>(Math.log10(d));
            default -> new Returner<>(EVALUATOR, name.value + ": Unknown " + Returner.generateOriginalNode(node));
        });
    }

}
