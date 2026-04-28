package org.jeecg.modules.workflow.flow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.dromara.warm.flow.orm.entity.FlowDefinition;
import org.jeecg.modules.workflow.flow.entity.vo.FlowDefinitionVo;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

/**
 * 流程定义 服务层
 *
 * @author may
 */
public interface IFlwDefinitionService extends IService<FlowDefinition> {

    /**
     * 发布流程定义
     *
     * @param id 流程定义id
     * @return 结果
     */
    boolean publish(Long id);
    /**
     * 删除流程定义
     *
     * @param ids 流程定义id
     * @return 结果
     */
    boolean removeDef(List<Long> ids);

    /**
     * 新增租户流程定义
     *
     * @param tenantId 租户id
     */
    void syncDef(String tenantId);

    Result<IPage<FlowDefinitionVo>> unPublishList(FlowDefinition flowDefinition, Integer pageNo, Integer pageSize, HttpServletRequest req);

    IPage<FlowDefinitionVo> queryList(FlowDefinition flowDefinition, Integer pageNo, Integer pageSize, HttpServletRequest req);
}
