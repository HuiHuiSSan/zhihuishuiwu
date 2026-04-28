package org.jeecg.modules.leakage.analysis.entity;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 16:29 2025/7/18
 * @Modifeied By:
 */

import lombok.Data;
import java.io.Serializable;

@Data
public class DmaSituationDtoInput implements Serializable {
    // DMA分区ID
    private String dmaInfoId;

    // 时间类型 1-日 2-月
    private Integer timeType;

    // 查询时间
    private String queryTime;
}