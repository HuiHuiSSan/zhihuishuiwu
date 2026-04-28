package org.jeecg.modules.leakage.dmaproject.service;

import com.alibaba.fastjson2.JSONObject;
import org.jeecg.modules.leakage.dmaproject.entity.LeakageDmaProject;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: leakage_dma_project
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
public interface ILeakageDmaProjectService extends IService<LeakageDmaProject> {

    void add(JSONObject jsonObject);

}
