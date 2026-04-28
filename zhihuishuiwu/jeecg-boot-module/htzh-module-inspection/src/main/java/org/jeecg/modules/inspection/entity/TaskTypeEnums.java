package org.jeecg.modules.inspection.entity;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum TaskTypeEnums {

    /**
     * 状态 1 审批中 2 已通过 3 驳回
     */
    DAILY("1", "日常任务"),
    TEMP("2", "临时任务");

    /**
     * 键值
     */
    private final String value;

    /**
     * 标签
     */
    private final String text;


    public static String findByValue(String value) {
        if (StringUtils.isBlank(value)) {
            return StrUtil.EMPTY;
        }

        return Arrays.stream(TaskTypeEnums.values())
            .filter(typeEnum -> typeEnum.getValue().equals(value))
            .findFirst()
            .map(TaskTypeEnums::getText)
            .orElse(StrUtil.EMPTY);
    }
}
