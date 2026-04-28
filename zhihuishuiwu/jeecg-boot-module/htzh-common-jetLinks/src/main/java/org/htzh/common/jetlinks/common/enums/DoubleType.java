//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package org.htzh.common.jetlinks.common.enums;


public class DoubleType  {
    public static final String ID = "double";
    private static final int SCALE = Integer.getInteger("jetlinks.type.double.scale", 2);
    public static final DoubleType GLOBAL = new DoubleType();

    public DoubleType() {
    }

    protected Double castNumber(Number number) {
        return number.doubleValue();
    }

    public String getId() {
        return "double";
    }

//    public String getName() {
//        return LocaleUtils.resolveMessage("message.metadata.type.doouble", LocaleUtils.current(), "双精度浮点数", new Object[0]);
//    }

    public int defaultScale() {
        return SCALE;
    }
}
