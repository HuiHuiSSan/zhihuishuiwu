package org.jeecg.modules.inspection.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.inspection.entity.InspectionCheckAccept;
import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;
import org.jeecg.modules.inspection.mapper.InspectionCheckAcceptMapper;
import org.jeecg.modules.inspection.mapper.InspectionRepairWorkOrderMapper;
import org.jeecg.modules.inspection.service.IInspectionRepairWorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Date;

/**
 * @Description: 维修工单
 * @Author: jeecg-boot
 * @Date:   2025-07-22
 * @Version: V1.0
 */
@Service
@Slf4j
public class InspectionRepairWorkOrderServiceImpl extends ServiceImpl<InspectionRepairWorkOrderMapper, InspectionRepairWorkOrder> implements IInspectionRepairWorkOrderService {

    @Autowired
    private InspectionCheckAcceptMapper acceptMapper;

    /**
     * 结束维修
     *
     * @param workOrder 维修工单
     * @return 结束验收
     */
    @Override
    public int endRepair(InspectionRepairWorkOrder workOrder) {
        workOrder.setWorkOrderState("2");
        int row = baseMapper.updateById(workOrder);
        InspectionCheckAccept accept = new InspectionCheckAccept();
        long timestamp = System.currentTimeMillis(); // 获取当前时间戳
        int randomNum = (int) (Math.random() * 1000); // 生成随机数
        accept.setCheckAcceptCode("YS"+timestamp+randomNum);
        accept.setWorkOrderCode(workOrder.getWorkOrderCode());
        accept.setAssignById(workOrder.getId());
        accept.setAssignBy(workOrder.getAssignBy());
        accept.setAssignPhone(workOrder.getAssignPhone());
        accept.setAssignDeptId(workOrder.getAssignDeptId());
        accept.setAssignDeptName(workOrder.getAssignDeptName());
        accept.setAssignTime(new Date());
        accept.setAssignBy(workOrder.getAssignBy());
        accept.setRepairById(workOrder.getRepairById());
        accept.setRepairBy(workOrder.getRepairBy());
        accept.setRepairDeptId(workOrder.getRepairDeptId());
        accept.setRepairDept(workOrder.getRepairDept());
        accept.setRepairSituation(workOrder.getRepairSituation());
        acceptMapper.insert(accept);
        return row;
    }

    /**
     * 提交验收
     *
     * @param workOrder 维修工单
     * @return 提交验收
     */
    @Override
    public int submitCheck(InspectionRepairWorkOrder workOrder) {
        InspectionCheckAccept accept = new InspectionCheckAccept();
        long timestamp = System.currentTimeMillis(); // 获取当前时间戳
        int randomNum = (int) (Math.random() * 1000); // 生成随机数
        accept.setCheckAcceptCode("YS"+timestamp+randomNum);
        accept.setWorkOrderCode(workOrder.getWorkOrderCode());
        accept.setAssignById(workOrder.getId());
        accept.setAssignBy(workOrder.getAssignBy());
        accept.setAssignPhone(workOrder.getAssignPhone());
        accept.setAssignDeptId(workOrder.getAssignDeptId());
        accept.setAssignDeptName(workOrder.getAssignDeptName());
        accept.setAssignTime(new Date());
        accept.setAssignBy(workOrder.getAssignBy());
        accept.setRepairById(workOrder.getRepairById());
        accept.setRepairBy(workOrder.getRepairBy());
        accept.setRepairDeptId(workOrder.getRepairDeptId());
        accept.setRepairDept(workOrder.getRepairDept());
        accept.setRepairSituation(workOrder.getRepairSituation());
        accept.setRepairByPhone(workOrder.getRepairByPhone());
        return acceptMapper.insert(accept);
    }
}
