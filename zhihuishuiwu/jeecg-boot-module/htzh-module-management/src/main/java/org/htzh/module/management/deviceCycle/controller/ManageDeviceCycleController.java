package org.htzh.module.management.deviceCycle.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.htzh.module.management.deviceCycle.entity.ManageDeviceCycle;
import org.htzh.module.management.deviceCycle.entity.ManageDeviceCycleVO;
import org.htzh.module.management.deviceCycle.service.IManageDeviceCycleService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 设备周期管理
 * @Author: jeecg-boot
 * @Date: 2025-07-09
 * @Version: V1.0
 */
@Tag(name = "设备周期管理")
@RestController
@RequestMapping("/deviceCycle/manageDeviceCycle")
@Slf4j
public class ManageDeviceCycleController extends JeecgController<ManageDeviceCycle, IManageDeviceCycleService> {
    @Autowired
    private IManageDeviceCycleService manageDeviceCycleService;

    /**
     * 分页列表查询
     *
     * @param manageDeviceCycle
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "设备周期管理-分页列表查询")
    @Operation(summary = "设备周期管理-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<ManageDeviceCycleVO>> queryPageList(ManageDeviceCycle manageDeviceCycle,
                                                            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                            HttpServletRequest req) {
        QueryWrapper<ManageDeviceCycle> queryWrapper = QueryGenerator.initQueryWrapper(manageDeviceCycle, req.getParameterMap());

        Page<ManageDeviceCycle> page = new Page<>(pageNo, pageSize);
        IPage<ManageDeviceCycleVO> pageList = manageDeviceCycleService.selectDeviceCycleWithDevice(page, queryWrapper);

        return Result.OK(pageList);
    }

    /**
     *   添加
     *
     * @param manageDeviceCycle
     * @return
     */
    @AutoLog(value = "设备周期管理-添加")
    @Operation(summary = "设备周期管理-添加")
    @RequiresPermissions("deviceCycle:manage_device_cycle:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody ManageDeviceCycle manageDeviceCycle) {
        manageDeviceCycleService.save(manageDeviceCycle);
        return Result.OK("添加成功！");
    }

    /**
     *  编辑
     *
     * @param manageDeviceCycle
     * @return
     */
    @AutoLog(value = "设备周期管理-编辑")
    @Operation(summary = "设备周期管理-编辑")
    @RequiresPermissions("deviceCycle:manage_device_cycle:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody ManageDeviceCycle manageDeviceCycle) {
        manageDeviceCycleService.updateById(manageDeviceCycle);
        return Result.OK("编辑成功!");
    }

    /**
     *   通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "设备周期管理-通过id删除")
    @Operation(summary = "设备周期管理-通过id删除")
    @RequiresPermissions("deviceCycle:manage_device_cycle:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        manageDeviceCycleService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     *  批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "设备周期管理-批量删除")
    @Operation(summary = "设备周期管理-批量删除")
    @RequiresPermissions("deviceCycle:manage_device_cycle:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.manageDeviceCycleService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "设备周期管理-通过id查询")
    @Operation(summary = "设备周期管理-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<ManageDeviceCycle> queryById(@RequestParam(name = "id", required = true) String id) {
        ManageDeviceCycle manageDeviceCycle = manageDeviceCycleService.getById(id);
        if (manageDeviceCycle == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(manageDeviceCycle);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param manageDeviceCycle
     */
    @RequiresPermissions("deviceCycle:manage_device_cycle:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ManageDeviceCycle manageDeviceCycle) {
        return super.exportXls(request, manageDeviceCycle, ManageDeviceCycle.class, "设备周期管理");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("deviceCycle:manage_device_cycle:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ManageDeviceCycle.class);
    }

}
