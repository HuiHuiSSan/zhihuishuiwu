package org.jeecg.modules.leakage.dmainfo.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.leakage.dmainfo.entity.LeakageDmaInfo;
import org.jeecg.modules.leakage.dmainfo.mapper.LeakageDmaInfoMapper;
import org.jeecg.modules.leakage.dmainfo.service.ILeakageDmaInfoService;
import org.jeecg.modules.leakage.dmaproject.entity.LeakageDmaProject;
import org.jeecg.modules.leakage.dmaproject.service.ILeakageDmaProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: leakage_dma_info
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
@Service
public class LeakageDmaInfoServiceImpl extends ServiceImpl<LeakageDmaInfoMapper, LeakageDmaInfo> implements ILeakageDmaInfoService {

    @Autowired
    private ILeakageDmaProjectService leakageDmaProjectService;

    @Autowired
    private LeakageDmaInfoMapper leakageDmaInfoMapper;

    @Override
    public void add(LeakageDmaInfo leakageDmaInfo) {
        String id =IdUtil.getSnowflakeNextIdStr();
        leakageDmaInfo.setPartitionCode("dma"+id);
        if (leakageDmaInfo.getParentDmaId()!=null){
            String partitionLevel = leakageDmaInfoMapper.selectById(leakageDmaInfo.getParentDmaId()).getPartitionLevel();
            leakageDmaInfo.setPartitionLevel((Integer.parseInt(partitionLevel)+1)+"");
        }else {
            leakageDmaInfo.setPartitionLevel("1");
        }
        super.save(leakageDmaInfo);
        saveDmaProject(leakageDmaInfo);
    }

    @Override
    public void edit(LeakageDmaInfo leakageDmaInfo) {
        super.updateById(leakageDmaInfo);
        leakageDmaProjectService.remove(new LambdaQueryWrapper<LeakageDmaProject>().eq(LeakageDmaProject::getDmaInfoId, leakageDmaInfo.getId()));
        saveDmaProject(leakageDmaInfo);
    }

    @Override
    public void delete(String id) {
        super.removeById(id);
        leakageDmaProjectService.remove(new LambdaQueryWrapper<LeakageDmaProject>().eq(LeakageDmaProject::getDmaInfoId, id));
    }

    @Override
    public List<LeakageDmaInfo> listGrade() {
        List<LeakageDmaInfo> allDmaList = leakageDmaInfoMapper.listGrade();
        return buildTreeStructure(allDmaList);
    }

    public List<LeakageDmaInfo> listWithParentName(QueryWrapper<LeakageDmaInfo> queryWrapper) {
        return leakageDmaInfoMapper.selectList(queryWrapper);
    }

    @Override
    public List<LeakageDmaInfo> selectOne(String dmaInfoId) {
        return leakageDmaInfoMapper.selectInfo(dmaInfoId);
    }

    /**
     * 构建树形结构
     * @param allDmaList 所有DMA分区数据
     * @return 树形结构的DMA分区列表
     */
    private List<LeakageDmaInfo> buildTreeStructure(List<LeakageDmaInfo> allDmaList) {
        // 创建ID到对象的映射
        Map<String, LeakageDmaInfo> dmaMap = new HashMap<>();
        List<LeakageDmaInfo> rootList = new ArrayList<>();

        // 将所有DMA分区放入Map中
        for (LeakageDmaInfo dma : allDmaList) {
            dmaMap.put(dma.getId(), dma);
        }

        // 构建树形结构
        for (LeakageDmaInfo dma : allDmaList) {
            if (dma.getParentDmaId() == null || dma.getParentDmaId().isEmpty()) {
                // 父DMA ID为空，说明是一级分区
                rootList.add(dma);
            } else {
                // 有父DMA ID，添加到父分区的子列表中
                LeakageDmaInfo parentDma = dmaMap.get(dma.getParentDmaId());
                if (parentDma != null) {
                    if (parentDma.getChildren() == null) {
                        parentDma.setChildren(new ArrayList<>());
                    }
                    parentDma.getChildren().add(dma);
                }
            }
        }

        return rootList;
    }


    private boolean saveDmaProject(LeakageDmaInfo leakageDmaInfo){
        if (leakageDmaInfo.getProjectDeviceId()!=null&&leakageDmaInfo.getProjectDeviceId().size()>0) {
            List<LeakageDmaProject> leakageDmaProjectList = leakageDmaInfo.getProjectDeviceId()
                    .stream()
                    .map(projectDeviceId -> {
                        LeakageDmaProject leakageDmaProject = new LeakageDmaProject();
                        leakageDmaProject.setDmaInfoId(leakageDmaInfo.getId());
                        leakageDmaProject.setProjectDeviceId(projectDeviceId);
                        return leakageDmaProject;
                    })
                    .collect(Collectors.toList());

            return leakageDmaProjectService.saveBatch(leakageDmaProjectList);
        }
        return true;
    }

    @Override
    public List<Map<String, Object>> getDmaZoneLevelStatistics() {
        // 使用原生SQL查询分区等级统计
        return baseMapper.getDmaZoneLevelStatistics();
    }
}
