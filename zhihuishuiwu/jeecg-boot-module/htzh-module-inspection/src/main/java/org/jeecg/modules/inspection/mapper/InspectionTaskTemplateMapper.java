package org.jeecg.modules.inspection.mapper;

import org.jeecg.modules.inspection.entity.InspectionTaskTemplate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 巡检任务模版
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
public interface InspectionTaskTemplateMapper extends BaseMapper<InspectionTaskTemplate> {

    //修改
    int updateByTask(InspectionTaskTemplate taskTemplate);
}
