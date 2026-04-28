package org.htzh.common.jetlinks.common.enums;

public class ShortType {
    public static final String ID = "short";
    public static final ShortType GLOBAL = new ShortType();
    private static final int SCALE = Integer.getInteger("jetlinks.type.short.scale", 0);

}
