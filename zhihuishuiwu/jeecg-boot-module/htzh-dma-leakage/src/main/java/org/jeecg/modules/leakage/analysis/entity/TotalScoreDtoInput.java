package org.jeecg.modules.leakage.analysis.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class TotalScoreDtoInput implements Serializable {
    private static final long serialVersionUID = 1L;
    // DMA分区ID
    private String dmaInfoId;
    // 区域ID（可选）
    private String regionId;
    // 时间类型 1=日 2=月
    private Integer timeType;
    // 查询时间（yyyy-MM-dd 或 yyyy-MM）
    private String queryTime;
    // 分页
    private Integer pageNo = 1;
    private Integer pageSize = 10;
} 