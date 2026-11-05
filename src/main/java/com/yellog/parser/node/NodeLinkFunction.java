package com.yellog.parser.node;

import java.util.ArrayList;
import java.util.List;

public class NodeLinkFunction extends NodeLink {

    public List<Node> params;

    public NodeLinkFunction(NodeString name, List<Node> params, int i) {
        super(name, i);
        this.params = new ArrayList<>(params);
        assignParent(this.params);
    }

    private final List<List<NodeStorage>> lastParams = new ArrayList<>();
    private final List<List<NodeConstant>> calcParams = new ArrayList<>();
    private final List<Integer> paramsI = new ArrayList<>();

    private Mode mode = Mode.WAIT;

    private int paramsI() {
        return paramsI.get(paramsI.size() - 1);
    }

    private void paramsII() {
        paramsI.set(paramsI.size() - 1, paramsI() + 1);
    }

    @Override
    public void calculate(List<NodeStorage> params) {

        if (this.rightNode != null) {
            if (this.mode == Mode.PARAMS) {
                this.calcParams.get(this.calcParams.size() - 1).add(new NodeConstant(this.rightNode.result));
                paramsII();
                if (this.paramsI() >= this.params.size()) {
                    this.mode = Mode.CALCULATE;
                    this.rightNode = null;
                    this.paramsI.remove(this.paramsI.size() - 1);
                    return;
                }
                this.rightNode = this.params.get(paramsI());
                return;
            }

            if (this.mode == Mode.NAMED && this.leftNode instanceof NodeString name) {
                double d = this.rightNode.result;
                this.result = switch (name.value) {
                    case "sin" -> Math.sin(d);
                    case "cos" -> Math.cos(d);
                    case "tan" -> Math.tan(d);
                    case "asin" -> Math.asin(d);
                    case "acos" -> Math.acos(d);
                    case "atan" -> Math.atan(d);
                    case "abs" -> Math.abs(d);
                    case "exp" -> Math.exp(d);
                    case "log" -> Math.log(d);
                    case "sqrt" -> Math.sqrt(d);
                    case "ceil" -> Math.ceil(d);
                    case "floor" -> Math.floor(d);
                    case "round" -> (double) Math.round(d);
                    case "random", "rand" -> Math.random() * d;
                    case "signum", "sign" -> Math.signum(d);
                    case "cot" -> 1 / Math.tan(d);
                    case "acot" -> Math.PI / 2 - Math.atan(d);
                    case "del" -> 1 / d;
                    case "log10" -> Math.log10(d);
                    default -> throw new IllegalStateException("Unexpected value: " + name.value);
                };
                this.rightNode = null;
                this.isChecked = true;
                return;
            }

            loadLastParams(params);
            this.result = this.rightNode.result;
            this.rightNode = null;
            this.isChecked = true;
            this.mode = Mode.WAIT;
            this.calcParams.remove(this.calcParams.size() - 1);
            return;
        }

        if (!this.params.isEmpty() && this.mode == Mode.WAIT) {
            this.mode = Mode.PARAMS;
            this.calcParams.add(new ArrayList<>());
            this.paramsI.add(0);
            this.rightNode = this.params.get(0);
            return;
        }

        for (NodeStorage ns : params) {
            if (ns instanceof NodeStorageFunction nsf && ns.leftNode.equals(leftNode) && nsf.params.size() == this.params.size()) {
                List<NodeStorage> pars = new ArrayList<>(params);
                updatePars(pars, nsf.params);
                this.rightNode = nsf.right;
                saveParams(params);
                params.clear();
                params.addAll(pars);
                return;
            }
        }
        this.rightNode = this.params.get(0);
        this.mode = Mode.NAMED;
    }

    private void updatePars(List<NodeStorage> params, List<NodeLink> pars) {
        for (int i = 0; i < pars.size(); i++) updatePars(params, pars.get(i), this.calcParams.get(this.calcParams.size() - 1).get(i));
    }

    private void updatePars(List<NodeStorage> params, NodeLink par, Node node) {
        for (NodeStorage storage : params) if (!(storage instanceof NodeStorageFunction) && storage.leftNode.equals(par.leftNode)) {
            storage.rightNode = node;
            return;
        }

        params.add(new NodeStorage(par.leftNode, node));
    }

    private void saveParams(List<NodeStorage> params) {
        this.lastParams.add(params);
    }

    private void loadLastParams(List<NodeStorage> params) {
        params.clear();
        params.addAll(this.lastParams.get(this.lastParams.size() - 1));
        this.lastParams.remove(this.lastParams.size() - 1);
    }

    private final List<Node> parents = new ArrayList<>();
    private boolean isRemove = false;

    @Override
    public Node getParent() {
        if (this.parents.isEmpty()) return null;
        if (this.isRemove) {
            this.isRemove = false;
            return this.parents.remove(this.parents.size() - 1);
        }
        return this.parents.get(this.parents.size() - 1);
    }

    @Override
    public void setParent(Node parent) {
        this.parents.add(parent);
    }

    @Override
    public void removeParent() {
        this.isRemove = true;
    }

    @Override
    public String toString(String sp) {
        return "NodeLinkFunction{name='" + leftNode.toString(sp + " ") + '\'' +"params=" + listToString(params) + '}';
    }

    private enum Mode {

        WAIT, PARAMS, NAMED, CALCULATE

    }

}
