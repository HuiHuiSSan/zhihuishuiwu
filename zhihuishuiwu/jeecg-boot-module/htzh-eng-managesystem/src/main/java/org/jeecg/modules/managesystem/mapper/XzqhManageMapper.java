package org.jeecg.modules.managesystem.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.managesystem.entity.XzqhManage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 行政区划表
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
public interface XzqhManageMapper extends BaseMapper<XzqhManage> {

    /**
     * 查询行政区划
     *
     * @param id 行政区划主键
     * @return 行政区划
     */
    XzqhManage selectXzqhManageById(Long id);

    /**
     * 查询行政区划列表
     *
     * @param xzqhManage 行政区划
     * @return 行政区划集合
     */
    List<XzqhManage> selectXzqhManageList(XzqhManage xzqhManage);
}
