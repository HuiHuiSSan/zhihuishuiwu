package org.htzh.common.jetlinks.iot.enums.rule;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AlarmHandleState {

    processed("已处理"),
    unprocessed("未处理");

    private final String text;

    public String getValue() {
        return name();
    }
}