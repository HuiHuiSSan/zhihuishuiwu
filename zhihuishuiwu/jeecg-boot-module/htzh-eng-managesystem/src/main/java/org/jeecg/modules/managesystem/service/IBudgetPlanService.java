package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.BudgetPlan;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 预算计划
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
public interface IBudgetPlanService extends IService<BudgetPlan> {
IPage<BudgetPlan> queryJoin(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper);
List<BudgetPlan> queryPlanPrices(BudgetPlan budgetPlan);
IPage<BudgetPlan> queryPricesPlanPageList(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper);
IPage<BudgetPlan> queryPricesPaymentPageList(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper);
IPage<BudgetPlan> queryQuarterPlanPageList(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper);
IPage<BudgetPlan> queryQuarterPaymentPageList(Page<BudgetPlan> page, QueryWrapper<BudgetPlan> wrapper);
}
