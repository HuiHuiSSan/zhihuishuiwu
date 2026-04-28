package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionDropSubtable;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 巡检项目子表
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
public interface IInspectionDropSubtableService extends IService<InspectionDropSubtable> {

    //根据巡检点id删数据
    int deleteByDropId(String dropId);
}
