package org.jeecg.modules.leakage.analysis.entity;

import lombok.Data;

import java.util.Date;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 15:26 2025/7/15
 * @Modifeied By:
 */

@Data
public class MinFlowDtoInput {

    private String dmaInfoId;

    private String startTime;

    private String endTime;

    private String timeType;
}
