package org.jeecg.modules.leakage.analysis.entity;


import lombok.Data;

import java.io.Serializable;

/**
 * 漏损治理评价输入DTO
 */
@Data
public class GovratingDtoInput implements Serializable {

    private static final long serialVersionUID = 1L;

    //DMA分区ID
    private String dmaInfoId;

    //查询时间
    private String queryTime;

    //页码
    private Integer pageNo ;

    //每页大小
    private Integer pageSize ;
} 