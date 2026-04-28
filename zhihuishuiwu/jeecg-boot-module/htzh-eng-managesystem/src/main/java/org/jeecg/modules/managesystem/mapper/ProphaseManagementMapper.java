package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.ProjectInitiation;
import org.jeecg.modules.managesystem.entity.ProphaseManagement;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 前期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
public interface ProphaseManagementMapper extends BaseMapper<ProphaseManagement> {

    IPage<ProphaseManagement> queryJoin(Page<ProphaseManagement> page, @Param(Constants.WRAPPER) QueryWrapper<ProphaseManagement> queryWrapper, String projectCode);
}
