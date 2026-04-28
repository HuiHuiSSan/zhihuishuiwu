package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.PricesPlan;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 预算计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-08
 * @Version: V1.0
 */
public interface IPricesPlanService extends IService<PricesPlan> {
IPage<PricesPlan> queryPricesPlanPageList(Page<PricesPlan> page, QueryWrapper<PricesPlan> queryWrapper,String projectCode);
IPage<PricesPlan> queryQuarterPlanPageList(Page<PricesPlan> page, QueryWrapper<PricesPlan> queryWrapper,String projectCode);
}
