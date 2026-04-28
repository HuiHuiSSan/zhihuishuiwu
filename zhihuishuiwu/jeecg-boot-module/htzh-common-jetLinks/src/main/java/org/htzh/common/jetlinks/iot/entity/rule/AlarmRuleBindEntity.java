package org.htzh.common.jetlinks.iot.entity.rule;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.apache.poi.ss.formula.functions.T;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Getter
@Setter
@Schema(description = "告警规则绑定信息")
public class AlarmRuleBindEntity {

    public static final int ANY_BRANCH_INDEX = -1;

    private String id;

    @NotBlank
    @Schema(description = "告警ID")
    private String alarmId;

    @NotBlank
    @Schema(description = "场景规则ID")
    private String ruleId;

    @Schema(description = "规则条件分支ID")
    private Integer branchIndex;

    private List<Integer> branchIndexes;

    /**
     * 原方法中有重写的自定义生产主键id的逻辑，由于业务中只传递，不使用，因此不能够在该层面重写其方法，选择了直接删除
     */
}
