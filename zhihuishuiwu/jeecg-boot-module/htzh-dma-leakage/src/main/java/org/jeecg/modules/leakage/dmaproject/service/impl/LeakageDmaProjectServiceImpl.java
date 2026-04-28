package org.jeecg.modules.leakage.dmaproject.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.modules.leakage.dmaproject.entity.LeakageDmaProject;
import org.jeecg.modules.leakage.dmaproject.mapper.LeakageDmaProjectMapper;
import org.jeecg.modules.leakage.dmaproject.service.ILeakageDmaProjectService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: leakage_dma_project
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
@Service
public class LeakageDmaProjectServiceImpl extends ServiceImpl<LeakageDmaProjectMapper, LeakageDmaProject> implements ILeakageDmaProjectService {

    @Override
    public void add(JSONObject jsonObject) {
        String dmaInfoId = jsonObject.getString("dmaInfoId");
        super.remove(new LambdaQueryWrapper<LeakageDmaProject>().eq(LeakageDmaProject::getDmaInfoId,dmaInfoId));
        List<String> deviceIdList = jsonObject.getJSONArray("projectDeviceIdList").toJavaList(String.class);
        List<LeakageDmaProject> projectList =new ArrayList<>();
        deviceIdList.forEach(i->{
            LeakageDmaProject leakageDmaProject = new LeakageDmaProject();
            leakageDmaProject.setDmaInfoId(dmaInfoId);
            leakageDmaProject.setProjectDeviceId(i);
            projectList.add(leakageDmaProject);
        });
        super.saveBatch(projectList);
    }
}
