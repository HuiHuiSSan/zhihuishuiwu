package org.jeecg.modules.inspection.service.impl;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.aliyun.oss.ServiceException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.dto.message.MessageDTO;
import org.jeecg.common.constant.enums.MessageTypeEnum;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.inspection.entity.*;
import org.jeecg.modules.inspection.mapper.InspectionRecordMapper;
import org.jeecg.modules.inspection.mapper.InspectionSchedulingMapper;
import org.jeecg.modules.inspection.mapper.InspectionTaskTemplateMapper;
import org.jeecg.modules.inspection.service.IInspectionTaskTemplateService;
import org.jeecg.modules.inspection.util.SnailJobTemplate;
import org.jeecg.modules.message.entity.MsgParams;
import org.jeecg.modules.message.entity.SysMessageTemplate;
import org.jeecg.modules.message.mapper.SysMessageTemplateMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.time.ZoneId;
import java.util.*;

/**
 * @Description: 巡检任务模版
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Service
@Slf4j
public class InspectionTaskTemplateServiceImpl extends ServiceImpl<InspectionTaskTemplateMapper, InspectionTaskTemplate> implements IInspectionTaskTemplateService {

    @Autowired
    private InspectionTaskTemplateMapper taskTemplateMapper;

    @Autowired
    private InspectionSchedulingMapper schedulingMapper;

    @Autowired
    private InspectionRecordMapper recordMapperMapper;

    @Autowired
    private ISysBaseAPI sysBaseApi;

    @Autowired
    private SysMessageTemplateMapper messageTemplateMapper;

    private String code = "TASK_ASSIGN";

    /**
     * 将巡检人列表转换为逗号分隔的字符串
     */
    private String convertListToString(List<String> list) {
        if (CollectionUtils.isEmpty(list)) {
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
     * 新增巡检任务计划
     *
     * @param taskTemplate 巡检任务计划
     * @return 是否新增成功
     */
    public int insertByTaks(InspectionTaskTemplate taskTemplate) {
        // 处理多个巡检人：将inspectorList转换为逗号分隔的字符串
        processInspectorList(taskTemplate);

        final val date = Date.from(taskTemplate.getBeginTime().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .plusMinutes(taskTemplate.getExpectedInspectionDuration())
                .atZone(ZoneId.systemDefault())
                .toInstant());
        taskTemplate.setEndTime(date);
        final int insert = taskTemplateMapper.insert(taskTemplate);
        // 如果是日常任务类型，立即生成当日任务
        if (TaskTypeEnums.DAILY.getValue().equals(taskTemplate.getTaskType())) {
            generateTodayTasksForPlan(taskTemplate);
        }
        return insert;
    }

    /**
     * 处理巡检人列表，将列表转换为逗号分隔的字符串
     */
    private void processInspectorList(InspectionTaskTemplate taskTemplate) {
        List<InspectionTaskTemplate.InspectorVO> inspectorList = taskTemplate.getInspectorList();

        if (inspectorList != null && !inspectorList.isEmpty()) {
            List<String> userIds = new ArrayList<>();
            List<String> deptIds = new ArrayList<>();
            List<String> userNames = new ArrayList<>();
            List<String> nickNames = new ArrayList<>();
            List<String> userPhones = new ArrayList<>();

            for (InspectionTaskTemplate.InspectorVO inspector : inspectorList) {
                userIds.add(inspector.getUserId());
                deptIds.add(inspector.getDeptId());
                userNames.add(inspector.getUserName());
                nickNames.add(inspector.getNickName());
                userPhones.add(inspector.getUserPhone());
            }

            taskTemplate.setUserId(convertListToString(userIds));
            taskTemplate.setDeptId(convertListToString(deptIds));
            taskTemplate.setUserName(convertListToString(userNames));
            taskTemplate.setNickName(convertListToString(nickNames));
            taskTemplate.setUserPhone(convertListToString(userPhones));
        }
        // 如果inspectorList为空，则使用原本的逻辑（前端传单个巡检人信息到主表字段）
        // 注意：这时前端可能直接设置了userId等字段，所以不需要额外处理
    }

    /**
     * 从逗号分隔的字符串构建巡检人列表
     */
    private List<InspectionTaskTemplate.InspectorVO> buildInspectorListFromString(InspectionTaskTemplate taskTemplate) {
        List<InspectionTaskTemplate.InspectorVO> inspectorList = new ArrayList<>();

        String userIds = taskTemplate.getUserId();
        String deptIds = taskTemplate.getDeptId();
        String userNames = taskTemplate.getUserName();
        String nickNames = taskTemplate.getNickName();
        String userPhones = taskTemplate.getUserPhone();

        if (StringUtils.isBlank(userIds)) {
            return inspectorList;
        }

        List<String> userIdList = convertStringToList(userIds);
        List<String> deptIdList = convertStringToList(deptIds);
        List<String> userNameList = convertStringToList(userNames);
        List<String> nickNameList = convertStringToList(nickNames);
        List<String> userPhoneList = convertStringToList(userPhones);

        int size = userIdList.size();
        for (int i = 0; i < size; i++) {
            InspectionTaskTemplate.InspectorVO inspector = new InspectionTaskTemplate.InspectorVO();
            inspector.setUserId(i < userIdList.size() ? userIdList.get(i) : "");
            inspector.setDeptId(i < deptIdList.size() ? deptIdList.get(i) : "");
            inspector.setUserName(i < userNameList.size() ? userNameList.get(i) : "");
            inspector.setNickName(i < nickNameList.size() ? nickNameList.get(i) : "");
            inspector.setUserPhone(i < userPhoneList.size() ? userPhoneList.get(i) : "");
            inspectorList.add(inspector);
        }

        return inspectorList;
    }

    /**
     * 修改巡检任务计划
     *
     * @param taskTemplate 巡检任务计划
     * @return 是否修改成功
     */
    @Override
    public int updateByTaks(InspectionTaskTemplate taskTemplate) {
        // 处理多个巡检人信息
        processInspectorList(taskTemplate);

        final val date = Date.from(taskTemplate.getBeginTime().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .plusMinutes(taskTemplate.getExpectedInspectionDuration())
                .atZone(ZoneId.systemDefault())
                .toInstant());
        taskTemplate.setEndTime(date);

        if (taskTemplate.getTaskState().equals("1")) {
            throw new ServiceException("该巡检计划已下发，禁止修改删除");
        }
        if (taskTemplate.getTaskType().equals("2")) {
            taskTemplate.setInspectionCycle(null);
            taskTemplate.setCycleUnit(null);
        }
        return taskTemplateMapper.updateById(taskTemplate);
    }

    /**
     * 派发指定人员
     *
     * @param taskTemplate 巡检任务计划
     */
    @Override
    public void distributeTask(InspectionTaskTemplate taskTemplate) {
        // 处理多个巡检人信息
        processInspectorList(taskTemplate);

        // 1. 参数校验（更新为支持多人）
        validateIssueParams(taskTemplate);

        // 2. 更新检查计划状态
        taskTemplate.setTaskState("1");
        baseMapper.updateById(taskTemplate);

        // 3. 创建并插入检查任务
        createAndInsertInspectionTask(taskTemplate);

        // 4. 发送通知消息给所有巡检人
        sendNotificationMessage(taskTemplate);
    }

    /**
     * 发送通知消息
     */
    private void sendNotificationMessage(InspectionTaskTemplate taskTemplate) {
        // 检查消息模板是否存在，不存在则创建
        final List<SysMessageTemplate> sysMessageTemplates = messageTemplateMapper.selectByCode(code);
        if (sysMessageTemplates.size() == 0) {
            SysMessageTemplate messageTemplate = new SysMessageTemplate();
            messageTemplate.setTemplateCode(code);
            messageTemplate.setTemplateName("巡检任务消息提醒");
            messageTemplate.setTemplateType("1");
            messageTemplate.setTemplateContent("您有新的巡检任务需执行！");
            messageTemplateMapper.insert(messageTemplate);
        }

        // 从逗号分隔的字符串中获取所有巡检人
        List<String> userNames = convertStringToList(taskTemplate.getUserName());

        if (CollectionUtils.isEmpty(userNames)) {
            log.warn("没有巡检人信息，跳过消息发送");
            return;
        }

        // 循环发送消息给所有巡检人
        for (String userName : userNames) {
            sendSingleNotification(taskTemplate, userName);
        }
    }

    /**
     * 发送单个巡检人的通知消息
     */
    private void sendSingleNotification(InspectionTaskTemplate taskTemplate, String userName) {
        if (StringUtils.isBlank(userName)) {
            return;
        }

        MsgParams msgParams = new MsgParams();
        msgParams.setTemplateCode(code);
        msgParams.setReceiver(userName);
        msgParams.setMsgType(MessageTypeEnum.XT.getType());

        Map<String,String> testData = new HashMap<>();
        testData.put("taskName", taskTemplate.getTaskName());
        msgParams.setTestData(JSON.toJSONString(testData));

        sendMessageByParams(msgParams, taskTemplate.getTaskName());
    }

    /**
     * 根据MsgParams发送消息
     */
    private void sendMessageByParams(MsgParams msgParams, String taskName) {
        MessageDTO md = new MessageDTO();
        md.setToAll(false);
        md.setTitle("您有新的巡检任务，任务名称为：" + "「" + taskName + "」" + "需执行");
        md.setTemplateCode(msgParams.getTemplateCode());
        md.setToUser(msgParams.getReceiver());
        md.setType(msgParams.getMsgType());

        if(oConvertUtils.isNotEmpty(msgParams.getTestData())){
            md.setData(JSON.parseObject(msgParams.getTestData(), Map.class));
        }

        try {
            sysBaseApi.sendTemplateMessage(md);
            log.info("巡检任务通知已发送，接收人：{}，任务名称：{}",
                    msgParams.getReceiver(), taskName);
        } catch (Exception e) {
            log.error("发送消息失败，接收人：{}，错误信息：{}",
                    msgParams.getReceiver(), e.getMessage());
        }
    }

    /**
     * 校验下发参数（更新为支持多人）
     */
    private void validateIssueParams(InspectionTaskTemplate taskTemplate) {
        if (!Objects.equals(taskTemplate.getTaskType(), TaskTypeEnums.TEMP.getValue())) {
            throw new ServiceException("只有临时任务支持手动下发！日常任务等只能由系统自动下发");
        }
        if (taskTemplate.getObjectId() == null) {
            throw new ServiceException("巡检对象缺失");
        }
        if (Objects.equals(taskTemplate.getTaskState(), DistributionStatusEnums.ISSUED.getValue())) {
            throw new ServiceException("已经下发过，不允许再次下发");
        }
        if (!Objects.equals(taskTemplate.getTaskState(), DistributionStatusEnums.UNDISTRIBUTED.getValue())) {
            throw new ServiceException("下发状态异常，请联系管理员");
        }

        // 检查巡检人信息
        String userIds = taskTemplate.getUserId();
        String userNames = taskTemplate.getUserName();

        if (StringUtils.isBlank(userIds) || StringUtils.isBlank(userNames)) {
            throw new ServiceException("巡检执行人缺失");
        }

        // 检查逗号分隔的各个字段数量是否一致
        List<String> userIdList = convertStringToList(userIds);
        List<String> userNameList = convertStringToList(userNames);

        if (userIdList.size() != userNameList.size()) {
            throw new ServiceException("巡检人信息不完整：用户ID和用户账号数量不一致");
        }
    }

    // 定时任务 日常任务下发 - 保持不变
    @Override
    public void generateTodayTasks() {
        // 1. 获取当天时间范围
        DateTime TODAY_START = DateUtil.beginOfDay(DateUtil.date());
        DateTime todayEnd = DateUtil.endOfDay(DateUtil.date());
        log.info("开始生成今日巡检任务，时间范围: {} - {}", TODAY_START, todayEnd);

        // 2. 查询所有日常类型且未删除的计划
        List<InspectionTaskTemplate> plans = baseMapper.selectList(new LambdaQueryWrapper<InspectionTaskTemplate>()
                .eq(InspectionTaskTemplate::getTaskType, TaskTypeEnums.DAILY.getValue())
                .le(InspectionTaskTemplate::getBeginTime, todayEnd) // 计划时间 <= 今天结束
                .eq(InspectionTaskTemplate::getDelFlag,'0')
        );
        plans.forEach(this::generateTodayTasksForPlan);
    }

    private void generateTodayTasksForPlan(InspectionTaskTemplate taskTemplate) {
        DateTime todayEnd = DateUtil.endOfDay(DateUtil.date());
        DateTime currentTime = DateUtil.date(taskTemplate.getBeginTime());

        while (currentTime.isBefore(todayEnd)) {
            // 1. 查询排班信息
            InspectionScheduling query = new InspectionScheduling();
            query.setDutyTime(currentTime.toJdkDate());
            final List<InspectionScheduling> schedulingList = schedulingMapper.getDataList(query);

            // 2. 检查排班数据有效性
            if (CollectionUtils.isEmpty(schedulingList)) {
                log.warn("时间 {} 无排班信息，任务跳过", currentTime);
                currentTime = calculateNextTime(currentTime, taskTemplate.getInspectionCycle(), taskTemplate.getCycleUnit());
                continue;
            }

            List<InspectionSchedulingUser> users = schedulingList.get(0).getUserList();
            if (CollectionUtils.isEmpty(users)) {
                log.warn("时间 {} 排班无值班人员，任务跳过", currentTime);
                currentTime = calculateNextTime(currentTime, taskTemplate.getInspectionCycle(), taskTemplate.getCycleUnit());
                continue;
            }

            // 3. 更新操作人信息并生成任务
            // 日常任务仍然只取第一个人
            InspectionSchedulingUser user = users.get(0);
            taskTemplate.setUserId(user.getUserId());
            taskTemplate.setNickName(user.getUserNickName());
            taskTemplate.setUserPhone(user.getUserPhone());
            taskTemplate.setDeptId(user.getDeptId());
            taskTemplate.setDeptName(user.getDeptName());
            // 注意：日常任务只需要一个用户，所以直接设置字符串，不需要逗号分隔
            generateTask(taskTemplate, currentTime);

            // 4. 计算下一次执行时间
            currentTime = calculateNextTime(currentTime, taskTemplate.getInspectionCycle(), taskTemplate.getCycleUnit());
        }

        // 更新计划的下次执行时间
        taskTemplate.setBeginTime(currentTime);
        // 更新计划预计结束时间
        final val date = Date.from(taskTemplate.getBeginTime().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .plusMinutes(taskTemplate.getExpectedInspectionDuration())
                .atZone(ZoneId.systemDefault())
                .toInstant());
        taskTemplate.setEndTime(date);
        baseMapper.updateById(taskTemplate);
    }

    /**
     * 生成单个巡检任务
     */
    private void generateTask(InspectionTaskTemplate taskTemplate, DateTime executeTime) {
        // 检查是否已存在相同时间的任务
        boolean exists = recordMapperMapper.exists(new LambdaQueryWrapper<InspectionRecord>()
                .eq(InspectionRecord::getPlanId, taskTemplate.getId())
                .eq(InspectionRecord::getPlannedStartTime, executeTime)
        );

        if (!exists) {
            InspectionRecord taskBo = new InspectionRecord();
            taskBo.setPlanId(taskTemplate.getId());
            long timestamp = System.currentTimeMillis(); // 获取当前时间戳
            int randomNum = (int) (Math.random() * 1000); // 生成随机数
            taskBo.setTaskCode(String.valueOf(timestamp + randomNum));
            taskBo.setTaskName(taskTemplate.getTaskName());
            taskBo.setTaskType(taskTemplate.getTaskType());
            taskBo.setTaskStatus(TaskStatusEnums.PENDING.getValue());
            taskBo.setDispatcher("系统自动下发");
            taskBo.setDispatchTime(new Date());
            taskBo.setInspectionId(taskTemplate.getUserId());
            taskBo.setInspectionBy(taskTemplate.getNickName());
            taskBo.setInspectionPhone(taskTemplate.getUserPhone());
            taskBo.setInspectionDeptId(taskTemplate.getDeptId());
            taskBo.setInspectionDeptName(taskTemplate.getDeptName());
            taskBo.setObjectId(taskTemplate.getObjectId());
            taskBo.setObjectName(taskTemplate.getObjectName());
            taskBo.setInspectionType(taskTemplate.getInspectionType());
            if ("1".equals(taskTemplate.getInspectionType())) {
                taskBo.setDropCode(taskTemplate.getDropCode());
                taskBo.setDropName(taskTemplate.getDropName());
            } else {
                taskBo.setRouteId(taskTemplate.getRouteId());
                taskBo.setRouteCode(taskTemplate.getRouteCode());
                taskBo.setRouteName(taskTemplate.getRouteName());
            }
            taskBo.setInspectionCycle(taskTemplate.getInspectionCycle());
            taskBo.setCycleUnit(taskTemplate.getCycleUnit());
            taskBo.setExpectedInspectionDuration(taskTemplate.getExpectedInspectionDuration());
            taskBo.setPlannedStartTime(taskTemplate.getBeginTime());
            taskBo.setPlannedEndTime(taskTemplate.getEndTime());
            recordMapperMapper.insert(taskBo);
            taskTemplate.setTaskState("1");
            baseMapper.updateById(taskTemplate);
            log.info("生成任务成功，计划ID: {}, 执行时间: {}", taskTemplate.getId(), executeTime);

            // 计算提醒时间（提前20分钟）
            DateTime remindTime = DateUtil.offsetMinute(executeTime, -20);

            // 如果当前时间已经超过提醒时间，立即发送站内信
            if (remindTime.isBefore(DateUtil.date())) {
                log.info("任务[{}]提醒时间已过期，立即发送通知", taskBo.getId());
                // 日常任务只给第一个人发送消息
                sendSingleNotification(taskTemplate, taskTemplate.getUserName());
            } else {
                // 创建延时任务
                long delayMillis = remindTime.getTime() - System.currentTimeMillis();
                SnailJobTemplate snailJobTemplate = new SnailJobTemplate();
                snailJobTemplate.delayTask(
                        "INSPECTION",
                        taskBo.getTaskName(),
                        delayMillis,
                        () -> {
                            log.info("触发延时任务，发送站内信，计划ID: {}", taskTemplate.getId());
                            // 日常任务只给第一个人发送消息
                            sendSingleNotification(taskTemplate, taskTemplate.getUserName());
                        }
                );
                log.info("创建延时任务成功，计划ID: {}, 提醒时间: {}", taskTemplate.getId(), remindTime);
            }
        }
    }

    /**
     * 计算下次执行时间
     */
    private DateTime calculateNextTime(DateTime baseTime, Long period, String unit) {
        switch (unit.toLowerCase()) {
            case "hour":
                return baseTime.offset(DateField.HOUR_OF_DAY, period.intValue());
            case "day":
                return baseTime.offset(DateField.DAY_OF_YEAR, period.intValue());
            case "week":
                return baseTime.offset(DateField.WEEK_OF_YEAR, period.intValue());
            case "month":
                return baseTime.offset(DateField.MONTH, period.intValue());
            case "year":
                return baseTime.offset(DateField.YEAR, period.intValue());
            default:
                throw new IllegalArgumentException("无效周期单位: " + unit);
        }
    }

    // 任务清单数据
    private void createAndInsertInspectionTask(InspectionTaskTemplate taskTemplate) {
        LoginUser user = new LoginUser();
        InspectionRecord record = new InspectionRecord();
        record.setPlanId(taskTemplate.getId());
        long timestamp = System.currentTimeMillis(); // 获取当前时间戳
        int randomNum = (int) (Math.random() * 1000); // 生成随机数
        record.setTaskCode(String.valueOf(timestamp + randomNum));
        record.setTaskName(taskTemplate.getTaskName());
        record.setTaskType(taskTemplate.getTaskType());
        record.setTaskStatus(TaskStatusEnums.PENDING.getValue());
        record.setDispatcher(user.getRealname());
        record.setDispatchTime(new Date());

        // 设置巡检人信息（存储逗号分隔的字符串）
        record.setInspectionId(taskTemplate.getUserId());
        record.setInspectionBy(taskTemplate.getNickName());
        record.setInspectionPhone(taskTemplate.getUserPhone());
        record.setInspectionDeptId(taskTemplate.getDeptId());

        record.setObjectId(taskTemplate.getObjectId());
        record.setObjectName(taskTemplate.getObjectName());
        record.setInspectionType(taskTemplate.getInspectionType());

        if ("1".equals(taskTemplate.getInspectionType())) {
            record.setDropCode(taskTemplate.getDropCode());
            record.setDropName(taskTemplate.getDropName());
        } else {
            record.setRouteId(taskTemplate.getRouteId());
            record.setRouteCode(taskTemplate.getRouteCode());
            record.setRouteName(taskTemplate.getRouteName());
        }

        record.setInspectionCycle(taskTemplate.getInspectionCycle());
        record.setCycleUnit(taskTemplate.getCycleUnit());
        record.setExpectedInspectionDuration(taskTemplate.getExpectedInspectionDuration());
        record.setPlannedStartTime(taskTemplate.getBeginTime());
        record.setPlannedEndTime(taskTemplate.getEndTime());

        recordMapperMapper.insert(record);
    }

    /**
     * 重写查询方法，将逗号分隔的字符串转换为inspectorList
     */
    @Override
    public InspectionTaskTemplate getById(String id) {
        InspectionTaskTemplate taskTemplate = super.getById(id);
        if (taskTemplate != null) {
            // 将逗号分隔的字符串转换为inspectorList
            taskTemplate.setInspectorList(buildInspectorListFromString(taskTemplate));
        }
        return taskTemplate;
    }

    /**
     * 重写查询列表方法，将逗号分隔的字符串转换为inspectorList
     */
    @Override
    public List<InspectionTaskTemplate> list() {
        List<InspectionTaskTemplate> list = super.list();
        for (InspectionTaskTemplate taskTemplate : list) {
            taskTemplate.setInspectorList(buildInspectorListFromString(taskTemplate));
        }
        return list;
    }
}