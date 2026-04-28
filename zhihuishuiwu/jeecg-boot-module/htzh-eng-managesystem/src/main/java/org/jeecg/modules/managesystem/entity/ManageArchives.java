package org.jeecg.modules.managesystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * @Description: 工程档案
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
@Data
@TableName("manage_archives")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="档案管理")
public class ManageArchives implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private String id;

	/**类型*/
	@Excel(name = "档案类型", width = 15)
    @Schema(description = "档案类型")
    private String manageType;

	/**创建人*/
    @Schema(description = "创建人")
    private String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private LocalDate createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private LocalDate updateTime;
	/**删除状态 0 未删除 1 已删除*/
	@Excel(name = "删除状态 0 未删除 1 已删除", width = 15)
    @Schema(description = "删除状态 0 未删除 1 已删除")
    private String delFlag;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private String remark;
    @TableField(exist = false)
    private List<TFiles> filesList;
    @TableField(exist = false)
    private List<TFiles> imagesList;
    @Schema(description = "项目编号")
    private String projectCode;


}
