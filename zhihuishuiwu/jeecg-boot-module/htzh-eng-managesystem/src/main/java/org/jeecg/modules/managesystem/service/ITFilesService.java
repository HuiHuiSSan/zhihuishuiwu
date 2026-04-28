package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.TFiles;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 工程档案
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
public interface ITFilesService extends IService<TFiles> {

    List<TFiles> getList(TFiles tFiles);
    List<TFiles> getListByPid(TFiles tFiles);
    IPage<TFiles> queryJoin(Page<TFiles> page, QueryWrapper<TFiles> queryWrapper, String projectCode);
}
