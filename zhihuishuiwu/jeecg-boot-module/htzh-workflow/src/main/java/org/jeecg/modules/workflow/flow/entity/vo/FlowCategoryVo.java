package org.jeecg.modules.workflow.flow.entity.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.jeecg.modules.workflow.flow.common.constant.FlowConstant;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 流程分类视图对象 wf_category
 *
 * @author may
 * @date 2023-06-27
 */
@Data

public class FlowCategoryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 流程分类ID
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long categoryId;

    /**
     * 父级分类id
     */

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long parentId;

    /**
     * 父级分类名称
     */
    private String parentName;

    /**
     * 祖级列表
     */
    private String ancestors;

    /**
     * 流程分类名称
     */
    private String categoryName;

    /**
     * 显示顺序
     */
    private Long orderNum;

    /**
     * 创建时间
     */
    private Date createTime;

}
