package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionDrop;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 巡检点
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
public interface IInspectionDropService extends IService<InspectionDrop> {

    /**
     * 查询巡查点---主键id
     *
     * @param id 主键
     * @return 巡查点
     */
    InspectionDrop getDataById(String id);

}
