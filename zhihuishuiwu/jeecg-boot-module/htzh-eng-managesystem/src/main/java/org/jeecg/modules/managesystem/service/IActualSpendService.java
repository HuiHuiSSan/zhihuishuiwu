package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ActualSpend;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.management.Query;

/**
 * @Description: 支付计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-14
 * @Version: V1.0
 */
public interface IActualSpendService extends IService<ActualSpend> {
    IPage<ActualSpend>queryPricesPaymentPageList(Page<ActualSpend> page,QueryWrapper<ActualSpend> queryWrapper,String projectCode);
    IPage<ActualSpend>queryQuarterPaymentPageList(Page<ActualSpend> page,QueryWrapper<ActualSpend> queryWrapper,String projectCode);

}
