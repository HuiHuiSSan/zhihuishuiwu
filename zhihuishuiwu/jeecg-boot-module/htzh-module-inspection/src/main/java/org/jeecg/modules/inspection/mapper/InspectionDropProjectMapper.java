package org.jeecg.modules.inspection.mapper;

import org.jeecg.modules.inspection.entity.InspectionDropProject;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: 巡检子项目
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
public interface InspectionDropProjectMapper extends BaseMapper<InspectionDropProject> {

    List<InspectionDropProject> getDataList(InspectionDropProject inspectionDropProject);

    //根据项目id删数据
    int deleteByProjectId(String projectId);

}
