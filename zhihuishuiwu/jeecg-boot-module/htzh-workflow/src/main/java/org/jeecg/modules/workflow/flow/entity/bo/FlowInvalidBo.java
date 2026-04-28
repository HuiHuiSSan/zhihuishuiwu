package org.jeecg.modules.workflow.flow.entity.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 作废请求对象
 *
 * @author may
 */
@Data
public class FlowInvalidBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 流程实例id
     */
    private Long id;

    /**
     * 审批意见
     */
    private String comment;
}
