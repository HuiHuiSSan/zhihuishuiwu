package org.jeecg.modules.inspection.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.dto.message.MessageDTO;
import org.jeecg.common.constant.enums.MessageTypeEnum;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;
import org.jeecg.modules.inspection.entity.InspectionWaitRepair;
import org.jeecg.modules.inspection.mapper.InspectionRepairWorkOrderMapper;
import org.jeecg.modules.inspection.mapper.InspectionWaitRepairMapper;
import org.jeecg.modules.inspection.service.IInspectionWaitRepairService;
import org.jeecg.modules.message.entity.MsgParams;
import org.jeecg.modules.message.entity.SysMessageTemplate;
import org.jeecg.modules.message.mapper.SysMessageTemplateMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;

/**
 * @Description: 维修等待记录单
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
@Service
@Slf4j
public class InspectionWaitRepairServiceImpl extends ServiceImpl<InspectionWaitRepairMapper, InspectionWaitRepair> implements IInspectionWaitRepairService {

    @Autowired
    private ISysBaseAPI sysBaseApi;

    @Autowired
    private InspectionRepairWorkOrderMapper workOrderMapper;

    @Autowired
    private SysMessageTemplateMapper messageTemplateMapper;

    private String code = "REPAIR_ASSIGN";

    /**
     * 将列表转换为逗号分隔的字符串
     */
    private String convertListToString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return String.join(",", list);
    }

    /**
     * 将逗号分隔的字符串转换为列表
     */
    private List<String> convertStringToList(String str) {
        if (StringUtils.isBlank(str)) {
            return new ArrayList<>();
        }
        return Arrays.asList(str.split(","));
    }

    /**
     * 处理维修人员列表，转换为逗号分隔的字符串
     */
    private void processRepairPersonList(InspectionWaitRepair waitRepair) {
        List<InspectionWaitRepair.RepairPersonVO> inspectorList = waitRepair.getInspectorList();

        if (inspectorList != null && !inspectorList.isEmpty()) {
            List<String> repairByIds = new ArrayList<>();
            List<String> usernames = new ArrayList<>();
            List<String> repairBys = new ArrayList<>();
            List<String> repairByPhones = new ArrayList<>();
            List<String> repairDeptIds = new ArrayList<>();
            List<String> repairDepts = new ArrayList<>();

            for (InspectionWaitRepair.RepairPersonVO inspector : inspectorList) {
                repairByIds.add(inspector.getRepairById());
                usernames.add(inspector.getUsername());
                repairBys.add(inspector.getRepairBy());
                repairByPhones.add(inspector.getRepairByPhone());
                repairDeptIds.add(inspector.getRepairDeptId());
                repairDepts.add(inspector.getRepairDept());
            }

            // 设置到对象中，这些字段会在创建维修工单时使用
            waitRepair.setRepairById(convertListToString(repairByIds));
            waitRepair.setRepairBy(convertListToString(repairBys));
            waitRepair.setRepairByPhone(convertListToString(repairByPhones));
            waitRepair.setRepairDeptId(convertListToString(repairDeptIds));
            waitRepair.setRepairDept(convertListToString(repairDepts));
        }
        // 如果inspectorList为空，则使用原本的逻辑（前端传单个维修人信息）
    }

    /**
     * 派发指定人员
     *
     * @param waitRepair 巡检任务计划
     * @return 是否派发成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int distributeWorkOrder(InspectionWaitRepair waitRepair) {
        int row = 0;

        // 处理多个维修人信息
        processRepairPersonList(waitRepair);

        // 更新待维修工单状态
        waitRepair.setRepairState("1");
        baseMapper.updateById(waitRepair);

        // 创建并插入维修工单
        createAndInsertWorkOrder(waitRepair);

        // 发送通知消息给所有维修人
        sendNotificationMessage(waitRepair);

        return row;
    }

    //    新增维修工单
    private void createAndInsertWorkOrder(InspectionWaitRepair waitRepair) {
        InspectionRepairWorkOrder workOrder = new InspectionRepairWorkOrder();
        long timestamp = System.currentTimeMillis(); // 获取当前时间戳
        int randomNum = (int) (Math.random() * 1000); // 生成随机数
        workOrder.setWorkOrderCode("GD"+timestamp+randomNum);
        workOrder.setWorkOrderState("0");
        workOrder.setTaskSource(waitRepair.getTaskSource());
        workOrder.setSourceCode(waitRepair.getSourceCode());
        workOrder.setRepairReason(waitRepair.getRepairReason());
        workOrder.setRepairContent(waitRepair.getRepairContent());
        workOrder.setRepairAddress(waitRepair.getRepairAddress());
        workOrder.setDuration(waitRepair.getDuration());
        workOrder.setPlanBeginTime(waitRepair.getPlanBeginTime());
        //申请人
        workOrder.setApplyById(waitRepair.getApplyById());
        workOrder.setApplyBy(waitRepair.getApplyBy());
        workOrder.setApplyPhone(waitRepair.getApplyPhone());
        workOrder.setApplyDeptId(waitRepair.getApplyDeptId());
        workOrder.setApplyDate(waitRepair.getApplyDate());

        //维修人（多个用逗号分隔存储）
        workOrder.setRepairById(waitRepair.getRepairById());
        workOrder.setRepairBy(waitRepair.getRepairBy());
        workOrder.setRepairByPhone(waitRepair.getRepairByPhone());
        workOrder.setRepairDept(waitRepair.getRepairDept());
        workOrder.setRepairDeptId(waitRepair.getRepairDeptId());

        //指派人
        workOrder.setAssignById(waitRepair.getAssignById());
        workOrder.setAssignBy(waitRepair.getAssignBy());
        workOrder.setAssignPhone(waitRepair.getAssignPhone());
        workOrder.setAssignDeptId(waitRepair.getAssignDeptId());
        workOrder.setAssignDeptName(waitRepair.getAssignDeptName());
        workOrder.setAssignTime(new Date());

        //工程
        workOrder.setProjectTypeId(waitRepair.getProjectTypeId());
        workOrder.setProjectTypeName(waitRepair.getProjectTypeName());
        workOrder.setProjectId(waitRepair.getProjectId());
        workOrder.setProjectName(waitRepair.getProjectName());
        workOrder.setDeviceId(waitRepair.getDeviceId());
        workOrder.setDeviceName(waitRepair.getDeviceName());

        workOrder.setWorkOrderId(waitRepair.getWorkOrderId());
        workOrder.setWorkOrderStatus(waitRepair.getWorkOrderStatus());
        workOrder.setCustomerName(waitRepair.getCustomerName());
        workOrderMapper.insert(workOrder);
        log.info("创建维修工单成功，工单号：{}，维修人：{}", workOrder.getWorkOrderCode(), workOrder.getRepairBy());
    }

    /**
     * 发送通知消息给所有维修人
     */
    private void sendNotificationMessage(InspectionWaitRepair waitRepair) {
        // 检查消息模板是否存在，不存在则创建
        final List<SysMessageTemplate> sysMessageTemplates = messageTemplateMapper.selectByCode(code);
        if (sysMessageTemplates.size() == 0) {
            SysMessageTemplate messageTemplate = new SysMessageTemplate();
            messageTemplate.setTemplateCode(code);
            messageTemplate.setTemplateName("维修任务消息提醒");
            messageTemplate.setTemplateType("1");
            messageTemplate.setTemplateContent("您有新的维修任务需执行！");
            messageTemplateMapper.insert(messageTemplate);
        }

        // 获取维修人列表
        List<InspectionWaitRepair.RepairPersonVO> inspectorList = waitRepair.getInspectorList();

        if (inspectorList != null && !inspectorList.isEmpty()) {
            // 多个维修人：循环发送消息
            for (InspectionWaitRepair.RepairPersonVO inspector : inspectorList) {
                sendSingleNotification(waitRepair, inspector);
            }
        } else {
            // 单个维修人：使用原逻辑，兼容旧版本
            String repairBy = waitRepair.getRepairBy();
            String repairById = waitRepair.getRepairById();

            if (StringUtils.isNotBlank(repairBy)) {
                // 检查是否是逗号分隔的字符串
                if (repairBy.contains(",")) {
                    // 多个维修人（逗号分隔）
                    List<String> repairByIdList = convertStringToList(repairById);
                    List<String> repairByList = convertStringToList(repairBy);
                    List<String> repairByPhoneList = convertStringToList(waitRepair.getRepairByPhone());

                    for (int i = 0; i < repairByList.size(); i++) {
                        InspectionWaitRepair.RepairPersonVO inspector = new InspectionWaitRepair.RepairPersonVO();
                        inspector.setRepairById(i < repairByIdList.size() ? repairByIdList.get(i) : "");
                        inspector.setUsername(""); // 旧数据没有username
                        inspector.setRepairBy(repairByList.get(i));
                        inspector.setRepairByPhone(i < repairByPhoneList.size() ? repairByPhoneList.get(i) : "");
                        sendSingleNotification(waitRepair, inspector);
                    }
                } else {
                    // 单个维修人
                    InspectionWaitRepair.RepairPersonVO inspector = new InspectionWaitRepair.RepairPersonVO();
                    inspector.setRepairById(waitRepair.getRepairById());
                    inspector.setUsername(""); // 旧数据没有username
                    inspector.setRepairBy(waitRepair.getRepairBy());
                    inspector.setRepairByPhone(waitRepair.getRepairByPhone());
                    sendSingleNotification(waitRepair, inspector);
                }
            } else {
                log.warn("没有维修人信息，跳过消息发送");
            }
        }
    }

    /**
     * 发送单个维修人的通知消息
     */
    private void sendSingleNotification(InspectionWaitRepair waitRepair, InspectionWaitRepair.RepairPersonVO inspector) {
        if (inspector == null || (StringUtils.isBlank(inspector.getUsername()) && StringUtils.isBlank(inspector.getRepairBy()))) {
            log.warn("维修人信息为空，跳过消息发送");
            return;
        }

        // 优先使用username（账号），如果username为空则使用repairBy（昵称）
        String receiver = StringUtils.isNotBlank(inspector.getUsername()) ? inspector.getUsername() : inspector.getRepairBy();

        MsgParams msgParams = new MsgParams();
        msgParams.setTemplateCode(code);
        msgParams.setReceiver(receiver);
        msgParams.setMsgType(MessageTypeEnum.XT.getType());

        Map<String,String> testData = new HashMap<>();
        testData.put("repairContent", waitRepair.getRepairContent());
        testData.put("sourceCode", waitRepair.getSourceCode());
        msgParams.setTestData(JSON.toJSONString(testData));

        sendMessageByParams(msgParams, waitRepair.getRepairContent(), receiver);
    }

    /**
     * 根据MsgParams发送消息
     */
    private void sendMessageByParams(MsgParams msgParams, String repairContent, String receiver) {
        MessageDTO md = new MessageDTO();
        md.setToAll(false);
        md.setTitle("您有新的维修任务，维修内容为：" + "「" + repairContent + "」" + "需执行");
        md.setTemplateCode(msgParams.getTemplateCode());
        md.setToUser(msgParams.getReceiver());
        md.setType(msgParams.getMsgType());

        if(oConvertUtils.isNotEmpty(msgParams.getTestData())){
            md.setData(JSON.parseObject(msgParams.getTestData(), Map.class));
        }

        try {
            sysBaseApi.sendTemplateMessage(md);
            log.info("维修任务通知已发送，接收人：{}，维修内容：{}", receiver, repairContent);
        } catch (Exception e) {
            log.error("发送消息失败，接收人：{}，错误信息：{}", receiver, e.getMessage());
        }
    }

    /**
     * 从逗号分隔的字符串构建维修人列表
     */
    public List<InspectionWaitRepair.RepairPersonVO> buildRepairPersonListFromString(InspectionWaitRepair waitRepair) {
        List<InspectionWaitRepair.RepairPersonVO> inspectorList = new ArrayList<>();

        String repairByIds = waitRepair.getRepairById();
        String repairBys = waitRepair.getRepairBy();
        String repairByPhones = waitRepair.getRepairByPhone();
        String repairDeptIds = waitRepair.getRepairDeptId();
        String repairDepts = waitRepair.getRepairDept();

        if (StringUtils.isBlank(repairBys)) {
            return inspectorList;
        }

        List<String> repairByIdList = convertStringToList(repairByIds);
        List<String> repairByList = convertStringToList(repairBys);
        List<String> repairByPhoneList = convertStringToList(repairByPhones);
        List<String> repairDeptIdList = convertStringToList(repairDeptIds);
        List<String> repairDeptList = convertStringToList(repairDepts);

        int size = repairByList.size();
        for (int i = 0; i < size; i++) {
            InspectionWaitRepair.RepairPersonVO inspector = new InspectionWaitRepair.RepairPersonVO();
            inspector.setRepairById(i < repairByIdList.size() ? repairByIdList.get(i) : "");
            inspector.setUsername(""); // 旧数据没有username
            inspector.setRepairBy(i < repairByList.size() ? repairByList.get(i) : "");
            inspector.setRepairByPhone(i < repairByPhoneList.size() ? repairByPhoneList.get(i) : "");
            inspector.setRepairDeptId(i < repairDeptIdList.size() ? repairDeptIdList.get(i) : "");
            inspector.setRepairDept(i < repairDeptList.size() ? repairDeptList.get(i) : "");
            inspectorList.add(inspector);
        }

        return inspectorList;
    }

    /**
     * 重写查询方法，将逗号分隔的字符串转换为inspectorList
     */
    @Override
    public InspectionWaitRepair getById(String id) {
        InspectionWaitRepair waitRepair = super.getById(id);
        if (waitRepair != null) {
            // 将逗号分隔的字符串转换为inspectorList
            waitRepair.setInspectorList(buildRepairPersonListFromString(waitRepair));
        }
        return waitRepair;
    }

    /**
     * 重写查询列表方法，将逗号分隔的字符串转换为inspectorList
     */
    @Override
    public List<InspectionWaitRepair> list() {
        List<InspectionWaitRepair> list = super.list();
        for (InspectionWaitRepair waitRepair : list) {
            waitRepair.setInspectorList(buildRepairPersonListFromString(waitRepair));
        }
        return list;
    }

}