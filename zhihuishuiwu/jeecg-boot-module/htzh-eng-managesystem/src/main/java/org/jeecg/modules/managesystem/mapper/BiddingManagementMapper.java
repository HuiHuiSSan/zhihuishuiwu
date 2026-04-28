package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.BiddingManagement;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 工程招投标管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
public interface BiddingManagementMapper extends BaseMapper<BiddingManagement> {

    IPage<BiddingManagement> queryJoin(Page<BiddingManagement> page, @Param(Constants.WRAPPER) QueryWrapper<BiddingManagement> wrapper);
}
