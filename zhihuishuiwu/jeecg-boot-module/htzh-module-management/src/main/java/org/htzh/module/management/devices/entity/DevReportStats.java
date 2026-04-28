package org.htzh.module.management.devices.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DevReportStats {

    /**行政区划*/
    @Schema(description = "行政区划")
    private java.lang.String region;

    /**设备厂家*/
    @Dict(dicCode = "equipment_manufacturer")
    @Schema(description = "设备厂家")
    private java.lang.String manufacturer;

    /**接入数量*/
    @Schema(description = "接入数量")
    private java.lang.Long total;

    /**正常上报*/
    @Schema(description = "正常上报")
    private java.lang.Long normal;

    /**未上报*/
    @Schema(description = "未上报")
    private java.lang.Long notReported;

    /**未激活*/
    @Schema(description = "未激活")
    private java.lang.Long notActivated;

    /**上报率*/
    @Schema(description = "上报率")
    private java.lang.Long reportRate;


}
