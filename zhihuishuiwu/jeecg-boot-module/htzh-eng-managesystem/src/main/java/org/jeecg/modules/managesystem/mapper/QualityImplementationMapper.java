package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.QualityImplementation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 质量计划
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
public interface QualityImplementationMapper extends BaseMapper<QualityImplementation> {
IPage<QualityImplementation> queryJoin(Page<QualityImplementation> page, @Param(Constants.WRAPPER) QueryWrapper<QualityImplementation> wrapper);
}
