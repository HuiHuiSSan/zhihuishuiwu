package org.jeecg.modules.inspection.mapper;

import org.jeecg.modules.inspection.entity.InspectionDrop;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 巡检点
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
public interface InspectionDropMapper extends BaseMapper<InspectionDrop> {

    //根据id查询详情
    InspectionDrop getDataById(String id);

}
