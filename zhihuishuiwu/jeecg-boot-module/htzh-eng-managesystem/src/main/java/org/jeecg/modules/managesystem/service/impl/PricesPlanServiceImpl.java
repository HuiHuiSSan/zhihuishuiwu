package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.PricesPlan;
import org.jeecg.modules.managesystem.mapper.PricesPlanMapper;
import org.jeecg.modules.managesystem.service.IPricesPlanService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 预算计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-08
 * @Version: V1.0
 */
@Service
public class PricesPlanServiceImpl extends ServiceImpl<PricesPlanMapper, PricesPlan> implements IPricesPlanService {

    @Override
    public IPage<PricesPlan> queryPricesPlanPageList(Page<PricesPlan> page, QueryWrapper<PricesPlan> queryWrapper,String projectCode) {
        return baseMapper.queryPricesPlanPageList(page,queryWrapper,projectCode);
    }
    @Override
    public IPage<PricesPlan> queryQuarterPlanPageList(Page<PricesPlan> page, QueryWrapper<PricesPlan> queryWrapper,String projectCode) {
        return baseMapper.queryQuarterPlanPageList(page,queryWrapper,projectCode);
    }

}
