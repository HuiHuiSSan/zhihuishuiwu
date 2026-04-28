package org.jeecg.modules.manage.projectdevice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;

/**
 * @Description: 工程历史数据查询参数
 * @Author: jeecg-boot
 * @Date: 2025-10-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ProjectHistoryQueryParam extends CommonRequestParam {
    
    /**
     * 工程ID
     */
    private String projectId;
    
}

