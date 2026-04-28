package org.jeecg.modules.leakage.analysis.entity;


import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 总分量差报表查询出参
 */
@Data
public class TotalCompDtoOutPut implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    //DMA分区名称
    private String partitionName;

    //DMA分区类别
    private String partitionType;

    //所属组织
    private String orgName;

    //每日总分量差数据
    private Map<String, BigDecimal> dailyDiffData;

} 