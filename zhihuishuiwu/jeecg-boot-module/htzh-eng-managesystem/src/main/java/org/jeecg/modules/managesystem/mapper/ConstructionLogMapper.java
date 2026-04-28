package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.ConstructionLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 施工日志
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
public interface ConstructionLogMapper extends BaseMapper<ConstructionLog> {
IPage<ConstructionLog> queryJoin(Page<ConstructionLog> page, @Param(Constants.WRAPPER) QueryWrapper wrapper);
}
