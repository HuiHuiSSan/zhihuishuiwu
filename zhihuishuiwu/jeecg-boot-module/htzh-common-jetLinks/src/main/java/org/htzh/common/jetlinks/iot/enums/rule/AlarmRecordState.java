package org.htzh.common.jetlinks.iot.enums.rule;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AlarmRecordState  {

    warning("告警中"),
    normal("无告警");

    private final String text;

    public String getValue() {
        return name();
    }
}