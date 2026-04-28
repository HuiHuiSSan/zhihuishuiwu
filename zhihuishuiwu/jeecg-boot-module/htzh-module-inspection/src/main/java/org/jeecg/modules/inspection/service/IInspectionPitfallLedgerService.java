package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionPitfallLedger;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 隐患台账
 * @Author: jeecg-boot
 * @Date:   2025-07-16
 * @Version: V1.0
 */
public interface IInspectionPitfallLedgerService extends IService<InspectionPitfallLedger> {

    /**
     * 转维修工单
     *
     * @param ledger 隐患台账
     * @return 是否成功转维修
     */
    int transferRepair(InspectionPitfallLedger ledger);
}
