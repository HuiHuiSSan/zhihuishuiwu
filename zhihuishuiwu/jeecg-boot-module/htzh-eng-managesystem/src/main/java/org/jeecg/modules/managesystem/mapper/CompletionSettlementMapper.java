package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import ch.qos.logback.classic.pattern.ClassNameOnlyAbbreviator;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.CompletionSettlement;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 竣工结算
 * @Author: jeecg-boot
 * @Date:   2025-08-04
 * @Version: V1.0
 */
public interface CompletionSettlementMapper extends BaseMapper<CompletionSettlement> {
IPage<CompletionSettlement> queryJoin(Page<CompletionSettlement> page, @Param(Constants.WRAPPER) QueryWrapper<CompletionSettlement> wrapper);
}
