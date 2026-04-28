package org.jeecg.modules.leakage.analysis.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 16:37 2025/7/16
 * @Modifeied By:
 */

@Data
public class NrwReportDtoOutput {



    private String dmaInfoId;

    //dma分区名
    @Excel(name = "DMA名称", width = 15)
    private String partitionName;

    //dma分区类型
    @Excel(name = "DMA类别", width = 15)
    private String partitionType;

    //运营时间
    @Excel(name = "运营时间", width = 15,format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date operationTime;

    // 归属组织
    @Excel(name = "归属组织", width = 15)
    private String belongOrganization;


    @Excel(name = "日期", width = 15,format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date dateTime;

    //供水量
    @Excel(name = "供水量", width = 15)
    private BigDecimal  waterSupply;

    //售水量
    @Excel(name = "售水量", width = 15)
    private BigDecimal waterSelling;
}
