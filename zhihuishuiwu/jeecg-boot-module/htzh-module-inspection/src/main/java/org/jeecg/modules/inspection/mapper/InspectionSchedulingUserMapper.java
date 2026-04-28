package org.jeecg.modules.inspection.mapper;

import org.jeecg.modules.inspection.entity.InspectionSchedulingUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: 排班管理子表
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
public interface InspectionSchedulingUserMapper extends BaseMapper<InspectionSchedulingUser> {

    List<InspectionSchedulingUser> getDataList(InspectionSchedulingUser inspectionSchedulingUser);

    //根据主表id删数据
    int deleteBySchedulingId(String schedulingId);

}
