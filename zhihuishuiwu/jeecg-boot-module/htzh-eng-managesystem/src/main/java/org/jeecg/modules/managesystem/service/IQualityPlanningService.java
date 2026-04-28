package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityPlanning;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 质量策划
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
public interface IQualityPlanningService extends IService<QualityPlanning> {
IPage<QualityPlanning> queryJoin(Page<QualityPlanning> page, QueryWrapper<QualityPlanning> queryWrapper);
}
