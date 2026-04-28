package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.models.info.Contact;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.QualityAcceptance;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 质量验收
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
public interface QualityAcceptanceMapper extends BaseMapper<QualityAcceptance> {
IPage<QualityAcceptance> queryJoin(Page<QualityAcceptance> page, @Param(Constants.WRAPPER) QueryWrapper<QualityAcceptance> wrapper);
}
