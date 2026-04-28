package org.htzh.common.jetlinks.iot.enums.rule;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AlarmState {

    disabled("禁用"),
    enabled("正常");

    private final String text;

    public String getValue() {
        return name();
    }


    // 添加反序列化工厂方法
    @JsonCreator
    public static AlarmState fromValue(String value) {
        // 忽略大小写匹配，提高健壮性
        for (AlarmState state : values()) {
            if (state.name().equalsIgnoreCase(value)) {
                return state;
            }
        }
        throw new IllegalArgumentException("无效的枚举值: " + value);
    }

    // 确保序列化时使用枚举名称（可选）
    @JsonValue
    public String toValue() {
        return name(); // 直接返回枚举的名称（如 "disabled"）
    }

    // 保留原 getter
    public String getText() {
        return text;
    }
}