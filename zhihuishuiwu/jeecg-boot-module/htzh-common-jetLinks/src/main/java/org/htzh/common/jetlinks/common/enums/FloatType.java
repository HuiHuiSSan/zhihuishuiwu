//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package org.htzh.common.jetlinks.common.enums;


public class FloatType  {
    public static final String ID = "float";
    public static final FloatType GLOBAL = new FloatType();
    private static final int SCALE = Integer.getInteger("jetlinks.type.float.scale", 2);

    public FloatType() {
    }

    protected Float castNumber(Number number) {
        return number.floatValue();
    }

    public int defaultScale() {
        return SCALE;
    }

    public String getId() {
        return "float";
    }

//    public String getName() {
//        return LocaleUtils.resolveMessage("message.metadata.type.float", LocaleUtils.current(), "单精度浮点数", new Object[0]);
//    }
}
