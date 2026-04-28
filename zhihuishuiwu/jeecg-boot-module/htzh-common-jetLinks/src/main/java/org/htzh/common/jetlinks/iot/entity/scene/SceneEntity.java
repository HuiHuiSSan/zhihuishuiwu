package org.htzh.common.jetlinks.iot.entity.scene;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.entity.rule.Trigger;
import org.htzh.common.jetlinks.iot.enums.rule.RuleInstanceState;
import org.htzh.common.jetlinks.iot.enums.rule.SceneFeature;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Getter
@Setter

public class SceneEntity {

    private String id;

    @Schema(description = "告警名称")
    @NotBlank
    private String name;

    @Schema(description = "触发器类型")
    @NotNull
    private String triggerType;

    @Schema(description = "触发器")
    @NotNull
    private Trigger trigger;

    @Schema(description = "触发条件")
    private List<Term> terms;

    @Schema(description = "是否并行执行动作")
    private Boolean parallel;

    @Schema(description = "执行动作")
    private List<SceneAction> actions;


    @Schema(description = "动作分支")
    private List<SceneConditionAction> branches;

    @Schema(description = "创建人")
    private String creatorId;


    private Long createTime;

    @Schema(
        description = "创建者名称(只读)"
        , accessMode = Schema.AccessMode.READ_ONLY
    )
    private String creatorName;

    @Schema(description = "修改人")
    private String modifierId;

    @Schema(description = "修改时间")
    private Long modifyTime;

    @Schema(description = "修改人名称")
    private String modifierName;

    @Schema(description = "启动时间")
    private Long startTime;

    @Schema(description = "状态")
    @NotBlank
    private RuleInstanceState state;

    @Schema(description = "扩展配置")
    private Map<String, Object> options;

    @Schema(description = "场景特性")

    private SceneFeature[] features;

    @Schema(description = "说明")
    private String description;

//    public Mono<RuleInstance> toRule() {
//        SceneRule rule = copyTo(new SceneRule());
//
//        return rule
//            .toModel()
//            .map(model -> {
//                RuleInstance instance = new RuleInstance();
//                instance.setId(getId());
//                model.addConfiguration(RuleEngineConstants.ruleCreatorIdKey, modifierId);
//                model.addConfiguration(RuleEngineConstants.ruleName, getName());
//                instance.setModel(model);
//                return instance;
//            });
//
//    }

//    public SceneEntity with(SceneRule rule) {
//        SceneEntity entity = copyFrom(rule);
//        entity.setTriggerType(rule.getTrigger().getType());
//        return entity;
//    }


//    public void validate() {
//        getTrigger().validate();
//        if (CollectionUtils.isEmpty(getActions()) && CollectionUtils.isEmpty(getBranches())) {
//            throw new JeecgBootException("error.scene_action_rule_cannot_be_null");
//        }
//    }
}
