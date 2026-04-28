package org.jeecg.modules.leakage.analysis.entity;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 17:21 2025/7/18
 * @Modifeied By:
 */

import lombok.Data;
import java.io.Serializable;

@Data
public class SuddenSurgeDtoInput implements Serializable {
    // DMA分区ID
    private String dmaInfoId;

    // 查询时间
    private String queryTime;

    // 页码
    private Integer pageNo;

    // 每页条数
    private Integer pageSize;
}