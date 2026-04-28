package org.jeecg.modules.manage.workorder.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.manage.workorder.entity.ServiceArea;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaRegion;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaUserVo;
import org.jeecg.modules.manage.workorder.service.IServiceAreaRegionService;
import org.jeecg.modules.manage.workorder.service.IServiceAreaService;
import org.jeecg.modules.manage.workorder.service.IServiceAreaUserService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * @Description: 客服片区与片区负责人
 * @Author: jeecg-boot
 * @Date: 2025-02
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping("/workorder/serviceArea")
@RequiredArgsConstructor
public class ServiceAreaController {

    private final IServiceAreaService serviceAreaService;
    private final IServiceAreaUserService serviceAreaUserService;
    private final IServiceAreaRegionService serviceAreaRegionService;

    @GetMapping("/list")
    public Result<IPage<ServiceArea>> list(ServiceArea query,
                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                          @RequestParam(name = "pageSize", defaultValue = "100") Integer pageSize,
                                          HttpServletRequest req) {
        QueryWrapper<ServiceArea> qw = QueryGenerator.initQueryWrapper(query, req.getParameterMap());
        qw.orderByAsc("sort_order").orderByDesc("create_time");
        Page<ServiceArea> page = new Page<>(pageNo, pageSize);
        return Result.OK(serviceAreaService.page(page, qw));
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody ServiceArea entity) {
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                entity.setCreateBy(loginUser.getUsername());
                entity.setSysOrgCode(loginUser.getOrgCode());
            }
            entity.setCreateTime(new Date());
            serviceAreaService.save(entity);
            return Result.OK("新增成功！");
        } catch (Exception e) {
            log.error("新增片区失败", e);
            return Result.error("新增失败: " + e.getMessage());
        }
    }

    @PutMapping("/edit")
    public Result<String> edit(@RequestBody ServiceArea entity) {
        ServiceArea db = serviceAreaService.getById(entity.getId());
        if (db == null) {
            return Result.error("未找到对应片区");
        }
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                entity.setUpdateBy(loginUser.getUsername());
            }
            entity.setCreateBy(db.getCreateBy());
            entity.setCreateTime(db.getCreateTime());
            entity.setSysOrgCode(db.getSysOrgCode());
            entity.setUpdateTime(new Date());
            serviceAreaService.updateById(entity);
            return Result.OK("修改成功！");
        } catch (Exception e) {
            log.error("修改片区失败", e);
            return Result.error("修改失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam("id") String id) {
        ServiceArea db = serviceAreaService.getById(id);
        if (db == null) {
            return Result.error("未找到对应片区");
        }
        serviceAreaService.removeById(id);
        return Result.OK("删除成功！");
    }

    @GetMapping("/queryById")
    public Result<ServiceArea> queryById(@RequestParam("id") String id) {
        ServiceArea entity = serviceAreaService.getById(id);
        if (entity == null) {
            return Result.error("未找到对应片区");
        }
        return Result.OK(entity);
    }

    // --------------- 片区负责人 ---------------

    @GetMapping("/areaUsers/list")
    public Result<List<ServiceAreaUserVo>> listAreaUsers(@RequestParam("areaId") String areaId) {
        List<ServiceAreaUserVo> list = serviceAreaUserService.listUserByAreaId(areaId);
        return Result.OK(list);
    }

    @PostMapping("/areaUsers/bind")
    public Result<String> bindUser(@RequestBody BindUserDTO dto) {
        if (oConvertUtils.isEmpty(dto.getAreaId())) {
            return Result.error("片区ID不能为空");
        }
        if (oConvertUtils.isEmpty(dto.getUserId())) {
            return Result.error("用户ID不能为空");
        }
        serviceAreaUserService.bindUser(dto.getAreaId(), dto.getUserId());
        return Result.OK("绑定成功！");
    }

    @DeleteMapping("/areaUsers/remove")
    public Result<String> removeAreaUser(@RequestBody BindUserDTO dto) {
        if (oConvertUtils.isEmpty(dto.getAreaId())) {
            return Result.error("片区ID不能为空");
        }
        if (oConvertUtils.isEmpty(dto.getUserId())) {
            return Result.error("用户ID不能为空");
        }
        serviceAreaUserService.removeByAreaIdAndUserId(dto.getAreaId(), dto.getUserId());
        return Result.OK("解除成功！");
    }

    // --------------- 片区-行政区划关联 ---------------

    @GetMapping("/areaRegions/list")
    public Result<List<ServiceAreaRegion>> listAreaRegions(@RequestParam("areaId") String areaId) {
        List<ServiceAreaRegion> list = serviceAreaRegionService.listByAreaId(areaId);
        return Result.OK(list);
    }

    @PostMapping("/areaRegions/bind")
    public Result<String> bindRegion(@RequestBody BindRegionDTO dto) {
        if (oConvertUtils.isEmpty(dto.getAreaId())) {
            return Result.error("片区ID不能为空");
        }
        if (oConvertUtils.isEmpty(dto.getRegionCode())) {
            return Result.error("行政区划编码不能为空");
        }
        serviceAreaRegionService.bindRegion(dto.getAreaId(), dto.getRegionCode(), dto.getRegionNames());
        return Result.OK("关联成功！");
    }

    @DeleteMapping("/areaRegions/remove")
    public Result<String> removeAreaRegion(@RequestBody BindRegionDTO dto) {
        if (oConvertUtils.isEmpty(dto.getAreaId())) {
            return Result.error("片区ID不能为空");
        }
        if (oConvertUtils.isEmpty(dto.getRegionCode())) {
            return Result.error("行政区划编码不能为空");
        }
        serviceAreaRegionService.removeByAreaIdAndRegionCode(dto.getAreaId(), dto.getRegionCode());
        return Result.OK("解除关联成功！");
    }

    @Data
    public static class BindUserDTO {
        private String areaId;
        private String userId;
    }

    @Data
    public static class BindRegionDTO {
        private String areaId;
        private String regionCode;
        /** 行政区划别名，逗号分隔，如：XX镇,XX街道，用于工单描述关键字匹配 */
        private String regionNames;
    }
}
