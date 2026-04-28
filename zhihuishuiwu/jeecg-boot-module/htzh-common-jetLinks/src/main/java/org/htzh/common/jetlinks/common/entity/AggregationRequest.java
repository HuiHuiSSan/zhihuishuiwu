package org.htzh.common.jetlinks.common.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AggregationRequest {//不提供filter属性，因为其包含了嵌套的属性Terms使用时亦避免使用filter即可
    //时间间隔
    //为空时,不按时间分组
    @Schema(description = "间隔,如: 1d", type = "string", defaultValue = "1d")
    Interval interval;

    //时间格式
    @Schema(defaultValue = "时间格式,如:yyyy-MM-dd", description = "yyyy-MM-dd")
    String format;

    @Schema(description = "时间从,如: 2020-09-01 00:00:00,支持表达式: now-1d")
    String from;

    @Schema(description = "时间到,如: 2020-09-30 00:00:00,支持表达式: now-1d")
    String to;

    @Schema(description = "数量限制")
    Integer limit;


}