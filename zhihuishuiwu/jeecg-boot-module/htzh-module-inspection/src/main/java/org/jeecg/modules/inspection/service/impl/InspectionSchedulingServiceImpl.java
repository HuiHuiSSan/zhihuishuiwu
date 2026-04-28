package org.jeecg.modules.inspection.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.inspection.entity.InspectionScheduling;
import org.jeecg.modules.inspection.mapper.InspectionSchedulingMapper;
import org.jeecg.modules.inspection.service.IInspectionSchedulingService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 排班管理
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Service
public class InspectionSchedulingServiceImpl extends ServiceImpl<InspectionSchedulingMapper, InspectionScheduling> implements IInspectionSchedulingService {

    //我的值班列表
    @Override
    public IPage<InspectionScheduling> getMyDutyList(Page<InspectionScheduling> page, InspectionScheduling scheduling) {
        return baseMapper.getMyDutyList(page, scheduling);
    }
}
