package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityPlanning;
import org.jeecg.modules.managesystem.mapper.QualityPlanningMapper;
import org.jeecg.modules.managesystem.service.IQualityPlanningService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 质量策划
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
@Service
public class QualityPlanningServiceImpl extends ServiceImpl<QualityPlanningMapper, QualityPlanning> implements IQualityPlanningService {

    @Override
    public IPage<QualityPlanning> queryJoin(Page<QualityPlanning> page, QueryWrapper<QualityPlanning> queryWrapper) {
        return baseMapper.queryJoin(page,queryWrapper);
    }
}
