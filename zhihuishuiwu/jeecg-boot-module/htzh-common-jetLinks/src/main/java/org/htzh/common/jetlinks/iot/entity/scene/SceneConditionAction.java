package org.htzh.common.jetlinks.iot.entity.scene;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.entity.rule.ShakeLimit;


import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class SceneConditionAction implements Serializable {

    /**
     */
    @Schema(description = "条件")
    private List<Term> when;

    @Schema(description = "防抖配置")
    private ShakeLimit shakeLimit;

    @Schema(description = "满足条件时执行的动作")
    private List<SceneActions> then;

    @Schema(description = "无论如何都尝试执行此分支")
    private boolean executeAnyway = false;

    @Schema(description = "分支ID")
    private Integer branchId;

    @Schema(description = "分支名称")
    private String branchName;

    @Schema(description = "拓展信息")
    private Map<String, Object> options;


}
