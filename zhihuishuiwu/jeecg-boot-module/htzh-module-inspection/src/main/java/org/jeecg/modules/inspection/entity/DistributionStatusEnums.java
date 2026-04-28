package org.jeecg.modules.inspection.entity;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum DistributionStatusEnums {


    UNDISTRIBUTED("0", "未下发"),
    ISSUED("1", "已下发");

    private final String value;
    private final String text;

    public static String findByValue(String value) {
        if (StringUtils.isBlank(value)) {
            return StrUtil.EMPTY;
        }

        return Arrays.stream(DistributionStatusEnums.values())
            .filter(typeEnum -> typeEnum.getValue().equals(value))
            .findFirst()
            .map(DistributionStatusEnums::getText)
            .orElse(StrUtil.EMPTY);
    }

}
