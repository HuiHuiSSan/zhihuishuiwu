package org.jeecg.modules.leakage.analysis.entity;


import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 总分量差报表查询入参
 */
@Data
public class TotalCompDtoInput implements Serializable {

    private static final long serialVersionUID = 1;
    private String dmaInfoId;

    //总分量差最小值
    private BigDecimal minDiff;

    //总分量差最大值
    private BigDecimal maxDiff;

    //开始日期
    private String startDate;

    //结束日期
    private String endDate;


    private Integer pageNo =1 ;
    private Integer pageSize = 20;
} 