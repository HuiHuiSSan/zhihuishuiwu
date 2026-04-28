package org.jeecg.modules.manage.workorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 热线常用故障描述模板
 * @Author: jeecg-boot
 * @Date: 2025-11-10
 * @Version: V1.0
 */
@Data
@TableName("hotline_issue_template")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "热线常用故障描述模板")
public class HotlineIssueTemplate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    /** 模板编码 */
    @Schema(description = "模板编码")
    private String templateCode;

    /** 模板内容 */
    @Schema(description = "模板内容")
    private String templateText;

    /** 启用状态 1-启用 0-停用 */
    @Schema(description = "启用状态 1-启用 0-停用")
    private String status;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sortOrder;

    /** 创建人 */
    @Schema(description = "创建人")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    /** 更新人 */
    @Schema(description = "更新人")
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updateTime;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private String sysOrgCode;
}


