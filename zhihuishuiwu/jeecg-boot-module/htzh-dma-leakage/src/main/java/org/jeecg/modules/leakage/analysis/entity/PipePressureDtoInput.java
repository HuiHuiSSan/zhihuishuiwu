package org.jeecg.modules.leakage.analysis.entity;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 17:42 2025/7/18
 * @Modifeied By:
 */

import lombok.Data;
import java.io.Serializable;

@Data
public class PipePressureDtoInput implements Serializable {
    // DMA分区ID
    private String dmaInfoId;
}