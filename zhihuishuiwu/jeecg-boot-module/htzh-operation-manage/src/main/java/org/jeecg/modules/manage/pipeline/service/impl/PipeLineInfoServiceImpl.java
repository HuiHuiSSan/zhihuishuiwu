package org.jeecg.modules.manage.pipeline.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.manage.pipeline.entity.PipeLineInfo;
import org.jeecg.modules.manage.pipeline.mapper.PipeLineInfoMapper;
import org.jeecg.modules.manage.pipeline.service.IPipeLineInfoService;
import org.jeecg.modules.manage.pipelinepath.entity.PipeLinePath;
import org.jeecg.modules.manage.pipelinepath.service.IPipeLinePathService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.jeecg.common.util.oConvertUtils;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: pipe_line_info
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
@Service
public class PipeLineInfoServiceImpl extends ServiceImpl<PipeLineInfoMapper, PipeLineInfo> implements IPipeLineInfoService {
    @Autowired
    private IPipeLinePathService pipeLinePathService;

    @Override
    public boolean checkPipelineNameExists(String pipelineName, String excludeId) {
        QueryWrapper<PipeLineInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("pipeline_name", pipelineName);
        
        // 如果是修改操作，需要排除当前记录
        if (oConvertUtils.isNotEmpty(excludeId)) {
            queryWrapper.ne("id", excludeId);
        }
        
        return this.count(queryWrapper) > 0;
    }

    @Override
    public void add(PipeLineInfo pipeLineInfo) {
        super.save(pipeLineInfo);
        if(pipeLineInfo.getPath()!=null&&!pipeLineInfo.getPath().isEmpty()){
            List<PipeLinePath> pipeLinePathList =new ArrayList<>();
            pipeLineInfo.getPath().forEach(pathList -> {
                PipeLinePath pipeLinePath = new PipeLinePath();
                BeanUtils.copyProperties(pathList,pipeLinePath);
                pipeLinePath.setLineInfoId(pipeLineInfo.getId());
                pipeLinePathList.add(pipeLinePath);
            });
            pipeLinePathService.saveBatch(pipeLinePathList);
        }
    }

    @Override
    public void edit(PipeLineInfo pipeLineInfo) {
        super.updateById(pipeLineInfo);
        pipeLinePathService.remove(new LambdaQueryWrapper<PipeLinePath>().eq(PipeLinePath::getLineInfoId,pipeLineInfo.getId()));
        if(!pipeLineInfo.getPath().isEmpty()){
            List<PipeLinePath> pipeLinePathList =new ArrayList<>();
            pipeLineInfo.getPath().forEach(pathList -> {
                PipeLinePath pipeLinePath = new PipeLinePath();
                BeanUtils.copyProperties(pathList,pipeLinePath);
                pipeLinePath.setLineInfoId(pipeLineInfo.getId());
                pipeLinePathList.add(pipeLinePath);
            });
            pipeLinePathService.saveBatch(pipeLinePathList);
        }
    }

    @Override
    public void delete(String id) {
        super.removeById(id);
        pipeLinePathService.remove(new LambdaQueryWrapper<PipeLinePath>().eq(PipeLinePath::getLineInfoId,id));

    }
}
