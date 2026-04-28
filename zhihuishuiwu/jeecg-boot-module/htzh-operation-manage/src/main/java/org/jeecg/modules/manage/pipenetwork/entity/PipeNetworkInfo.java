package org.jeecg.modules.manage.pipenetwork.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: pipe_network_info
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
@Data
@TableName("pipe_network_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="pipe_network_info")
public class PipeNetworkInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	/**资产类型*/
	@Excel(name = "资产类型", width = 15)
    @Schema(description = "资产类型")
    @Dict(dicCode = "pipe_network_type")
    private java.lang.String assetType;
	/**行政区划*/
	@Excel(name = "行政区划", width = 15)
    @Schema(description = "行政区划")
    private java.lang.String region;
	/**GIS编码*/
	@Excel(name = "GIS编码", width = 15)
    @Schema(description = "GIS编码")
    private java.lang.String gisCode;
	/**分类码*/
	@Excel(name = "分类码", width = 15)
    @Schema(description = "分类码")
    private java.lang.String categoryCode;
	/**所在道路*/
	@Excel(name = "所在道路", width = 15)
    @Schema(description = "所在道路")
    private java.lang.String roadName;
	/**地面高程(m)*/
	@Excel(name = "地面高程(m)", width = 15)
    @Schema(description = "地面高程(m)")
    private java.math.BigDecimal groundElevation;
	/**管材*/
	@Excel(name = "管材", width = 15)
    @Schema(description = "管材")
    private java.lang.String pipeMaterial;
	/**口径(mm)*/
	@Excel(name = "口径(mm)", width = 15)
    @Schema(description = "口径(mm)")
    private java.math.BigDecimal diameter;
	/**高程(m)*/
	@Excel(name = "高程(m)", width = 15)
    @Schema(description = "高程(m)")
    private java.math.BigDecimal elevation;
	/**埋深(m)*/
	@Excel(name = "埋深(m)", width = 15)
    @Schema(description = "埋深(m)")
    private java.math.BigDecimal burialDepth;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private java.math.BigDecimal longitude;
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private java.math.BigDecimal latitude;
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
}
