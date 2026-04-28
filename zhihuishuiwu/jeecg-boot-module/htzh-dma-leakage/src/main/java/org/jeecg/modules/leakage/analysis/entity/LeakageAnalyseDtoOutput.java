package org.jeecg.modules.leakage.analysis.entity;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 漏损分析输出结果
 */
@Data
public class LeakageAnalyseDtoOutput implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Excel(name = "序号", width = 10)
    private String id;
    
    @Excel(name = "DMA分区名称", width = 20)
    private String dmaPartitionName;
    
    @Excel(name = "归属组织", width = 20)
    private String belongOrganization;
    
    @Excel(name = "供水量", width = 15)
    private BigDecimal waterSupply;
    
    // 用水量相关
    @Excel(name = "总用水量", width = 15)
    private BigDecimal totalWaterConsumption;
    
    @Excel(name = "收益水量", width = 15)
    private BigDecimal revenueWater;
    
    @Excel(name = "免费用水", width = 15)
    private BigDecimal freeWater;
    
    // 漏损水量相关
    @Excel(name = "总漏损量", width = 15)
    private BigDecimal totalLeakage;
    
    @Excel(name = "明漏/暗漏", width = 15)
    private BigDecimal visibleHiddenLeakage;
    
    @Excel(name = "其他漏损量", width = 15)
    private BigDecimal otherLeakage;
    
    @Excel(name = "漏损率", width = 15)
    private BigDecimal leakageRate;
    
    @Excel(name = "查询时间", width = 20)
    private Date queryTime;
} 