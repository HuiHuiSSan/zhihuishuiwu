package org.htzh.common.jetlinks.iot.entity.scene;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.entity.rule.CollectorConfig;
import org.htzh.common.jetlinks.iot.entity.scene.actions.*;
import org.htzh.common.jetlinks.iot.entity.scene.actions.AlarmAction;
import org.htzh.common.jetlinks.iot.entity.scene.actions.AlarmActionProvider;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;


@Getter
@Setter
public class SceneAction implements Serializable {

    @Schema(description = "执行器类型")
    @NotNull
    private String executor;

    @Schema(description = "执行器类型为[notify]时不能为空")
    private NotifyAction notify;

    @Schema(description = "执行器类型为[delay]时不能为空")
    private DelayAction delay;

    @Schema(description = "执行器类型为[device]时不能为空")
    private DeviceAction device;

    @Schema(description = "执行器类型为[alarm]时不能为空")
    private AlarmAction alarm;

    @Schema(description = "执行器类型为[collector]时不能为空")
    private CollectorConfig collector;

    @Schema(description = "输出过滤条件,串行执行动作时,满足条件才会进入下一个节点")
    private List<Term> terms;

    @Schema(description = "其他执行器配置")
    private Map<String, Object> configuration;

    @Schema(description = "拓展信息")
    private Map<String, Object> options;

    @Schema(description = "执行动作ID")
    private Integer actionId;


    public static SceneAction notify(String notifyType,
                                     String notifierId,
                                     String templateId,
                                     Consumer<NotifyAction> consumer) {
        SceneAction action = new SceneAction();
        action.executor = Executor.notify;
        action.notify = new NotifyAction();
        action.notify.setNotifierId(notifierId);
        action.notify.setNotifyType(notifyType);
        action.notify.setTemplateId(templateId);
        consumer.accept(action.notify);
        return action;
    }


    public interface Executor {
        String notify = NotifyActionProvider.PROVIDER;
        String delay = DelayActionProvider.PROVIDER;
        String collector = "collector";
        String device = DeviceActionProvider.PROVIDER;
        String alarm = AlarmActionProvider.PROVIDER;
    }

}
