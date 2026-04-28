package org.jeecg.modules.managesystem.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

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
 * @Description: 进度管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Data
@TableName("progress_management")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="进度管理")
public class ProgressManagement implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
	/**节点名称*/
	@Excel(name = "节点名称", width = 15)
    @Schema(description = "节点名称")
    private java.lang.String nodeName;
	/**节点完成日期*/
	@Excel(name = "节点完成日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "节点完成日期")
    private java.util.Date nodeCompletionDate;
	/**节点完成内容*/
	@Excel(name = "节点完成内容", width = 15)
    @Schema(description = "节点完成内容")
    private java.lang.String nodeCompletionContent;
	/**是否延期*/
	@Excel(name = "是否延期", width = 15)
    @Schema(description = "是否延期")
    private java.lang.String postponed;
	/**进度状态*/
	@Excel(name = "是否延期", width = 15)
    @Schema(description = "是否延期")
    private java.lang.String postponedText;
    /**进度状态*/
    @Excel(name = "进度状态", width = 15)
    @Schema(description = "是否延期")
    private java.lang.String progressStatus;
    /**进度状态*/
    @Excel(name = "项目编号", width = 15)
    @Schema(description = "项目编号")
    private java.lang.String projectCode;
    private List<TFiles> tFilesList;




}
