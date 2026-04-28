package org.htzh.common.jetlinks.common.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.htzh.common.jetlinks.common.enums.Aggregation;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DevicePropertyAggregation {
    @Schema(description = "属性ID")
    @NotBlank
    private String property; //要聚合的字段

    @Schema(description = "别名,默认和property一致")
    private String alias; //别名

    @Schema(description = "聚合方式,支持(count,sum,max,min,avg)", type = "string")
    @NotNull
    private Aggregation agg; //聚合函数

    @Schema(description = "聚合结果的数值精度")
    Integer scale;


}