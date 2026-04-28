package org.jeecg.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.api.dto.SysPostBo;
import org.jeecg.common.api.vo.SysPostVo;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.modules.system.entity.SysPosition;
import org.jeecg.modules.system.mapper.SysPositionMapper;
import org.jeecg.modules.system.service.ISysPositionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 职务表
 * @Author: jeecg-boot
 * @Date: 2019-09-19
 * @Version: V1.0
 */
@Service
public class SysPositionServiceImpl extends ServiceImpl<SysPositionMapper, SysPosition> implements ISysPositionService {

    @Override
    public SysPosition getByCode(String code) {
        LambdaQueryWrapper<SysPosition> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysPosition::getCode, code);
        return super.getOne(queryWrapper);
    }

    @Override
    public List<SysPosition> getPositionList(String userId) {
        return this.baseMapper.getPositionList(userId);
    }

    @Override
    public String getPositionName(List<String> postList) {
        List<SysPosition> positionNameList = this.baseMapper.getPositionName(postList);
        if (null != positionNameList && positionNameList.size()>0) {
            return positionNameList.stream().map(SysPosition::getName).collect(Collectors.joining(SymbolConstant.COMMA));
        }
        return "";
    }

    @Override
    public IPage<SysPostVo> selectPagePostList(SysPostBo bo, Page<SysPostVo> pageQuery) {
        // 1. 构建查询条件
        LambdaQueryWrapper<SysPosition> queryWrapper = new LambdaQueryWrapper<>();
        if (bo.getPostId() != null) {
            queryWrapper.eq(SysPosition::getId, String.valueOf(bo.getPostId()));
        }
        if (bo.getDeptId() != null) {
            queryWrapper.eq(SysPosition::getSysOrgCode, String.valueOf(bo.getDeptId()));
        }
        if (bo.getPostCode() != null && !bo.getPostCode().isEmpty()) {
            queryWrapper.like(SysPosition::getCode, bo.getPostCode());
        }
        if (bo.getPostName() != null && !bo.getPostName().isEmpty()) {
            queryWrapper.like(SysPosition::getName, bo.getPostName());
        }
        if (bo.getPostCategory() != null && !bo.getPostCategory().isEmpty()) {
            queryWrapper.eq(SysPosition::getPostRank, bo.getPostCategory());
        }
        // 排序
        queryWrapper.orderByAsc(SysPosition::getCreateTime);

        // 2. 分页查询
        Page<SysPosition> positionPage = new Page<>(pageQuery.getSize(),pageQuery.getCurrent());
        IPage<SysPosition> pageResult = this.baseMapper.selectPage(positionPage, queryWrapper);

        // 3. 转换为SysPostVo
        List<SysPostVo> voList = new ArrayList<>();
        for (SysPosition position : pageResult.getRecords()) {
            SysPostVo vo = new SysPostVo();
            vo.setPostId(position.getId());
            vo.setDeptId(position.getSysOrgCode());
            vo.setPostCode(position.getCode());
            vo.setPostName(position.getName());
            vo.setPostCategory(position.getPostRank());
            vo.setCreateTime(position.getCreateTime());
            // 其他字段如有需要可补充
            voList.add(vo);
        }

        // 4. 封装返回
        Page<SysPostVo> voPage = new Page<>(pageQuery.getSize(),pageQuery.getCurrent(), pageResult.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }
}
