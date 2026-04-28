package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.QualityImprovement;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 质量整改
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
public interface QualityImprovementMapper extends BaseMapper<QualityImprovement> {
IPage<QualityImprovement> queryJoin (Page<QualityImprovement> page, @Param(Constants.WRAPPER) QueryWrapper<QualityImprovement> wrapper);
}
