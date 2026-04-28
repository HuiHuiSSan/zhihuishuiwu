package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.ConstructionStatus;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 施工任务表
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
public interface ConstructionStatusMapper extends BaseMapper<ConstructionStatus> {
IPage<ConstructionStatus> queryJoin(Page<ConstructionStatus> page, QueryWrapper<ConstructionStatus> wrapper);
}
