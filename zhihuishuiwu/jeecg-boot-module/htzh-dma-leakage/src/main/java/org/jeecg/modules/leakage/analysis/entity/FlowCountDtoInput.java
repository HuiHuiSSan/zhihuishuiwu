package org.jeecg.modules.leakage.analysis.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

/**
 * @Author: chenqp
 * @Description 流量统计查询入参
 * @Date: Created in 15:26 2025/7/15
 * @Modifeied By:
 */

@Data
public class FlowCountDtoInput {
    
    private String dmaPartitionId; // DMA分区ID
    
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date queryTime; // 查询时间
    
    private String timeType; // 7days, 1month, 3months
    
    private Integer pageNo; // 页码
    
    private Integer pageSize; // 每页大小
} 