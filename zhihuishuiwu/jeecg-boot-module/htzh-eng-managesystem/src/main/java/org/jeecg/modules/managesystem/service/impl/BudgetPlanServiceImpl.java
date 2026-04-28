package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.BudgetPlan;
import org.jeecg.modules.managesystem.mapper.BudgetPlanMapper;
import org.jeecg.modules.managesystem.service.IBudgetPlanService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 预算计划
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Service
public class BudgetPlanServiceImpl extends ServiceImpl<BudgetPlanMapper, BudgetPlan> implements IBudgetPlanService {

    @Override
    public IPage<BudgetPlan> queryJoin(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper) {
        return baseMapper.queryJoin(page, wrapper);
    }

    @Override
    public List<BudgetPlan> queryPlanPrices(BudgetPlan budgetPlan) {
        return baseMapper.queryPlanPrices(budgetPlan);
    }

    @Override
    public IPage<BudgetPlan> queryPricesPlanPageList(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper) {
        return baseMapper.queryPricesPlanPageList(page,wrapper);
    }

    @Override
    public IPage<BudgetPlan> queryPricesPaymentPageList(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper) {
        return baseMapper.queryPricesPaymentPageList(page,wrapper);
    }

    @Override
    public IPage<BudgetPlan> queryQuarterPlanPageList(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper) {
        return baseMapper.queryQuarterPlanPageList(page,wrapper);
    }

    @Override
    public IPage<BudgetPlan> queryQuarterPaymentPageList(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper) {
        return baseMapper.queryQuarterPaymentPageList(page,wrapper);
    }
}
