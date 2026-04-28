package org.jeecg.modules.leakage.analysis.entity;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 17:43 2025/7/18
 * @Modifeied By:
 */

import lombok.Data;
import java.io.Serializable;

@Data
public class PipePressureDtoOutput implements Serializable {
    // 设备id
    private String deviceId;

    // 设备地址
    private String deviceAddr;

    // 设备压力
    private String devicePressure;
}