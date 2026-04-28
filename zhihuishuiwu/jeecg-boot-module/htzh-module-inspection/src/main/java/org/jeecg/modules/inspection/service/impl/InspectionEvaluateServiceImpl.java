package org.jeecg.modules.inspection.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.inspection.entity.InspectionEvaluate;
import org.jeecg.modules.inspection.mapper.InspectionEvaluateMapper;
import org.jeecg.modules.inspection.service.IInspectionEvaluateService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 系统/人工评价
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Service
public class InspectionEvaluateServiceImpl extends ServiceImpl<InspectionEvaluateMapper, InspectionEvaluate> implements IInspectionEvaluateService {

    //考核评价列表
    @Override
    public IPage<InspectionEvaluate> getEvaluateStatByExecutor(Page<InspectionEvaluate> page, InspectionEvaluate evaluate) {
        return baseMapper.getEvaluateStatByExecutor(page, evaluate);
    }

}
