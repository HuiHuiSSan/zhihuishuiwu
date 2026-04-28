package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.TFiles;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 工程档案
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
public interface TFilesMapper extends BaseMapper<TFiles> {

    List<TFiles> getList(TFiles tFiles);

    /**
     * 删除附件
     *
     * @param type 类别
     * @param pid 主表id
     * @return 结果
     */
    public int deleteTFilesByPid(@Param("type") String type, @Param("pid") String pid);


    List<Long> selectArchiveIdsByFileTypes(
            @Param("type") String type,
            @Param("fileTypes") String[] fileTypes);
    IPage<TFiles> queryJoin(Page<TFiles> page, @Param(Constants.WRAPPER)QueryWrapper<TFiles> queryWrapper,String projectCode);
}
