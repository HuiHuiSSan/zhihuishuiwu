package org.jeecg.modules.inspection.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.inspection.entity.InspectionRepairApply;
import org.jeecg.modules.inspection.entity.InspectionRepairApply;
import org.jeecg.modules.inspection.entity.InspectionWaitRepair;
import org.jeecg.modules.inspection.mapper.InspectionRepairApplyMapper;
import org.jeecg.modules.inspection.mapper.InspectionWaitRepairMapper;
import org.jeecg.modules.inspection.service.IInspectionRepairApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Date;

/**
 * @Description: 维修申请
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
@Service
@Slf4j
public class InspectionRepairApplyServiceImpl extends ServiceImpl<InspectionRepairApplyMapper, InspectionRepairApply> implements IInspectionRepairApplyService {

    @Autowired
    private InspectionWaitRepairMapper waitRepairMapper;

    /**
     * 转维修工单
     *
     * @param apply 维修申请
     * @return 是否成功转维修
     */
    @Override
    public int transferRepair(InspectionRepairApply apply) {
        int row =0;
//        if (apply.getProcessState() != null && apply.getProcessState().equals("1") ) {
            apply.setApplyState("3");
            // 更新任务状态
            baseMapper.updateById(apply);
            //转维修工单信息
            InspectionWaitRepair waitRepair = new InspectionWaitRepair();
            waitRepair.setApplyById(apply.getApplicantId());
            waitRepair.setApplyBy(apply.getApplicant());
            waitRepair.setApplyPhone(apply.getApplyPhone());
            waitRepair.setApplyDeptId(apply.getApplyDeptId());
            waitRepair.setApplyDeptName(apply.getApplyDeptName());
            waitRepair.setApplyDate(new Date());
            waitRepair.setTaskSource("3");
            waitRepair.setSourceId(apply.getId());
            long timestamp = System.currentTimeMillis(); // 获取当前时间戳
            int randomNum = (int) (Math.random() * 1000); // 生成随机数
            waitRepair.setSourceCode("WXSQ"+timestamp + randomNum);
            waitRepair.setSourceName("申请人："+apply.getApplicant()+"发起维修任务")  ;
            waitRepair.setRepairAddress(apply.getRepairLocation());
            waitRepair.setDuration(apply.getRepairPeriod());
            waitRepair.setRepairReason(apply.getRepairReason());
            waitRepair.setRepairContent(apply.getRepairContent());
            waitRepair.setProjectTypeId(apply.getProjectTypeId());
            waitRepair.setProjectTypeName(apply.getProjectTypeName());
            waitRepair.setProjectId(apply.getProjectId());
            waitRepair.setProjectName(apply.getProjectName());
            waitRepair.setDeviceId(apply.getDeviceId());
            waitRepair.setDeviceName(apply.getDeviceName());
            waitRepair.setWorkOrderId(apply.getWorkOrderId());
            waitRepair.setWorkOrderStatus(apply.getWorkOrderStatus());
            waitRepair.setCustomerName(apply.getCustomerName());
            waitRepairMapper.insert(waitRepair);
//        }else {
//            log.info("请检查当前转维修工单流程审批是否已全部通过！");
//        }

        return row;
    }
}
