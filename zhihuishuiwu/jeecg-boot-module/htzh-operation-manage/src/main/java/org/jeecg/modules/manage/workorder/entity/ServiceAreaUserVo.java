package org.jeecg.modules.manage.workorder.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 片区负责人列表 VO（含用户姓名）
 */
@Data
@Schema(description = "片区负责人VO")
public class ServiceAreaUserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    private String id;

    @Schema(description = "片区ID")
    private String areaId;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "真实姓名")
    private String realname;

    @Schema(description = "手机号")
    private String phone;
}
