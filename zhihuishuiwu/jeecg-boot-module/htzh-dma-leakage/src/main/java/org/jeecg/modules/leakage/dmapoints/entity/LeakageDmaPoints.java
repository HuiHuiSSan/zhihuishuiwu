package org.jeecg.modules.leakage.dmapoints.entity;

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
 * @Description: leakage_dma_points
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
@Data
@TableName("leakage_dma_points")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="leakage_dma_points")
public class LeakageDmaPoints implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	/**漏点编号*/
	@Excel(name = "漏点编号", width = 15)
    @Schema(description = "漏点编号")
    private java.lang.String leakPointCode;
	/**漏点名称*/
	@Excel(name = "漏点名称", width = 15)
    @Schema(description = "漏点名称")
    private java.lang.String leakPointName;
	/**发生次数*/
	@Excel(name = "发生次数", width = 15)
    @Schema(description = "发生次数")
    private java.lang.Integer occurrenceCount;
	/**漏点类型*/
	@Excel(name = "漏点类型", width = 15)
    @Schema(description = "漏点类型")
    private java.lang.String leakType;
	/**总漏水量（m³）*/
	@Excel(name = "总漏水量（m³）", width = 15)
    @Schema(description = "总漏水量（m³）")
    private java.math.BigDecimal totalLeakVolume;
	/**GIS管道编号*/
	@Excel(name = "GIS管道编号", width = 15)
    @Schema(description = "GIS管道编号")
    private java.lang.String gisPipelineCode;
	/**DMA分区*/
	@Excel(name = "DMA分区", width = 15)
    @Schema(description = "DMA分区")
    @Dict(dictTable = "leakage_dma_info", dicText = "partition_name", dicCode = "id")
    private java.lang.String dmaInfoId;
	/**最近漏损时间*/
	@Excel(name = "最近漏损时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "最近漏损时间")
    private java.util.Date latestLeakTime;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private java.math.BigDecimal longitude;
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private java.math.BigDecimal latitude;
	/**漏损风险等级*/
	@Excel(name = "漏损风险等级", width = 15)
    @Schema(description = "漏损风险等级")
    @Dict(dicCode = "leak_risk")
    private java.lang.String leakRiskLevel;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remarks;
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
}
