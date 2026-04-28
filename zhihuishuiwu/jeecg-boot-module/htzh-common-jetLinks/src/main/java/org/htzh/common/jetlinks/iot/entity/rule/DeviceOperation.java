package org.htzh.common.jetlinks.iot.entity.rule;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.connection.DataType;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;


@Getter
@Setter
public class DeviceOperation {

    //当前值
    public static final String property_value_type_current = "current";

    @NotNull(message = "error.scene_rule_trigger_device_operation_cannot_be_null")
    private Operator operator;

    @Schema(description = "[operator]为[readProperty,writeProperty,invokeFunction]时不能为空")
    private TimerSpec timer;

    @Schema(description = "[operator]为[reportEvent]时不能为空")
    private String eventId;

    @Schema(description = "[operator]为[readProperty]时不能为空")
    private List<String> readProperties;

    @Schema(description = "[operator]为[writeProperty]时不能为空")
    private Map<String, Object> writeProperties;

    @Schema(description = "[operator]为[invokeFunction]时不能为空")
    private String functionId;

    @Schema(description = "[operator]为[invokeFunction]时不能为空")
    private List<FunctionParameter> functionParameters;


    public static DeviceOperation reportProperty() {
        DeviceOperation operation = new DeviceOperation();
        operation.setOperator(Operator.reportProperty);
        return operation;
    }

    public static DeviceOperation invokeFunction(TimerSpec timer, String functionId, List<FunctionParameter> parameters) {
        DeviceOperation operation = new DeviceOperation();
        operation.setOperator(Operator.invokeFunction);
        operation.setFunctionId(functionId);
        operation.setTimer(timer);
        operation.setFunctionParameters(parameters);
        return operation;
    }

    public enum Operator {
        online,
        offline,
        //事件上报
        reportEvent,
        //属性上报
        reportProperty,
        //读取属性
        readProperty,
        //修改属性
        writeProperty,
        //调用功能
        invokeFunction;

    }

    @AllArgsConstructor
    @Getter
    public enum PropertyValueType {
        current("message.property_value_type_current", null),
        recent("message.property_value_type_recent", null),
        last("message.property_value_type_last", null),
        lastTime("message.property_value_type_last_time", null),
        ;

        private final String key;

        private final DataType dataType;

    }
}
