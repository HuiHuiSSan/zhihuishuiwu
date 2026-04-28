package org.jeecg.modules.inspection.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.inspection.entity.*;
import org.jeecg.modules.inspection.mapper.*;
import org.jeecg.modules.inspection.service.IInspectionRecordService;
import org.jeecg.modules.workflow.flow.service.impl.FlwTaskServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @Description: 巡检记录
 * @Author: jeecg-boot
 * @Date:   2025-07-15
 * @Version: V1.0
 */
@Service
@Slf4j
public class InspectionRecordServiceImpl extends ServiceImpl<InspectionRecordMapper, InspectionRecord> implements IInspectionRecordService {

    @Autowired
    private InspectionWaitRepairMapper waitRepairMapper;

    @Autowired
    private InspectionTrajectoryMapper trajectoryMapper;

    @Autowired
    private InspectionExamineTargetMapper inspectionExamineTargetMapper;

    @Autowired
    private InspectionEvaluateMapper inspectionEvaluateMapper;

    @Autowired
    private FlwTaskServiceImpl flwTaskService;

    /**
     * 开始巡检
     *
     * @param inspectionRecord 开始巡检
     * @return 开始巡检
     */
    @Override
    public int startInspection(InspectionRecord inspectionRecord) {
        inspectionRecord.setTaskStatus("4");
        inspectionRecord.setActualStartTime(new Date());
        return baseMapper.updateById(inspectionRecord);
    }

    /**
     * 结束巡检
     *
     * @param inspectionRecord 结束巡检
     * @return 结束巡检
     */
    @Override
    public int endInspection(InspectionRecord inspectionRecord) {
        inspectionRecord.setTaskStatus("1");
        inspectionRecord.setActualEndTime(new Date());
        final int updateById = baseMapper.updateById(inspectionRecord);
        //新增轨迹
        insertTrajectory(inspectionRecord);
        //新增系统考核评价
        insertSysEvaluate(inspectionRecord);
        return updateById;
    }

    /**
     * 转维修工单
     *
     * @param record 巡检任务
     * @return 是否成功转维修
     */
    @Override
    public int transferRepair(InspectionRecord record) {
        int row =0;
//        if (record.getProcessState() != null && record.getProcessState().equals("1") ) {
            // 更新任务状态
            record.setTaskStatus(TaskStatusEnums.REPAIR.getValue());
            baseMapper.updateById(record);
            //转维修工单信息
            LoginUser loginUser = new LoginUser();
            InspectionWaitRepair waitRepair = new InspectionWaitRepair();
            waitRepair.setApplyById(loginUser.getId());
            waitRepair.setApplyBy(loginUser.getRealname());
            waitRepair.setApplyPhone(loginUser.getPhone());
            waitRepair.setApplyDeptId(loginUser.getOrgId());
            waitRepair.setApplyDeptName(loginUser.getOrgCode());
            waitRepair.setApplyDate(new Date());
            waitRepair.setTaskSource("1");
            waitRepair.setSourceId(record.getId());
            long timestamp = System.currentTimeMillis(); // 获取当前时间戳
            int randomNum = (int) (Math.random() * 1000); // 生成随机数
            waitRepair.setSourceCode("XJRW"+timestamp + randomNum);
            waitRepair.setSourceName(record.getTaskName());
            waitRepair.setRepairAddress(record.getRepairAddress());
            waitRepair.setDuration(record.getDuration());
            waitRepair.setRepairReason(record.getRepairReason());
            waitRepair.setRepairContent(record.getRepairContent());
            waitRepairMapper.insert(waitRepair);
//        }else {
//            log.info("请检查当前任务的转维修工单流程审批是否已全部通过！");
//        }

        return row;
    }

    //新增轨迹
    private void insertTrajectory(InspectionRecord record){
        final List<InspectionTrajectory> trajectoryList = record.getTrajectoryList();
        if (trajectoryList.size()>0) {
            for (int i = 0; i < trajectoryList.size(); i++) {
                InspectionTrajectory trajectory = new InspectionTrajectory();
                LoginUser user = new LoginUser();
                trajectory.setInspectionId(user.getId());
                trajectory.setInspectionBy(user.getRealname());
                trajectory.setInspectionPhone(user.getPhone());
                trajectory.setInspectionDeptId(user.getOrgId());
                trajectory.setInspectionDeptName(user.getOrgCode());
                trajectory.setTaskId(trajectoryList.get(i).getTaskId());
                trajectory.setTaskCode(trajectoryList.get(i).getTaskCode());
                trajectory.setTaskName(trajectoryList.get(i).getTaskName());
                trajectory.setLongitude(trajectoryList.get(i).getLongitude());
                trajectory.setLatitude(trajectoryList.get(i).getLatitude());
                trajectory.setReportTime(trajectoryList.get(i).getReportTime());
                trajectoryMapper.insert(trajectory);
            }
        }
    }

    //新增考核评价
    private void insertSysEvaluate(InspectionRecord record){
        // 1. 获取所有考核指标配置
        List<InspectionExamineTarget> targets = inspectionExamineTargetMapper.selectList(null);
        if (targets == null || targets.isEmpty()) {
            log.warn("未配置考核指标，跳过评分");
            return;
        }

        // 2. 遍历每个指标进行评分
        for (InspectionExamineTarget target : targets) {
            // 计算时间差（小时）
            double diffHours = calculateTimeDiff(
                    target.getTargetName(),
                    record.getPlannedStartTime(),
                    record.getPlannedEndTime(),
                    record.getActualStartTime(),
                    record.getActualEndTime()
            );

            // 根据考核标准判断得分
            BigDecimal actualScore = evaluateScore(target, diffHours);

            // 创建评价记录
            InspectionEvaluate evaluate = new InspectionEvaluate();
            evaluate.setTaskId(record.getId());
            evaluate.setTaskCode(record.getTaskCode());
            evaluate.setTaskSource("巡检");
            evaluate.setExecuteId(record.getInspectionId());
            evaluate.setExecuteBy(record.getInspectionBy());
            evaluate.setExecutePhone(record.getInspectionPhone());
            evaluate.setExecuteDeptId(record.getInspectionDeptId());
            evaluate.setExecuteDeptName(record.getInspectionDeptName());
            evaluate.setTargetId(target.getId());
            evaluate.setTargetName(target.getTargetName());
            evaluate.setTargetType(target.getTargetType());
            evaluate.setExamineStandard(target.getExamineStandard());
            evaluate.setExamineHour(target.getExamineHour());
            evaluate.setScoreValue(target.getScoreValue());
            evaluate.setActualScore(actualScore); // 实际得分
            evaluate.setScoreTime(new Date());
            evaluate.setEvaluateType("0"); // 0=系统评价
            evaluate.setCreateTime(new Date());

            // 保存评价记录
            inspectionEvaluateMapper.insert(evaluate);
        }
    }

    // 计算时间差（单位：小时）
    private double calculateTimeDiff(String targetName,
                                     Date plannedStart, Date plannedEnd,
                                     Date actualStart, Date actualEnd) {
        if (plannedStart == null || plannedEnd == null ||
                actualStart == null || actualEnd == null) {
            log.warn("时间参数缺失，无法计算时间差");
            return 0.0;
        }

        long diffMillis;

        if ("实际开始时间 对比 计划开始时间".equals(targetName)) {
            diffMillis = actualStart.getTime() - plannedStart.getTime();
        } else if ("实际结束时间 对比 计划结束时间".equals(targetName)) {
            diffMillis = actualEnd.getTime() - plannedEnd.getTime();
        } else {
            log.warn("未知考核指标: {}", targetName);
            return 0.0;
        }

        return diffMillis / (1000.0 * 60 * 60); // 毫秒转小时
    }

    // 根据考核标准评分
    private BigDecimal evaluateScore(InspectionExamineTarget target, double diffHours) {
        // 获取配置值
        double examineHour = target.getExamineHour().doubleValue();
        String standard = target.getExamineStandard();
        BigDecimal scoreValue = target.getScoreValue();

        boolean pass = false;

        if ("小于等于".equals(standard)) {
            pass = (diffHours <= examineHour);
        } else if ("超过等于".equals(standard)) {
            pass = (diffHours >= examineHour);
        } else {
            log.warn("未知考核标准: {}", standard);
        }

        return pass ? scoreValue : BigDecimal.ZERO;
    }


    //运营驾驶舱---巡检完成率
    @Override
    public InspectionRecord getInspectionStats() {
        // 1. 获取总任务数（排除已删除的）
        QueryWrapper<InspectionRecord> totalWrapper = new QueryWrapper<>();
        totalWrapper.eq("del_flag", "0");
        int totalCount = Math.toIntExact(this.count(totalWrapper));

        // 2. 获取已完成任务数（状态为1和6）
        QueryWrapper<InspectionRecord> completedWrapper = new QueryWrapper<>();
        completedWrapper.eq("del_flag", "0")
                .in("task_status", Arrays.asList("1", "6"));
        int completedCount = Math.toIntExact(this.count(completedWrapper));

        // 3. 计算完成率（保留两位小数）
        BigDecimal completionRate = totalCount > 0 ?
                new BigDecimal(completedCount * 100.0 / totalCount)
                        .setScale(2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;

        // 4. 封装返回结果
        InspectionRecord record = new InspectionRecord();
        //总数
        record.setTotalCount(totalCount);
        //完成次数
        record.setCompletedCount(completedCount);
        //完成率
        record.setCompletionRate(String.valueOf(completionRate));

        return record;
    }

}
