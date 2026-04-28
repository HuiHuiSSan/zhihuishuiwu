package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.ActualSpend;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import javax.management.Query;

/**
 * @Description: 支付计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-14
 * @Version: V1.0
 */
public interface ActualSpendMapper extends BaseMapper<ActualSpend> {
    IPage<ActualSpend> queryPricesPaymentPageList(Page<ActualSpend> page, @Param(Constants.WRAPPER) QueryWrapper<ActualSpend> queryWrapper,String projectCode);
    IPage<ActualSpend> queryQuarterPaymentPageList(Page<ActualSpend> page, @Param(Constants.WRAPPER) QueryWrapper<ActualSpend> queryWrapper,String projectCode);

}
