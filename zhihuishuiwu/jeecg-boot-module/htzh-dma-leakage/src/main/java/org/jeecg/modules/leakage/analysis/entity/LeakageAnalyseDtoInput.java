package org.jeecg.modules.leakage.analysis.entity;

import lombok.Data;
import java.io.Serializable;

/**
 * 漏损分析输入参数
 */
@Data
public class LeakageAnalyseDtoInput implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * DMA分区ID
     */
    private String dmaInfoId;
    
    /**
     * 时间类型：1-日，2-月
     */
    private Integer timeType;
    
    /**
     * 查询时间
     */
    private String queryTime;
    
    /**
     * 页码
     */
    private Integer pageNo;
    
    /**
     * 每页大小
     */
    private Integer pageSize;
} 