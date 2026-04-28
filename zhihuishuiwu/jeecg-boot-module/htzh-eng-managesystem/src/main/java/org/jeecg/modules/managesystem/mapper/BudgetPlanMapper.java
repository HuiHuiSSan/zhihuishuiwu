package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.BudgetPlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 预算计划
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
public interface BudgetPlanMapper extends BaseMapper<BudgetPlan> {
IPage<BudgetPlan> queryJoin(Page<BudgetPlan> page, @Param(Constants.WRAPPER) QueryWrapper<BudgetPlan> wrapper);
IPage<BudgetPlan> queryPricesPlanPageList(Page<BudgetPlan> page, @Param(Constants.WRAPPER) QueryWrapper<BudgetPlan> wrapper);
IPage<BudgetPlan> queryPricesPaymentPageList(Page<BudgetPlan> page, @Param(Constants.WRAPPER) QueryWrapper<BudgetPlan> wrapper);
List<BudgetPlan> queryPlanPrices(@Param("plan")BudgetPlan plan);
IPage<BudgetPlan> queryQuarterPlanPageList(Page<BudgetPlan> page, @Param(Constants.WRAPPER) QueryWrapper<BudgetPlan> wrapper);
IPage<BudgetPlan> queryQuarterPaymentPageList(Page<BudgetPlan> page, @Param(Constants.WRAPPER) QueryWrapper<BudgetPlan> wrapper);
}
