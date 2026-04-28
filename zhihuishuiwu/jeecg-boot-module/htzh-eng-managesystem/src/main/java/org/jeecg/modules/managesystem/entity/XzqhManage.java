package org.jeecg.modules.managesystem.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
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
 * @Description: 行政区划表
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
@Data
@TableName("xzqh_manage")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="行政区划表")
public class XzqhManage implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.Long id;
	/**父级id*/
	@Excel(name = "父级id", width = 15)
    @Schema(description = "父级id")
    private java.lang.Integer parentId;
	/**祖级列表*/
	@Excel(name = "祖级列表", width = 15)
    @Schema(description = "祖级列表")
    private java.lang.String ancestors;
	/**行政区域名称*/
	@Excel(name = "行政区域名称", width = 15)
    @Schema(description = "行政区域名称")
    private java.lang.String xzqhName;
	/**行政区域编码*/
	@Excel(name = "行政区域编码", width = 15)
    @Schema(description = "行政区域编码")
    private java.lang.String xzqhCode;
	/**级别*/
	@Excel(name = "级别", width = 15)
    @Schema(description = "级别")
    private java.lang.String level;
	/**显示排序*/
	@Excel(name = "显示排序", width = 15)
    @Schema(description = "显示排序")
    private java.lang.Long orderNum;
	/**父级部门名称*/
	@Excel(name = "父级部门名称", width = 15)
    @Schema(description = "父级部门名称")
    private java.lang.String parentName;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;
	/**删除状态 0 未删除 1 已删除*/
	@Excel(name = "删除状态 0 未删除 1 已删除", width = 15)
    @Schema(description = "删除状态 0 未删除 1 已删除")
    @TableLogic
    private java.lang.String delFlag;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;


    /** 子部门 */
    private List<XzqhManage> children = new ArrayList<XzqhManage>();

    private Integer num;
}
