package org.jeecg.modules.leakage.analysis.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class FlowCountDtoOutput {

    @Excel(name = "DMA分区", width = 15)
    private String dmaPartitionName; // DMA分区名称

    @Excel(name = "归属组织", width = 15)
    private String belongOrganization; // 归属组织

    @Excel(name = "黄色预警评估值", width = 15)
    private BigDecimal yellowWarningValue; // 黄色预警评估值

    @Excel(name = "红色报警评估值", width = 15)
    private BigDecimal redAlarmValue; // 红色报警评估值
    
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "查询时间", width = 15,format = "yyyy-MM-dd")
    private Date queryTime; // 查询时间

    @Excel(name = "突增安全范围", width = 15)
    private String surgeSecurityRange; // 突增安全范围

    @Excel(name = "实际持续时长（分）", width = 15)
    private Integer actualDurationMinutes; // 实际持续时长（分）

    @Excel(name = "最小流量评价", width = 15)
    private String minFlowEvaluation; // 最小流量评价
} 