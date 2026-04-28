package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.PricesPlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 预算计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-08
 * @Version: V1.0
 */
public interface PricesPlanMapper extends BaseMapper<PricesPlan> {
    IPage<PricesPlan> queryPricesPlanPageList(Page<PricesPlan> page, @Param(Constants.WRAPPER) QueryWrapper<PricesPlan> queryWrapper,@Param("projectCode") String projectCode);
    IPage<PricesPlan> queryQuarterPlanPageList(Page<PricesPlan> page, @Param(Constants.WRAPPER) QueryWrapper<PricesPlan> queryWrapper,@Param("projectCode") String projectCode);
}
