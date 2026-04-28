package org.htzh.common.jetlinks.iot.entity.rule;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;


@Data
public class AlarmLevelInfo {

    @Schema(description = "级别")
    private Integer level;

    @Schema(description = "名称")
    private String title;

    @Schema(description = "国际化信息")
    private Map<String, String> i18nMessages;

}