package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionWaitRepair;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 维修等待记录单
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
public interface IInspectionWaitRepairService extends IService<InspectionWaitRepair> {

    /**
     * 派发指定人员
     *
     * @param waitRepair 维修等待记录单
     * @return 是否派发成功
     */
    int distributeWorkOrder(InspectionWaitRepair waitRepair);

    InspectionWaitRepair getById(String id);
}