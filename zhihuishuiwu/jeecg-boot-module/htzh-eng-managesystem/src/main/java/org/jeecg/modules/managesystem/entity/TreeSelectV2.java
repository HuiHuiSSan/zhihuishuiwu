package org.jeecg.modules.managesystem.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.jeecg.modules.managesystem.mapper.XzqhManageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Treeselect树结构实体类
 * 
 * @author ruoyi
 */

@Component
public class TreeSelectV2 implements Serializable
{
    @Autowired
    private XzqhManageMapper xzqhManageMapper;

    private static TreeSelectV2 treeSelect;

    @PostConstruct
    private void init(){
        treeSelect = this;
        treeSelect.xzqhManageMapper = this.xzqhManageMapper;
    }

    private static final long serialVersionUID = 1L;

    /** 节点ID */
    private Long id;

    /** 节点名称 */
    private String label;

    /** 节点编号 */
    private String code;

    /** 节点级别 */
    private String level;

    /** 节点序号 */
    private Long sort;

    /** 子节点 */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<TreeSelectV2> children;

    private static int number = 0;

    public TreeSelectV2()
    {

    }


    public TreeSelectV2(org.jeecg.modules.managesystem.entity.XzqhManage xzqhManage)
    {

        this.id = xzqhManage.getId();
        this.label = xzqhManage.getXzqhName();
        this.code = xzqhManage.getXzqhCode();
        this.level = xzqhManage.getLevel();
        this.sort = xzqhManage.getOrderNum();
        this.children = xzqhManage.getChildren().stream().map(TreeSelectV2::new).collect(Collectors.toList());


    }


    private void getTotalNum(Long id, List<TreeSelectV2> children){

        org.jeecg.modules.managesystem.entity.XzqhManage xzqhManage = treeSelect.xzqhManageMapper.selectXzqhManageById(id);
        number += xzqhManage.getNum();
        if (children.size() == 0) {
            return ;
        }
        for (TreeSelectV2 xzqh : children) {
                getTotalNum(xzqh.id, xzqh.children);
        }

    }


    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getLabel()
    {
        return label;
    }

    public void setLabel(String label)
    {
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Long getSort() {
        return sort;
    }

    public void setSort(Long sort) {
        this.sort = sort;
    }

    public List<TreeSelectV2> getChildren()
    {
        return children;
    }

    public void setChildren(List<TreeSelectV2> children)
    {
        this.children = children;
    }
}
