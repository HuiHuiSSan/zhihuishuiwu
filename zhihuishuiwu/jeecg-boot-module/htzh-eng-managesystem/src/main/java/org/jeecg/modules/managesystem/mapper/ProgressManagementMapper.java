package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.ProgressManagement;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 进度管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
public interface ProgressManagementMapper extends BaseMapper<ProgressManagement> {
IPage<ProgressManagement> queryJoin(Page<ProgressManagement> page, @Param(Constants.WRAPPER) QueryWrapper<ProgressManagement> wrapper);
}
