package org.jeecg.modules.leakage.analysis.entity;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 17:34 2025/7/18
 * @Modifeied By:
 */

import lombok.Data;
import java.io.Serializable;

@Data
public class DevicePressureDtoInput implements Serializable {
    // 开始时间（yyyy-MM-dd）
    private String startTime;

    // 结束时间（yyyy-MM-dd）
    private String endTime;

    // 设备ID
    private String deviceId;
}