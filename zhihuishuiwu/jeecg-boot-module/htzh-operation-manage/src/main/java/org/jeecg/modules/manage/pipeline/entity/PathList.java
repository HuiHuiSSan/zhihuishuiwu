package org.jeecg.modules.manage.pipeline.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 15:18 2025/7/8
 * @Modifeied By:
 */
@Data
public class PathList {

    private java.math.BigDecimal lat;
    /**经度*/
    private java.math.BigDecimal lng;
    /**排序*/
    private java.lang.String sort;
}
