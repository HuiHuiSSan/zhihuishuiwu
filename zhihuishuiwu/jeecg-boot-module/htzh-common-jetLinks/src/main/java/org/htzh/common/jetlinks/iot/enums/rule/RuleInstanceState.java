package org.htzh.common.jetlinks.iot.enums.rule;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RuleInstanceState {
    started("正常"),
    disable("禁用");
    private final String text;

    public String getValue() {
        return name();
    }

}
