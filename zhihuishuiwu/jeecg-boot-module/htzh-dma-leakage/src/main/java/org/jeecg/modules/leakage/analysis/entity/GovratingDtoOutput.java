package org.jeecg.modules.leakage.analysis.entity;


import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 漏损治理评价输出DTO
 */
@Data
public class GovratingDtoOutput implements Serializable {

    private static final long serialVersionUID = 1L;

    //ID
    private String id;

    //漏损编号
    private String leakageNumber;

    //风险来源
    private String riskSource;

    //前端考核表
    private String assessmentForm;

    //关联GIS编号
    private String gisNumber;

    //漏损情况
    private String leakageSituation;

    //漏损原因
    private String leakageReason;

    //治理前日均最小流量
    private BigDecimal beforeTreatmentMinFlow;

    //治理后平均最小流量
    private BigDecimal afterTreatmentMinFlow;

    //治理结果评价
    private String treatmentResult;

    //建议措施
    private String suggestedMeasures;

    //核查时间
    private LocalDateTime verificationTime;

    //核查人
    private String verifier;

    //DMA分区名称
    private String dmaPartitionName;

    //创建时间
    private LocalDateTime createTime;

    //更新时间
    private LocalDateTime updateTime;
} 