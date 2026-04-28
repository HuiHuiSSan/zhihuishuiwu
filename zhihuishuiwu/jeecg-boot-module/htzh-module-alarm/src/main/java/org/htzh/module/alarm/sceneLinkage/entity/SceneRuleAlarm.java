package org.htzh.module.alarm.sceneLinkage.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.entity.rule.Trigger;
import org.htzh.common.jetlinks.iot.entity.scene.SceneAction;
import org.htzh.common.jetlinks.iot.entity.scene.SceneConditionAction;
import org.htzh.common.jetlinks.iot.enums.rule.SceneFeature;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Slf4j
public class SceneRuleAlarm implements Serializable {
//    static final Function<Map<String, Object>, Mono<Boolean>> FILTER_TRUE =
//        NamedFunction.of("true", ignore -> "true");

    public static final String ACTION_KEY_BRANCH_ID = "_branchId";
    public static final String ACTION_KEY_BRANCH_INDEX = "_branchIndex";
    public static final String ACTION_KEY_GROUP_INDEX = "_groupIndex";
    public static final String ACTION_KEY_ACTION_ID = "_actionId";
    public static final String ACTION_KEY_ACTION_INDEX = "_actionIndex";

    public static final String CONTEXT_KEY_SCENE_OUTPUT = "scene";

    public static final String SOURCE_TYPE_KEY = "sourceType";
    public static final String SOURCE_ID_KEY = "sourceId";
    public static final String SOURCE_NAME_KEY = "sourceName";

    public static final String TRIGGER_TYPE = "triggerType";

    @Schema(description = "场景ID")
    @NotBlank(message = "error.scene_rule_id_cannot_be_blank")
    private String id;

    @Schema(description = "场景名称")
    @NotBlank(message = "error.scene_rule_name_cannot_be_blank")
    private String name;

    @Schema(description = "触发器")
    @NotNull(message = "error.scene_rule_trigger_cannot_be_null")
    private Trigger trigger;


    @Schema(description = "触发条件")
    private List<Term> terms;

    @Schema(description = "是否并行执行动作")
    private boolean parallel;

    @Schema(description = "执行动作")
    private List<SceneAction> actions;

    @Schema(description = "动作分支")
    private List<SceneConditionAction> branches;

    @Schema(description = "扩展配置")
    private Map<String, Object> options;

    @Schema(description = "场景特性")
    private SceneFeature[] features;

    @Schema(description = "说明")
    private String description;


    public static String DEFAULT_FILTER_TABLE = "t";


    static String createBranchActionId(int branchIndex, int groupId, int actionIndex) {
        return "branch_" + branchIndex + "_group_" + groupId + "_action_" + actionIndex;
    }



}
