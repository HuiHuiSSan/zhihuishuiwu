package org.jeecg.modules.managesystem.service.impl;

import org.jeecg.modules.managesystem.entity.TreeSelectV2;
import org.jeecg.modules.managesystem.entity.XzqhManage;
import org.jeecg.modules.managesystem.mapper.XzqhManageMapper;
import org.jeecg.modules.managesystem.service.IXzqhManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 行政区划表
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
@Service
public class XzqhManageServiceImpl extends ServiceImpl<XzqhManageMapper, XzqhManage> implements IXzqhManageService {
    @Autowired
    private XzqhManageMapper xzqhManageMapper;
    @Override
    public List<XzqhManage> selectXzqhManageList(XzqhManage xzqhManage) {
        return xzqhManageMapper.selectXzqhManageList(xzqhManage);
    }
    /**
     * 构建前端所需要下拉树结构
     *
     * @param types 区域列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelectV2> buildTreeSelect(List<XzqhManage> types)
    {
        List<XzqhManage> xzqhManageTrees = buildTree(types);
        return xzqhManageTrees.stream().map(TreeSelectV2::new).collect(Collectors.toList());
    }
    @Override
    public List<XzqhManage> buildTree(List<XzqhManage> types) {
        List<XzqhManage> returnList = new ArrayList<XzqhManage>();
        List<Long> tempList = new ArrayList<Long>();
        for (XzqhManage xzqhManage : types) {
            tempList.add(xzqhManage.getId());
        }
        for (XzqhManage xzqhManage : types) {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(xzqhManage.getParentId())) {
                recursionFn(types, xzqhManage);
                returnList.add(xzqhManage);
            }
        }
        if (returnList.isEmpty()) {
            returnList = types;
        }
        return returnList;
    }
    /**
     * 递归列表
     */
    private void recursionFn(List<XzqhManage> list, XzqhManage t)
    {
        // 得到子节点列表
        List<XzqhManage> childList = getChildList(list, t);
        t.setChildren(childList);
        for (XzqhManage tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<XzqhManage> getChildList(List<XzqhManage> list, XzqhManage t)
    {
        List<XzqhManage> tlist = new ArrayList<XzqhManage>();
        Iterator<XzqhManage> it = list.iterator();
        while (it.hasNext())
        {
            XzqhManage n = (XzqhManage) it.next();
            if (Objects.nonNull(n.getParentId()) && n.getParentId().longValue() == t.getId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<XzqhManage> list, XzqhManage t)
    {
        return getChildList(list, t).size() > 0 ? true : false;
    }
}
