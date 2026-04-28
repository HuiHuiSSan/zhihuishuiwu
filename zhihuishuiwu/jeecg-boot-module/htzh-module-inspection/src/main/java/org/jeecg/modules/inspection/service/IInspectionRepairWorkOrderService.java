package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 维修工单
 * @Author: jeecg-boot
 * @Date:   2025-07-22
 * @Version: V1.0
 */
public interface IInspectionRepairWorkOrderService extends IService<InspectionRepairWorkOrder> {

    //结束维修
    int endRepair(InspectionRepairWorkOrder workOrder);

    //提交验收
    int submitCheck(InspectionRepairWorkOrder workOrder);
}
