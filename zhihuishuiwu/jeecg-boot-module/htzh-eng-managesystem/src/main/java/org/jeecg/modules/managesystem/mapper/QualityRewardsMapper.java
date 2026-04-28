package org.jeecg.modules.managesystem.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.QualityRewards;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 质量奖惩
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
public interface QualityRewardsMapper extends BaseMapper<QualityRewards> {
IPage<QualityRewards> queryJoin(Page<QualityRewards> page, @Param(Constants.WRAPPER) QueryWrapper<QualityRewards> queryWrapper);
}
