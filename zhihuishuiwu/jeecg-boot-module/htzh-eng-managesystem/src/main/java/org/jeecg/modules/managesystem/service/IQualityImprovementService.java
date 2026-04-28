package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityImprovement;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 质量整改
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
public interface IQualityImprovementService extends IService<QualityImprovement> {
IPage<QualityImprovement> queryJoin (Page<QualityImprovement> page, QueryWrapper<QualityImprovement> wrapper);
}
