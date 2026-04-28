package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.QualityAccident;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 质量事故
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
public interface QualityAccidentMapper extends BaseMapper<QualityAccident> {
IPage<QualityAccident> queryJoin(Page<QualityAccident> page, @Param(Constants.WRAPPER) QueryWrapper<QualityAccident> wrapper);
}
