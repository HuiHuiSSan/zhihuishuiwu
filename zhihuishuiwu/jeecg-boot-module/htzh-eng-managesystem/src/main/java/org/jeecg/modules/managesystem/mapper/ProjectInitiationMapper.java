package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.ProjectInitiation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 计划项目台账
 * @Author: jeecg-boot
 * @Date:   2025-07-29
 * @Version: V1.0
 */
public interface ProjectInitiationMapper extends BaseMapper<ProjectInitiation> {
    IPage<ProjectInitiation> queryJoin(Page<ProjectInitiation> page, @Param(Constants.WRAPPER) QueryWrapper<ProjectInitiation> queryWrapper);
}
