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
 * @Description: 片区-行政区划关联（一个片区可关联多个行政区划）
 * @Author: jeecg-boot
 * @Date: 2025-02
 */
@Data
@TableName("service_area_region")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "片区-行政区划关联")
public class ServiceAreaRegion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "片区ID")
    private String areaId;

    @Schema(description = "行政区划编码（如省市区完整编码）")
    private String regionCode;

    /** 行政区划别名，逗号分隔，如：XX镇,XX街道，用于工单描述关键字匹配 */
    @Schema(description = "行政区划别名(镇/街道等)")
    private String regionNames;

    @Schema(description = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;
}
