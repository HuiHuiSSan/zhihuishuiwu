package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityImplementation;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 质量计划
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
public interface IQualityImplementationService extends IService<QualityImplementation> {
IPage<QualityImplementation> queryJoin(Page<QualityImplementation> page, QueryWrapper<QualityImplementation> wrapper);
}
