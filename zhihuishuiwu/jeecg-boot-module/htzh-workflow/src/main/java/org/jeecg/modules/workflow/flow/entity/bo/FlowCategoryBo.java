package org.jeecg.modules.workflow.flow.entity.bo;


import lombok.Data;

/**
 * 流程分类业务对象 wf_category
 *
 * @author may
 * @date 2023-06-27
 */
@Data
public class FlowCategoryBo  {

    /**
     * 流程分类ID
     */
    private Long categoryId;

    /**
     * 父流程分类id
     */
    private Long parentId;

    /**
     * 流程分类名称
     */
    private String categoryName;

    /**
     * 显示顺序
     */
    private Long orderNum;

}
