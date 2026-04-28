package org.jeecg.modules.inspection.entity;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum TaskStatusEnums {


    PENDING("0", "未开始"),
    COMPLETED("1", "已完成"),
    AUDITED("2", "待审核"),
    REJECTED("3", "已驳回"),
    ON_PATROL("4", "在巡"),
    ON_MAINTENANCE("5", "在养"),
    REPAIR("6","转维修");

    private final String value;
    private final String text;

    public static String findByValue(String value) {
        if (StringUtils.isBlank(value)) {
            return StrUtil.EMPTY;
        }

        return Arrays.stream(TaskStatusEnums.values())
            .filter(typeEnum -> typeEnum.getValue().equals(value))
            .findFirst()
            .map(TaskStatusEnums::getText)
            .orElse(StrUtil.EMPTY);
    }

}
