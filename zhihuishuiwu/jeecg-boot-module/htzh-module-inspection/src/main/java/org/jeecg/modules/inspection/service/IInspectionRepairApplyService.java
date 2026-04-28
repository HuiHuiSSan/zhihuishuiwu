package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionRepairApply;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 维修申请
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
public interface IInspectionRepairApplyService extends IService<InspectionRepairApply> {

    /**
     * 转维修工单
     *
     * @param apply 维修申请
     * @return 是否成功转维修
     */
    int transferRepair(InspectionRepairApply apply);
}
