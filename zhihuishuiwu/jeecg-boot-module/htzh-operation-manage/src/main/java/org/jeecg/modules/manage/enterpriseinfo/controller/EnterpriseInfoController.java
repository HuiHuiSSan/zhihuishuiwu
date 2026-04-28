package org.jeecg.modules.manage.enterpriseinfo.controller;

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
import org.jeecg.modules.manage.enterpriseinfo.entity.EnterpriseInfo;
import org.jeecg.modules.manage.enterpriseinfo.service.IEnterpriseInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: enterprise_info
 * @Author: jeecg-boot
 * @Date: 2025-11-13
 * @Version: V1.0
 */
@Tag(name = "enterprise_info")
@RestController
@RequestMapping("/enterpriseinfo/enterpriseInfo")
@Slf4j
public class EnterpriseInfoController extends JeecgController<EnterpriseInfo, IEnterpriseInfoService> {

    @Autowired
    private IEnterpriseInfoService enterpriseInfoService;

    /**
     * 分页列表查询
     *
     * @param enterpriseInfo 查询条件
     * @param pageNo         页码
     * @param pageSize       每页条数
     * @param req            请求
     * @return Result
     */
    @Operation(summary = "enterprise_info-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<EnterpriseInfo>> queryPageList(EnterpriseInfo enterpriseInfo,
                                                       @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                       HttpServletRequest req) {
        QueryWrapper<EnterpriseInfo> queryWrapper = QueryGenerator.initQueryWrapper(enterpriseInfo, req.getParameterMap());
        Page<EnterpriseInfo> page = new Page<>(pageNo, pageSize);
        IPage<EnterpriseInfo> pageList = enterpriseInfoService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param enterpriseInfo entity
     * @return Result
     */
    @AutoLog(value = "enterprise_info-添加")
    @Operation(summary = "enterprise_info-添加")
    @RequiresPermissions("enterpriseinfo:enterprise_info:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody EnterpriseInfo enterpriseInfo) {
        if (enterpriseInfo.getStatus() == null || enterpriseInfo.getStatus().trim().isEmpty()) {
            enterpriseInfo.setStatus("1");
        }
        enterpriseInfoService.save(enterpriseInfo);
        if ("1".equals(enterpriseInfo.getStatus())) {
            enterpriseInfoService.disableOthers(enterpriseInfo.getId());
        }
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param enterpriseInfo entity
     * @return Result
     */
    @AutoLog(value = "enterprise_info-编辑")
    @Operation(summary = "enterprise_info-编辑")
    @RequiresPermissions("enterpriseinfo:enterprise_info:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody EnterpriseInfo enterpriseInfo) {
        if (enterpriseInfo.getStatus() == null || enterpriseInfo.getStatus().trim().isEmpty()) {
            enterpriseInfo.setStatus("1");
        }
        enterpriseInfoService.updateById(enterpriseInfo);
        if ("1".equals(enterpriseInfo.getStatus())) {
            enterpriseInfoService.disableOthers(enterpriseInfo.getId());
        }
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id 主键
     * @return Result
     */
    @AutoLog(value = "enterprise_info-通过id删除")
    @Operation(summary = "enterprise_info-通过id删除")
    @RequiresPermissions("enterpriseinfo:enterprise_info:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        enterpriseInfoService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids id集合
     * @return Result
     */
    @AutoLog(value = "enterprise_info-批量删除")
    @Operation(summary = "enterprise_info-批量删除")
    @RequiresPermissions("enterpriseinfo:enterprise_info:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        enterpriseInfoService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id 主键
     * @return Result
     */
    @Operation(summary = "enterprise_info-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<EnterpriseInfo> queryById(@RequestParam(name = "id", required = true) String id) {
        EnterpriseInfo enterpriseInfo = enterpriseInfoService.getById(id);
        if (enterpriseInfo == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(enterpriseInfo);
    }

    /**
     * 导出excel
     *
     * @param request        request
     * @param enterpriseInfo 查询条件
     * @return ModelAndView
     */
    @RequiresPermissions("enterpriseinfo:enterprise_info:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, EnterpriseInfo enterpriseInfo) {
        return super.exportXls(request, enterpriseInfo, EnterpriseInfo.class, "enterprise_info");
    }

    /**
     * 通过excel导入数据
     *
     * @param request  request
     * @param response response
     * @return Result
     */
    @RequiresPermissions("enterpriseinfo:enterprise_info:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, EnterpriseInfo.class);
    }

    /**
     * 获取最新企业简介（大屏）
     *
     * @return Result
     */
    @Operation(summary = "enterprise_info-获取最新企业简介")
    @GetMapping("/latest")
    public Result<EnterpriseInfo> fetchLatest() {
        EnterpriseInfo enterpriseInfo = enterpriseInfoService.fetchLatest();
        if (enterpriseInfo == null) {
            return Result.OK("暂无企业简介数据", null);
        }
        return Result.OK(enterpriseInfo);
    }
}


