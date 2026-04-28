package org.jeecg.modules.leakage.analysis.entity;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class TotalScoreDtoOutput implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Excel(name = "序号", width = 10)
    private String id;
    
    @Excel(name = "区域名称", width = 15)
    private String regionName;
    
    // 总分差率<5%的统计
    @Excel(name = "总分差率<5%的关联DMA分区数", width = 20)
    private Integer countBelow5;
    @Excel(name = "总分差率<5%的占比", width = 15)
    private String percentBelow5;
    @Excel(name = "总分差率<5%的平均总分差率", width = 20)
    private BigDecimal avgTotalScoreRateBelow5;
    @Excel(name = "总分差率<5%的平均日供水量", width = 20)
    private BigDecimal avgDailySupplyBelow5;
    @Excel(name = "总分差率<5%的平均日售水量", width = 20)
    private BigDecimal avgDailySellBelow5;
    @Excel(name = "总分差率<5%的累计供水量", width = 20)
    private BigDecimal totalSupplyBelow5;
    @Excel(name = "总分差率<5%的累计售水量", width = 20)
    private BigDecimal totalSellBelow5;
    
    // 5%≤总分差率<10%的统计
    @Excel(name = "5%≤总分差率<10%的关联DMA分区数", width = 20)
    private Integer count5to10;
    @Excel(name = "5%≤总分差率<10%的占比", width = 20)
    private String percent5to10;
    @Excel(name = "5%≤总分差率<10%的平均总分差率", width = 20)
    private BigDecimal avgTotalScoreRate5to10;
    @Excel(name = "5%≤总分差率<10%的平均日供水量", width = 20)
    private BigDecimal avgDailySupply5to10;
    @Excel(name = "5%≤总分差率<10%的平均日售水量", width = 20)
    private BigDecimal avgDailySell5to10;
    @Excel(name = "5%≤总分差率<10%的累计供水量", width = 20)
    private BigDecimal totalSupply5to10;
    @Excel(name = "5%≤总分差率<10%的累计售水量", width = 20)
    private BigDecimal totalSell5to10;
    
    // 10%≤总分差率<20%的统计
    @Excel(name = "10%≤总分差率<20%的关联DMA分区数", width = 20)
    private Integer count10to20;
    @Excel(name = "10%≤总分差率<20%的占比", width = 20)
    private String percent10to20;
    @Excel(name = "10%≤总分差率<20%的平均总分差率", width = 20)
    private BigDecimal avgTotalScoreRate10to20;
    @Excel(name = "10%≤总分差率<20%的平均日供水量", width = 20)
    private BigDecimal avgDailySupply10to20;
    @Excel(name = "10%≤总分差率<20%的平均日售水量", width = 20)
    private BigDecimal avgDailySell10to20;
    @Excel(name = "10%≤总分差率<20%的累计供水量", width = 20)
    private BigDecimal totalSupply10to20;
    @Excel(name = "10%≤总分差率<20%的累计售水量", width = 20)
    private BigDecimal totalSell10to20;
    
    // 20%≤总分差率<50%的统计
    @Excel(name = "20%≤总分差率<50%的关联DMA分区数", width = 20)
    private Integer count20to50;
    @Excel(name = "20%≤总分差率<50%的占比", width = 20)
    private String percent20to50;
    @Excel(name = "20%≤总分差率<50%的平均总分差率", width = 20)
    private BigDecimal avgTotalScoreRate20to50;
    @Excel(name = "20%≤总分差率<50%的平均日供水量", width = 20)
    private BigDecimal avgDailySupply20to50;
    @Excel(name = "20%≤总分差率<50%的平均日售水量", width = 20)
    private BigDecimal avgDailySell20to50;
    @Excel(name = "20%≤总分差率<50%的累计供水量", width = 20)
    private BigDecimal totalSupply20to50;
    @Excel(name = "20%≤总分差率<50%的累计售水量", width = 20)
    private BigDecimal totalSell20to50;
    
    // 总分差率≥50%的统计
    @Excel(name = "总分差率≥50%的关联DMA分区数", width = 20)
    private Integer countAbove50;
    @Excel(name = "总分差率≥50%的占比", width = 20)
    private String percentAbove50;
    @Excel(name = "总分差率≥50%的平均总分差率", width = 20)
    private BigDecimal avgTotalScoreRateAbove50;
    @Excel(name = "总分差率≥50%的平均日供水量", width = 20)
    private BigDecimal avgDailySupplyAbove50;
    @Excel(name = "总分差率≥50%的平均日售水量", width = 20)
    private BigDecimal avgDailySellAbove50;
    @Excel(name = "总分差率≥50%的累计供水量", width = 20)
    private BigDecimal totalSupplyAbove50;
    @Excel(name = "总分差率≥50%的累计售水量", width = 20)
    private BigDecimal totalSellAbove50;
} 