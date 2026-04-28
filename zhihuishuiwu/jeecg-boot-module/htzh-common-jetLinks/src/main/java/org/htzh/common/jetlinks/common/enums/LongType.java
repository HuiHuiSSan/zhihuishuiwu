package org.htzh.common.jetlinks.common.enums;

import lombok.Generated;

public class LongType {
    public static final String ID = "long";
    public static final LongType GLOBAL = new LongType();
    public static final int SCALE = Integer.getInteger("jetlinks.type.long.scale", 0);

    public LongType() {
    }

    @Generated
    public String getId() {
        return "long";
    }

//    @Generated
//    public String getName() {
//        return LocaleUtils.resolveMessage("message.metadata.type.long", LocaleUtils.current(), "长整型", new Object[0]);
//    }

    protected Long castNumber(Number number) {
        return number.longValue();
    }

    public int defaultScale() {
        return SCALE;
    }
}