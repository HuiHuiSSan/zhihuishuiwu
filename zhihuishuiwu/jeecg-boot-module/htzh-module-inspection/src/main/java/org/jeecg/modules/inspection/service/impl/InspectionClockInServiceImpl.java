package org.jeecg.modules.inspection.service.impl;

import lombok.val;
import org.jeecg.modules.inspection.entity.InspectionClockIn;
import org.jeecg.modules.inspection.mapper.InspectionClockInMapper;
import org.jeecg.modules.inspection.mapper.InspectionRecordMapper;
import org.jeecg.modules.inspection.mapper.InspectionTrajectoryMapper;
import org.jeecg.modules.inspection.service.IInspectionClockInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.time.ZoneId;
import java.util.Date;

/**
 * @Description: 巡检打卡记录
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Service
public class InspectionClockInServiceImpl extends ServiceImpl<InspectionClockInMapper, InspectionClockIn> implements IInspectionClockInService {

}
