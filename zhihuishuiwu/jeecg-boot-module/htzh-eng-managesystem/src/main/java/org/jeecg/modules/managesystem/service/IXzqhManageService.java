package org.jeecg.modules.managesystem.service;

import org.jeecg.modules.managesystem.entity.TreeSelectV2;
import org.jeecg.modules.managesystem.entity.XzqhManage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 行政区划表
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
public interface IXzqhManageService extends IService<XzqhManage> {

    /**
     * 构建前端所需要下拉树结构
     *
     * @param types 区域列表
     * @return 下拉树结构列表
     */
    public List<TreeSelectV2> buildTreeSelect(List<XzqhManage> types);
    /**
     * 查询行政区划列表
     *
     * @param xzqhManage 行政区划
     * @return 行政区划集合
     */
    List<XzqhManage> selectXzqhManageList(XzqhManage xzqhManage);

    /**
     * 构建前端所需要树结构
     *
     * @param types 区域列表
     * @return 树结构列表
     */
    public List<XzqhManage> buildTree(List<XzqhManage> types);
}
