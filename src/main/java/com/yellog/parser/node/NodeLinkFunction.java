package com.yellog.parser.node;

import com.yellog.Main;

import java.util.ArrayList;
import java.util.List;

public class NodeLinkFunction extends NodeLink {

    public List<Node> params;

    public NodeLinkFunction(NodeString name, List<Node> params, int i) {
        super(name, i);
        this.params = new ArrayList<>(params);
        assignParent(this.params);
    }

    @Override
    public void calculate(List<NodeStorage> params) {
        for (NodeStorage ns : params) if (ns instanceof NodeStorageFunction nsf && ns.leftNode.equals(leftNode) && nsf.params.size() == params.size()) {
            List<NodeStorage> pars = new ArrayList<>(params);
            updatePars(pars, nsf.params);
            System.out.println(nsf.right.toString(""));
            result = Main.ev(nsf.right, pars);
            return;
        }
    }

    private void updatePars(List<NodeStorage> params, List<NodeLink> pars) {
        for (int i = 0; i < pars.size(); i++) updatePars(params, pars.get(i), this.params.get(i));
    }

    private void updatePars(List<NodeStorage> params, NodeLink par, Node node) {
        for (NodeStorage storage : params) if (!(storage instanceof NodeStorageFunction) && storage.leftNode.equals(par.leftNode)) {
            storage.rightNode = node;
            return;
        }

        params.add(new NodeStorage(par.leftNode, node));
    }

    @Override
    public String toString(String sp) {
        return "NodeLinkFunction{name='" + leftNode.toString(sp + " ") + '\'' +"params=" + listToString(params) + '}';
    }



}
