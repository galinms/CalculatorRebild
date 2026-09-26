package com.yellog.parser.node;

public class NodeLM extends Node {

    public Sign sign;

    public NodeLM(String str, boolean isStrict, int i) {
        super(null, null, i);
        this.sign = Sign.getSign(str, isStrict);
    }

    @Override
    public String toString(String sp) {
        return "NodeLM{" + sign + '}';
    }

    public enum Sign {
        LESS("<="), LESS_S("<"), MORE(">="), MORE_S(">");

        public final String value;

        Sign(String value) {
            this.value = value;
        }

        static Sign getSign(String s, boolean isStrict) {
            if (s.equals("<")) return isStrict ? LESS_S : LESS;
            return isStrict ? MORE_S : MORE;
        }

    }

}
