package org.jeecg.modules.inspection.mapper;

import org.jeecg.modules.inspection.entity.InspectionDropSubtable;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: 巡检项目子表
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
public interface InspectionDropSubtableMapper extends BaseMapper<InspectionDropSubtable> {

    List<InspectionDropSubtable> getDataList(InspectionDropSubtable inspectionDropSubtable);

    //根据巡检点id删数据
    int deleteByDropId(String dropId);
}
