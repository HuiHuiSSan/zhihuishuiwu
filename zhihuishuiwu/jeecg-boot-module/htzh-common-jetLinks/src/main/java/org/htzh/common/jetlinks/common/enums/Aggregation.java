package org.htzh.common.jetlinks.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Aggregation {

    MIN("MIN", null),
    MAX("MAX",null),
    AVG("AVG",null),
    SUM("SUM",0),
    COUNT("COUNT",0),
    FIRST("FIRST",null),
    TOP("TOP",null),
    LAST("LAST",null),

    MEDIAN("MEDIAN",null),//中位数
    SPREAD("SPREAD",null),//差值
    STDDEV("STDDEV",null),//标准差
    //去重计数
    DISTINCT_COUNT("DISTINCT_COUNT",0),
    NONE("NONE",0);

    private final String label;

    private final Number defaultValue;

    public String getValue() {
        return name();
    }

    public String getText() {
        return name();
    }

    public boolean isWriteJSONObjectEnabled() {
        return false;
    }

    public boolean needNumberValue() {
        boolean defaultValue = COUNT == this
                || FIRST == this
                || LAST == this
                || TOP == this;
        return !defaultValue;
    }
}