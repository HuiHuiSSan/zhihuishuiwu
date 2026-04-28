package org.htzh.common.jetlinks.common.enums;

public class IntType {
    public static final String ID = "int";
    public static final IntType GLOBAL = new IntType();
    private static final int SCALE = Integer.getInteger("jetlinks.type.int.scale", 0);

    public IntType() {
    }
}
