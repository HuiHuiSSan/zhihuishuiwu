package org.jeecg.modules.manage.pipeline.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.modules.manage.pipelinepath.entity.PipeLinePath;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: pipe_line_info
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
@Data
@TableName("pipe_line_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="pipe_line_info")
public class PipeLineInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	/**管线类型*/
	@Excel(name = "管线类型", width = 15)
    @Schema(description = "管线类型")
    private java.lang.String pipelineType;
	/**行政区划*/
	@Excel(name = "行政区划", width = 15)
    @Schema(description = "行政区划")
    private java.lang.String region;
	/**设备地址*/
	@Excel(name = "设备地址", width = 15)
    @Schema(description = "设备地址")
    private java.lang.String deviceAddress;
	/**GIS编码*/
	@Excel(name = "GIS编码", width = 15)
    @Schema(description = "GIS编码")
    private java.lang.String gisCode;
	/**管线名称*/
	@Excel(name = "管线名称", width = 15)
    @Schema(description = "管线名称")
    private java.lang.String pipelineName;
	/**管径(mm)*/
	@Excel(name = "管径(mm)", width = 15, dicCode = "pipe_diameter")
    @Dict(dicCode = "pipe_diameter")
    @Schema(description = "管径(mm)")
    private java.lang.String diameter;
	/**管长(m)*/
	@Excel(name = "管长(m)", width = 15)
    @Schema(description = "管长(m)")
    private java.math.BigDecimal length;
	/**铺设时间*/
	@Excel(name = "铺设时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "铺设时间")
    private java.util.Date layingTime;
	/**使用年限(年)*/
	@Excel(name = "使用年限(年)", width = 15)
    @Schema(description = "使用年限(年)")
    private java.lang.Integer serviceLife;
	/**埋设方式*/
	@Excel(name = "埋设方式", width = 15)
    @Schema(description = "埋设方式")
    private java.lang.String burialMethod;
	/**所在街道*/
	@Excel(name = "所在街道", width = 15)
    @Schema(description = "所在街道")
    private java.lang.String street;
	/**起点经度*/
	@Excel(name = "起点经度", width = 15)
    @Schema(description = "起点经度")
    private java.math.BigDecimal startLng;
	/**起点纬度*/
	@Excel(name = "起点纬度", width = 15)
    @Schema(description = "起点纬度")
    private java.math.BigDecimal startLat;
	/**起点高程(m)*/
	@Excel(name = "起点高程(m)", width = 15)
    @Schema(description = "起点高程(m)")
    private java.math.BigDecimal startElevation;
	/**终点经度*/
	@Excel(name = "终点经度", width = 15)
    @Schema(description = "终点经度")
    private java.math.BigDecimal endLng;
	/**终点纬度*/
	@Excel(name = "终点纬度", width = 15)
    @Schema(description = "终点纬度")
    private java.math.BigDecimal endLat;
	/**终点高程(m)*/
	@Excel(name = "终点高程(m)", width = 15)
    @Schema(description = "终点高程(m)")
    private java.math.BigDecimal endElevation;
	/**DMA分区*/
	@Excel(name = "DMA分区", width = 15)
    @Schema(description = "DMA分区")
    private java.lang.String dmaZone;
	/**路径*/
	@Excel(name = "路径", width = 15)
    @Schema(description = "路径")
    @TableField(exist = false)
    private List<PathList> path;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;

    private String pipeColor;
}
