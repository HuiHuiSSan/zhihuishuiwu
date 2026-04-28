package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.CompletionSettlement;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.xml.namespace.QName;

/**
 * @Description: 竣工结算
 * @Author: jeecg-boot
 * @Date:   2025-08-04
 * @Version: V1.0
 */
public interface ICompletionSettlementService extends IService<CompletionSettlement> {
IPage<CompletionSettlement> queryJoin(Page<CompletionSettlement> page, QueryWrapper<CompletionSettlement> wrapper);
}
