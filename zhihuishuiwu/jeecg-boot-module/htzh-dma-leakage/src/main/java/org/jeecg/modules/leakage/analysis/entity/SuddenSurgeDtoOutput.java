package org.jeecg.modules.leakage.analysis.entity;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 17:23 2025/7/18
 * @Modifeied By:
 */

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class SuddenSurgeDtoOutput implements Serializable {
    // 序号
    private Integer index;

    // 突增发生时间
    private String surgeTime;

    // 设备地址
    private String deviceAddr;

    // 归属DMA分区
    private String dmaName;

    // 管线GIS编号
    private String gisNumber;

    // 近7日平均值(m3/h)
    private BigDecimal avg7Days;

    // 报警级别
    private String alarmLevel;
}