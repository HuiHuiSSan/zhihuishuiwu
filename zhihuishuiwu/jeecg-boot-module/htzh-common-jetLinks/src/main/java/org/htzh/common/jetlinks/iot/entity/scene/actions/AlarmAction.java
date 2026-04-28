package org.htzh.common.jetlinks.iot.entity.scene.actions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.htzh.common.jetlinks.iot.enums.rule.AlarmMode;

import javax.validation.constraints.NotNull;

@Getter
@Setter
public class AlarmAction {

    public static final String OPTION_ALARM_ID = "id";
    public static final String OPTION_ALARM_NAME = "name";
    public static final String OPTION_ALARM_LEVEL = "level";

    private String id;

    @NotNull
    @Schema(description = "告警方式")
    private AlarmMode mode;

}
