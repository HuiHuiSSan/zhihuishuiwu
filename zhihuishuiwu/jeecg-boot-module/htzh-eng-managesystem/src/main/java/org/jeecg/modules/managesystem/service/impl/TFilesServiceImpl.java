package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.mapper.TFilesMapper;
import org.jeecg.modules.managesystem.service.ITFilesService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 工程档案
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
@Service
public class TFilesServiceImpl extends ServiceImpl<TFilesMapper, TFiles> implements ITFilesService {

    @Override
    public List<TFiles> getList(TFiles tFiles)
    {
        return baseMapper.getList(tFiles);
    }

    @Override
    public List<TFiles> getListByPid(TFiles tFiles) {
        QueryWrapper<TFiles> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("pid", tFiles.getPid());
        queryWrapper.eq("type", tFiles.getType());
        queryWrapper.eq("file_type", tFiles.getFileType());
//        queryWrapper.eq("del_flag", "0");
        return this.list(queryWrapper);
    }
    @Override
    public IPage<TFiles> queryJoin(Page<TFiles> page, QueryWrapper<TFiles> queryWrapper, String projectCode) {
        return baseMapper.queryJoin(page,queryWrapper,projectCode);
    }

}
