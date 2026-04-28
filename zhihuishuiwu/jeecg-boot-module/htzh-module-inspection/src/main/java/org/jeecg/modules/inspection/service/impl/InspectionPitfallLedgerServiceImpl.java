package org.jeecg.modules.inspection.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.inspection.entity.InspectionPitfallLedger;
import org.jeecg.modules.inspection.entity.InspectionWaitRepair;
import org.jeecg.modules.inspection.entity.TaskStatusEnums;
import org.jeecg.modules.inspection.mapper.InspectionPitfallLedgerMapper;
import org.jeecg.modules.inspection.mapper.InspectionWaitRepairMapper;
import org.jeecg.modules.inspection.service.IInspectionPitfallLedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Date;

/**
 * @Description: 隐患台账
 * @Author: jeecg-boot
 * @Date:   2025-07-16
 * @Version: V1.0
 */
@Service
@Slf4j
public class InspectionPitfallLedgerServiceImpl extends ServiceImpl<InspectionPitfallLedgerMapper, InspectionPitfallLedger> implements IInspectionPitfallLedgerService {

    @Autowired
    private InspectionWaitRepairMapper waitRepairMapper;

    /**
     * 转维修工单
     *
     * @param ledger 隐患台账
     * @return 是否成功转维修
     */
    @Override
    public int transferRepair(InspectionPitfallLedger ledger) {
        int row =0;
//        if (ledger.getProcessState() != null && ledger.getProcessState().equals("1") ) {
            ledger.setPitfallState("1");
            // 更新任务状态
            baseMapper.updateById(ledger);
            //转维修工单信息
            LoginUser loginUser = new LoginUser();
            InspectionWaitRepair waitRepair = new InspectionWaitRepair();
            waitRepair.setApplyById(loginUser.getId());
            waitRepair.setApplyBy(loginUser.getRealname());
            waitRepair.setApplyPhone(loginUser.getPhone());
            waitRepair.setApplyDeptId(loginUser.getOrgId());
            waitRepair.setApplyDeptName(loginUser.getOrgCode());
            waitRepair.setApplyDate(new Date());
            waitRepair.setTaskSource("2");
            waitRepair.setSourceId(ledger.getId());
            long timestamp = System.currentTimeMillis(); // 获取当前时间戳
            int randomNum = (int) (Math.random() * 1000); // 生成随机数
            waitRepair.setSourceCode("YHTZ"+timestamp + randomNum);
            waitRepair.setSourceName(ledger.getPitfallDescribe());
            waitRepair.setRepairAddress(ledger.getRepairAddress());
            waitRepair.setDuration(ledger.getDuration());
            waitRepair.setRepairReason(ledger.getRepairReason());
            waitRepair.setRepairContent(ledger.getRepairContent());
            waitRepairMapper.insert(waitRepair);
//        }else {
//            log.info("请检查当前隐患的转维修工单流程审批是否已全部通过！");
//        }

        return row;
    }

}
