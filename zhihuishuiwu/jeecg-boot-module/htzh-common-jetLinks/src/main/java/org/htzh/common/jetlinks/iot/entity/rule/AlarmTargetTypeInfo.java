package org.htzh.common.jetlinks.iot.entity.rule;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AlarmTargetTypeInfo {

    private String id;

    private String name;

    private List<String> supportTriggers;

}
