package org.jeecg.modules.leakage.analysis.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 16:36 2025/7/16
 * @Modifeied By:
 */

@Data
public class NrwReportDtoInput {

    private String timeType;

    private String queryTime; // 查询时间

    private Integer pageNo; // 页码

    private Integer pageSize; // 每页大小

    private String dmaInfoId;
}
