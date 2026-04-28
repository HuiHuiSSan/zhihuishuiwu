package org.jeecg.modules.leakage.dmainfo.entity;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: leakage_dma_info
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
@Data
@TableName(value ="leakage_dma_info", autoResultMap = true)
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="leakage_dma_info")
public class LeakageDmaInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
    /**分区编码*/
    @Excel(name = "分区编码", width = 15)
    @Schema(description = "分区编码")
    private java.lang.String partitionCode;
    /**分区名称*/
    @Excel(name = "分区名称", width = 15)
    @Schema(description = "分区名称")
    private java.lang.String partitionName;
    /**行政区划*/
    @Excel(name = "行政区划", width = 15)
    @Schema(description = "行政区划")
    private java.lang.String administrativeDivision;
    /**归属组织*/
    @Excel(name = "归属组织", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @Schema(description = "归属组织")
    private java.lang.String organization;
    /**分区类型*/
    @Excel(name = "分区类型", width = 15, dicCode = "partition_type")
    @Dict(dicCode = "partition_type")
    @Schema(description = "分区类型")
    private java.lang.String partitionType;
    /**分区级别*/
    @Excel(name = "分区级别", width = 15)
    @Schema(description = "分区级别")
    private java.lang.String partitionLevel;
    /**区域面积（万亩）*/
    @Excel(name = "区域面积（万亩）", width = 15)
    @Schema(description = "区域面积（万亩）")
    private java.math.BigDecimal areaAcreage;
    /**管网总长（km）*/
    @Excel(name = "管网总长（km）", width = 15)
    @Schema(description = "管网总长（km）")
    private java.math.BigDecimal pipelineLengthKm;
    /**虚拟分区*/
    @Excel(name = "虚拟分区", width = 15, dicCode = "yes_no")
    @Dict(dicCode = "yes_no")
    @Schema(description = "虚拟分区")
    private java.lang.String isVirtual;
    /**用户总数*/
    @Excel(name = "用户总数", width = 15)
    @Schema(description = "用户总数")
    private java.lang.Integer userTotal;
    /**状态(0禁用，1启用)*/
    @Excel(name = "状态", width = 15, dicCode = "valid_status")
    @Dict(dicCode = "valid_status")
    @Schema(description = "状态")
    private java.lang.String status;
    /**分区坐标集*/
    @Excel(name = "分区坐标集", width = 15)
    @Schema(description = "分区坐标集")
    @TableField(value = "map_coor", typeHandler = JacksonTypeHandler.class)
    private List<Map<String,Object>> mapCoor;
    /**负责人*/
    @Excel(name = "负责人", width = 15)
    @Schema(description = "负责人")
    private java.lang.String chargePerson;
    /**分区图片*/
    @Excel(name = "分区图片", width = 15)
    @Schema(description = "分区图片")
    private java.lang.String images;
    /**创建时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
    /**更新时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;
    /**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
    /**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
    /**父DMAid*/
    @Excel(name = "父DMAid", width = 15)
    @Schema(description = "父DMAid")
    private java.lang.String parentDmaId;

    /**父分区名称*/
    @TableField(exist = false)
    @Schema(description = "父分区名称")
    private java.lang.String parentDmaName;

    /**子分区列表*/
    @TableField(exist = false)
    @Schema(description = "子分区列表")
    private List<LeakageDmaInfo> children;

    @TableField(exist = false)
    private List<String> projectDeviceId;



    @TableField(exist = false)
    private List<String> partitionLevelList;

}