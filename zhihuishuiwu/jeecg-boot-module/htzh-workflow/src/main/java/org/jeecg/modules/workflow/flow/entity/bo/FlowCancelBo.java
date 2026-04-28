package org.jeecg.modules.workflow.flow.entity.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 撤销任务请求对象
 *
 * @author may
 */
@Data
public class FlowCancelBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private String businessId;

    /**
     * 办理意见
     */
    private String message;
}
