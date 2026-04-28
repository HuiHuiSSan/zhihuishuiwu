package org.jeecg.modules.leakage.analysis.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 15:30 2025/7/15
 * @Modifeied By:
 */

@Data
public class MinFlowDtoOutput {

    private String dmaInfoId;

    //dma分区名
    private String partitionName;

    //设备地址
    private String deviceAddr;

    //平均流量
    private BigDecimal avgFlow;

    //夜间流量小时区间
    private String hourInterval;

    //数据
    private Map<String,Object> minFlowList;
}
