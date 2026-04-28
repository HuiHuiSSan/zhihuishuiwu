package org.jeecg.modules.inspection.mapper;

import org.jeecg.modules.inspection.entity.InspectionRouteSubtable;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: 巡检路线子表
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
public interface InspectionRouteSubtableMapper extends BaseMapper<InspectionRouteSubtable> {

    List<InspectionRouteSubtable> getDataList(InspectionRouteSubtable inspectionRouteSubtable);

    //根据路线id删数据
    int deleteByRouteId(String routeId);

}
