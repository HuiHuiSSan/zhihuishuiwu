package org.jeecg.modules.manage.pipeline.service;

import org.jeecg.modules.manage.pipeline.entity.PipeLineInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: pipe_line_info
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
public interface IPipeLineInfoService extends IService<PipeLineInfo> {

    /**
     * 检查管线名称是否已存在
     * @param pipelineName 管线名称
     * @param excludeId 排除的ID（用于修改时排除自身）
     * @return true-已存在，false-不存在
     */
    boolean checkPipelineNameExists(String pipelineName, String excludeId);

    void add(PipeLineInfo pipeLineInfo);

    void edit(PipeLineInfo pipeLineInfo);

    void delete(String id);
}
