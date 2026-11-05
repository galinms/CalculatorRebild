package com.yellog.parser;

import com.yellog.Logger;
import com.yellog.lexer.BracketQToken;
import com.yellog.lexer.BracketToken;
import com.yellog.lexer.Lexer;
import com.yellog.lexer.Token;
import com.yellog.lexer.TokenType;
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
import java.util.Stack;

public class Parser {

    public String originalString;

    private final List<Token> tokens;

    public Parser(List<Token> tokens) {
        generateOriginalString(tokens);
        this.tokens = new ArrayList<>(tokens);
    }

    public Parser(Lexer lexer) {
        originalString = lexer.string;
        if (lexer.tokens.isEmpty()) this.tokens = new ArrayList<>(lexer.tokenize());
        else this.tokens = new ArrayList<>(lexer.tokens);
    }

    private void generateOriginalString(List<Token> tokens) {
        StringBuilder sb = new StringBuilder();
        for (Token token : tokens) sb.append(token.text);
        originalString = sb.toString();
    }

    public Node node;
    public final List<NodeStorage> params = new ArrayList<>();

    {
        params.add(new NodeStorage(new NodeString("PI"), new NodeConstant(Math.PI)));
        params.add(new NodeStorage(new NodeString("E"), new NodeConstant(Math.E)));
        params.add(new NodeStorage(new NodeString("inf"), new NodeConstant(Double.POSITIVE_INFINITY)));
        params.add(new NodeStorage(new NodeString("ninf"), new NodeConstant(Double.NEGATIVE_INFINITY)));

    }

    public Node parse() {
        Logger.parser.parse.count++;
        checkBrackets();
        checkParams();
        return node = parseByQueue(tokens, 2);
    }

    private void checkParams() {
        Logger.parser.checkParams.count++;
        List<Token> pars = null;
        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i).type == TokenType.SEMICOLON) {
                pars = new ArrayList<>(tokens.subList(i + 1, tokens.size()));
                tokens.subList(i, tokens.size()).clear();
                break;
            }
        }
        if (pars == null) return;

        int lastEquals = 0;
        int lastComma = 0;
        NodeStorage node = null;

        for (int i = 0; i < pars.size(); i++) {
            Token token = pars.get(i);
            if (token.type == TokenType.EQUALS) {
                lastEquals = i;
                if (i - lastComma == 1) {
                    node = new NodeStorage(new NodeString(pars.get(i-1).text, pars.get(i-1).originalPosition), null, token.originalPosition);
                }
                else if (i - lastComma == 2 && pars.get(i-1) instanceof BracketToken bt) {
                    node = new NodeStorageFunction(new NodeString(pars.get(i-2).text, pars.get(i-2).originalPosition), null, getLinks(bt), token.originalPosition);
                }
                continue;
            }
            if (token.type == TokenType.SEMICOLON) {
                if (node != null) {
                    if (node instanceof NodeStorageFunction nsf)
                        nsf.right = parseByColon(pars.subList(lastEquals + 1, i));
                    else node.rightNode = parseByQueue(pars.subList(lastEquals + 1, i), 2);
                    addParam(params, node);
                    node = null;
                }
                lastComma = i + 1;
            }
        }
        if (node != null) {
            if (node instanceof NodeStorageFunction nsf) nsf.right = parseByColon(pars.subList(lastEquals + 1, pars.size()));
            else node.rightNode = parseByQueue(pars.subList(lastEquals + 1, pars.size()), 2);
            addParam(params, node);
        }
    }

    private void addParam(List<NodeStorage> params, NodeStorage node) {
        Logger.parser.addParam.count++;
        for (int i = 0; i < params.size(); i++) {
            NodeStorage ns = params.get(i);
            if (ns.leftNode.equals(node.leftNode) && (ns instanceof NodeStorageFunction nsf && node instanceof NodeStorageFunction nsff && nsf.params.size() == nsff.params.size())) {
                params.remove(i);
                break;
            }
        }
        params.add(node);
    }

    private List<NodeLink> getLinks(BracketToken token) {
        Logger.parser.getLinks.count++;
        List<NodeLink> list = new ArrayList<>();
        for (Token t : token.tokens) if (t.type == TokenType.STRING) {
            NodeLink nodeLink = new NodeLink(null, t.originalPosition);
            nodeLink.leftNode = new NodeString(t.text, t.originalPosition);
            list.add(nodeLink);
        }
        return list;
    }

    private NodeChunks parseByColon(List<Token> tokens) {
        NodeChunks node = new NodeChunks(new ArrayList<>(), null);
        int last = 0;
        for (int i = 0; i < tokens.size(); i++) if (tokens.get(i).type == TokenType.COMMA) {
            proceedByColon(tokens.subList(last, i), node);
            last = i + 1;
        }
        proceedByColon(tokens.subList(last, tokens.size()), node);
        return node;
    }

    private void proceedByColon(List<Token> tokens, NodeChunks node) {
        if (!(tokens.get(0) instanceof BracketQToken)) {
            node.globalChunk = new NodeChunks.Chunk(new ArrayList<>(), parseByQueue(tokens, 2));
            return;
        }

        List<NodeChunks.Dimension> dimensions = new ArrayList<>();

        int i;
        for (i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            if (token.type == TokenType.AND) {
                dimensions.add(new NodeChunks.DimensionAO(NodeChunks.AO.AND, token.originalPosition));
                continue;
            }
            if (token.type == TokenType.OR) {
                dimensions.add(new NodeChunks.DimensionAO(NodeChunks.AO.OR, token.originalPosition));
                continue;
            }
            if (!(token instanceof BracketQToken bqt)) {
                break;
            }
            dimensions.add(proceedBQT(bqt));
        }

        node.chunks.add(new NodeChunks.Chunk(dimensions, parseByQueue(tokens.subList(i, tokens.size()), 2)));

    }

    private NodeChunks.Dimension proceedBQT(BracketQToken bqt) {
        for (int j = 0; j < bqt.tokens.size(); j++) {
            Token t = bqt.tokens.get(j);
            if (t.type == TokenType.COMMA) {
                return proceedComma(bqt, j);
            }
            if (t.type == TokenType.LESS || t.type == TokenType.MORE) {
                return proceedLM(bqt, j);
            }
        }
        return null;
    }

    private NodeChunks.Dimension proceedLM(BracketQToken bqt, int j) {
        List<Node> nodes = new ArrayList<>();
        int last = 0;
        for (;j < bqt.tokens.size(); j++) {
            Token token = bqt.tokens.get(j);
            if (token.type != TokenType.MORE && token.type != TokenType.LESS) continue;
            nodes.add(parseByQueue(bqt.tokens.subList(last, j), 2));
            boolean b = bqt.tokens.get(j + 1).type != TokenType.EQUALS;
            nodes.add(new NodeLM(bqt.tokens.get(j).text, b, token.originalPosition));
            last = j + 1;
            if (!b) last++;
        }
        nodes.add(parseByQueue(bqt.tokens.subList(last, bqt.tokens.size()), 2));

        return new NodeChunks.NodeChunkLM(nodes, j);
    }

    private NodeChunks.Dimension proceedComma(BracketQToken bqt, int j) {
        for (int i = 0; i < bqt.tokens.size(); i++) {
            Token token = bqt.tokens.get(i);
            if (token.type == TokenType.COLON) {
                return new NodeChunks.Dimension(
                        new NodeChunks.Front(parseByQueue(bqt.tokens.subList(i + 1, j), 2), bqt.left.type == TokenType.LEFT_BRACKET_F),
                        new NodeChunks.Front(parseByQueue(bqt.tokens.subList(j + 1, bqt.tokens.size()), 2), bqt.right.type == TokenType.RIGHT_BRACKET_F),
                        parseByQueue(bqt.tokens.subList(0, i), 2),
                        token.originalPosition
                );
            }
        }
        return new NodeChunks.Dimension(
                new NodeChunks.Front(parseByQueue(bqt.tokens.subList(0, j), 2), bqt.left.type == TokenType.LEFT_BRACKET_F),
                new NodeChunks.Front(parseByQueue(bqt.tokens.subList(j + 1, bqt.tokens.size()), 2), bqt.right.type == TokenType.RIGHT_BRACKET_F), null, j
        );
    }

    private Node parseByQueue(List<Token> tokens, int queue) {
        Logger.parser.parseByQueue.count++;
        if (tokens.isEmpty()) return null;
        if (tokens.size() == 1) return get1Node(tokens.get(0));
        if (tokens.size() == 2) return get2Node(tokens.get(0), tokens.get(1));
        if (queue < 0) return null;

        Node finalNode = null;
        Node node = null;

        int last = tokens.size();

        for (int i = tokens.size() - 1; i >= 0 ; i--) {
            Token token = tokens.get(i);
            if (token.type.queue != queue) continue;
            if (node == null) {
                if (token.type == TokenType.QUOTE) node = getQuotedNode(tokens);
                else node = new NodeSimpleFunction(null, parseByQueue(tokens.subList(i + 1, last), queue - 1), token, token.originalPosition);

                finalNode = node;
                last = i;
                continue;
            }

            if (token.type == TokenType.QUOTE) node = getQuotedNode(tokens);
            else {
                Node n1 = new NodeSimpleFunction(null, parseByQueue(tokens.subList(i + 1, last), queue - 1), token, token.originalPosition);
                n1.setParent(node);
                node.leftNode = n1;
            }


            if (node != null) node = node.leftNode;
            last = i;
        }

        if (finalNode == null) return parseByQueue(tokens, queue - 1);
        if (node != null && node.leftNode == null) {
            Node n1 = parseByQueue(tokens.subList(0, last), queue - 1);
            if (n1 != null) n1.setParent(node);
            node.leftNode = n1;
        }

        return finalNode;
    }

    private Node getQuotedNode(List<Token> tokens) {
        if (tokens.size() != 3) return null;
        if (tokens.get(1).type != TokenType.QUOTE) return null;
        if (!(tokens.get(2) instanceof BracketQToken bqt)) return null;
        if (bqt.tokens.isEmpty()) return null;
        Token param = bqt.tokens.get(0);
        Node inc = null;
        if (bqt.tokens.size() > 2 && bqt.tokens.get(1).type == TokenType.COMMA) inc = parseByQueue(bqt.tokens.subList(2, bqt.tokens.size()), 3);

        if (inc != null) return new NodeQuoted(parseByQueue(tokens.subList(0, 1), 3), null, tokens.get(1).originalPosition, new NodeLink(new NodeString(param.text), param.originalPosition), inc);

        Node quotedNode;

        if (tokens.get(0) instanceof BracketToken bt) quotedNode = getQuotedPMNode(bt.tokens, param);
        else quotedNode = getQuotedFNode(List.of(tokens.get(0)), param);

        return quotedNode;
    }

    private Node getQuotedPMNode(List<Token> tokens, Token param) {

        int last = tokens.size();

        Node node = null;
        Node finalNode = null;

        for (int i = last - 1; i > 0; i--) {
            Token token = tokens.get(i);
            if (token.type.queue != 2) continue;
            if (node == null) {
                node = new NodeSimpleFunction(null, getQuotedMDNode(tokens.subList(i, last), param), token, token.originalPosition);
                finalNode = node;
                last = i;
            }
            node.leftNode = new NodeSimpleFunction(null, getQuotedMDNode(tokens.subList(i + 1, last), param), token, token.originalPosition);
            node = node.leftNode;
            last = i;
        }

        if (finalNode == null) return getQuotedMDNode(tokens, param);
        node.leftNode = getQuotedMDNode(tokens.subList(0, last), param);

        return finalNode;
    }

    private Node getQuotedMDNode(List<Token> tokens, Token param) {
        int last = tokens.size();

        Node node;
        Node finalNode;

        List<List<Token>> mTokens = new ArrayList<>();

        for (int i = last - 1; i > 0; i--) {
            Token token = tokens.get(i);
            if (token.type.queue != 1) continue;
            if (token.type == TokenType.PERCENT) return null;
            if (token.type == TokenType.MULTIPLY) {
                mTokens.add(tokens.subList(i + 1, last));
                last = i;
                continue;
            }
            mTokens.add(List.of(
                    new BracketToken(tokens.subList(i + 1, last)),
                    new Token(TokenType.POW),
                    new Token(TokenType.NUMBER, "-1")
            ));
            last = i;
        }

        mTokens.add(tokens.subList(0, last));

        node = new NodeSimpleFunction(null, getQuotedMNode(mTokens, 0, param), NodeSimpleFunction.FunctionType.PLUS, 0);
        finalNode = node;

        for (int i = 1; i < mTokens.size() - 1; i++) {
            node.leftNode = new NodeSimpleFunction(null, getQuotedMNode(mTokens, i, param), NodeSimpleFunction.FunctionType.PLUS, 0);
            node = node.leftNode;
        }

        node.leftNode = getQuotedMNode(mTokens, mTokens.size() - 1, param);

        return finalNode;
    }

    private Node getQuotedMNode(List<List<Token>> tokens, int tIndex, Token param) {
        Node node = new NodeSimpleFunction(null, tIndex == 0 ? getQuotedFNode(tokens.get(0), param) : parseByQueue(tokens.get(0), 3), NodeSimpleFunction.FunctionType.MULTIPLY, 0);
        Node finalNode = node;

        for (int i = 1; i < tokens.size() - 1; i++) {
            node.leftNode = new NodeSimpleFunction(null, tIndex == i ? getQuotedFNode(tokens.get(i), param) : parseByQueue(tokens.get(i), 3), NodeSimpleFunction.FunctionType.MULTIPLY, 0);
            node = node.leftNode;
        }

        node.leftNode = tIndex == tokens.size() - 1 ? getQuotedFNode(tokens.get(tokens.size() - 1), param) : parseByQueue(tokens.get(tokens.size() - 1), 3);

        return finalNode;
    }

    private Node getQuotedFNode(List<Token> tokens, Token param) {
        if (tokens.size() == 1) {
            Token token = tokens.get(0);
            if (token.type == TokenType.STRING) {
                if (token.text.equals(param.text)) return new NodeConstant(1);
                else return new NodeConstant(0);
            }
            if (token.type == TokenType.NUMBER) return new NodeConstant(0);
        }
        if (tokens.size() == 3) {
            if (tokens.get(1).type == TokenType.POW) {
                Node n = get1Node(tokens.get(2));
                NodeSimpleFunction qNode = new NodeSimpleFunction(n, new NodeConstant(1), NodeSimpleFunction.FunctionType.MINUS, 0);
                return new NodeSimpleFunction(new NodeSimpleFunction(
                        get1Node(tokens.get(0)),
                    qNode,
                    NodeSimpleFunction.FunctionType.POW, 0
            ), n, NodeSimpleFunction.FunctionType.MULTIPLY, 0);
            }
        }

        return null;
    }

    private Node get1Node(Token token) {
        Logger.parser.get1Node.count++;
        if (token.type == TokenType.NUMBER) return getNumberNode(token);
        if (token.type == TokenType.STRING)
            return new NodeLink(new NodeString(token.text, token.originalPosition), token.originalPosition);

        if (token instanceof BracketToken bt) return parseByQueue(bt.tokens, 2);
        return null;
    }

    private Node get2Node(Token token1, Token token2) {
        Logger.parser.get2Node.count++;
        if (token1.type == TokenType.NUMBER && token2.type == TokenType.STRING) return new NodeSimpleFunction(get1Node(token1), get1Node(token2), new Token(TokenType.MULTIPLY), token1.originalPosition);
        if ((token1.type == TokenType.MINUS || token1.type == TokenType.PLUS) && token2.type == TokenType.NUMBER) return new NodeSimpleFunction(new NodeConstant(0, -1), get1Node(token2), token1, token1.originalPosition);
        if (token1.type != TokenType.STRING || !(token2 instanceof BracketToken bt)) return null;

        return new NodeLinkFunction(new NodeString(token1.text, token1.originalPosition), getNodes(bt), token1.originalPosition);
    }

    private NodeStorage getStorage(String name) {
        for (NodeStorage storage : params) if (((NodeString) storage.leftNode).value.equals(name)) return storage;
        return null;
    }

    private NodeStorageFunction getStorage(String name, int list) {
        for (NodeStorage storage : params) if (storage instanceof NodeStorageFunction nsf) if (((NodeString) storage.leftNode).value.equals(name) && nsf.params.size() == list) return nsf;
        return null;
    }

    private List<Node> getNodes(BracketToken token) {
        Logger.parser.getNodes.count++;
        int lastComma = 0;
        List<Node> nodes = new ArrayList<>();
        for (int i = 0; i < token.tokens.size(); i++) {
            Token t = token.tokens.get(i);
            if (t.type == TokenType.COMMA) {
                nodes.add(parseByQueue(token.tokens.subList(lastComma, i), 2));
                lastComma = i + 1;
            }
        }
        nodes.add(parseByQueue(token.tokens.subList(lastComma, token.tokens.size()), 2));
        return nodes;
    }

    private Node getNumberNode(Token token) {
        Logger.parser.getNumberNode.count++;
        return new NodeConstant(Double.parseDouble(token.text), token.originalPosition);
    }

    private void checkBrackets() {
        Logger.parser.checkBrackets.count++;
        Stack<Integer> lastBracketPosition = new Stack<>();
        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            if (token.type == TokenType.LEFT_BRACKET) lastBracketPosition.push(i);
            else if (token.type == TokenType.RIGHT_BRACKET) {
                int last = lastBracketPosition.pop();
                BracketToken t = new BracketToken(tokens.subList(last + 1, i));
                tokens.subList(last, i+1).clear();
                tokens.add(last, t);
                i = last;
            }
        }
        lastBracketPosition.clear();
        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            if (token.type == TokenType.LEFT_BRACKET_Q || token.type == TokenType.LEFT_BRACKET_F) lastBracketPosition.push(i);
            else if (token.type == TokenType.RIGHT_BRACKET_Q || token.type == TokenType.RIGHT_BRACKET_F) {
                int last = lastBracketPosition.pop();
                BracketToken t = new BracketQToken(tokens.subList(last + 1, i), tokens.get(last), tokens.get(i));
                tokens.subList(last, i+1).clear();
                tokens.add(last, t);
                i = last;
            }
        }
    }

}
