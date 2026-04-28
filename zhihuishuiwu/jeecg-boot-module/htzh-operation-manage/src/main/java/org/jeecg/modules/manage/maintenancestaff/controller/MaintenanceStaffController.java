package org.jeecg.modules.manage.maintenancestaff.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.manage.maintenancestaff.entity.MaintenanceStaff;
import org.jeecg.modules.manage.maintenancestaff.service.IMaintenanceStaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 运维人员管理
 * @Author: jeecg-boot
 * @Date: 2025-10-30
 * @Version: V1.0
 */
@Tag(name = "运维人员管理")
@RestController
@RequestMapping("/maintenancestaff/maintenanceStaff")
@Slf4j
public class MaintenanceStaffController extends JeecgController<MaintenanceStaff, IMaintenanceStaffService> {

    @Autowired
    private IMaintenanceStaffService maintenanceStaffService;

    /**
     * 分页列表查询
     *
     * @param maintenanceStaff
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @Operation(summary = "运维人员管理-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<MaintenanceStaff>> queryPageList(MaintenanceStaff maintenanceStaff,
                                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                          HttpServletRequest req) {
        QueryWrapper<MaintenanceStaff> queryWrapper = QueryGenerator.initQueryWrapper(maintenanceStaff, req.getParameterMap());
        Page<MaintenanceStaff> page = new Page<MaintenanceStaff>(pageNo, pageSize);
        IPage<MaintenanceStaff> pageList = maintenanceStaffService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param maintenanceStaff
     * @return
     */
    @AutoLog(value = "运维人员管理-添加")
    @Operation(summary = "运维人员管理-添加")
    @RequiresPermissions("maintenancestaff:maintenance_staff:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody MaintenanceStaff maintenanceStaff) {
        maintenanceStaffService.save(maintenanceStaff);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param maintenanceStaff
     * @return
     */
    @AutoLog(value = "运维人员管理-编辑")
    @Operation(summary = "运维人员管理-编辑")
    @RequiresPermissions("maintenancestaff:maintenance_staff:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody MaintenanceStaff maintenanceStaff) {
        maintenanceStaffService.updateById(maintenanceStaff);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "运维人员管理-通过id删除")
    @Operation(summary = "运维人员管理-通过id删除")
    @RequiresPermissions("maintenancestaff:maintenance_staff:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        maintenanceStaffService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "运维人员管理-批量删除")
    @Operation(summary = "运维人员管理-批量删除")
    @RequiresPermissions("maintenancestaff:maintenance_staff:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.maintenanceStaffService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @Operation(summary = "运维人员管理-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<MaintenanceStaff> queryById(@RequestParam(name = "id", required = true) String id) {
        MaintenanceStaff maintenanceStaff = maintenanceStaffService.getById(id);
        if (maintenanceStaff == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(maintenanceStaff);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param maintenanceStaff
     */
    @RequiresPermissions("maintenancestaff:maintenance_staff:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, MaintenanceStaff maintenanceStaff) {
        return super.exportXls(request, maintenanceStaff, MaintenanceStaff.class, "运维人员管理");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("maintenancestaff:maintenance_staff:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, MaintenanceStaff.class);
    }
}

