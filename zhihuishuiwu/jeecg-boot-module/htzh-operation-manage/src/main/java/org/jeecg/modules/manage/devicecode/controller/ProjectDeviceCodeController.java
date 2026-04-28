package org.jeecg.modules.manage.devicecode.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.manage.devicecode.entity.ProjectDeviceCode;
import org.jeecg.modules.manage.devicecode.service.IProjectDeviceCodeService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: project_device_code
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
@Tag(name="project_device_code")
@RestController
@RequestMapping("/devicecode/projectDeviceCode")
@Slf4j
public class ProjectDeviceCodeController extends JeecgController<ProjectDeviceCode, IProjectDeviceCodeService> {
	@Autowired
	private IProjectDeviceCodeService projectDeviceCodeService;
	
	/**
	 * 分页列表查询
	 *
	 * @param projectDeviceCode
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "project_device_code-分页列表查询")
	@Operation(summary="project_device_code-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ProjectDeviceCode>> queryPageList(ProjectDeviceCode projectDeviceCode,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<ProjectDeviceCode> queryWrapper = QueryGenerator.initQueryWrapper(projectDeviceCode, req.getParameterMap());
        // 按create_time倒序排序
        queryWrapper.orderByDesc("create_time");
		Page<ProjectDeviceCode> page = new Page<ProjectDeviceCode>(pageNo, pageSize);
		IPage<ProjectDeviceCode> pageList = projectDeviceCodeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 /**
	  * 不分页列表查询
	  *
	  * @param projectDeviceCode
	  * @param req
	  * @return
	  */
	 @Operation(summary="project_device_code-不分页列表查询")
	 @GetMapping(value = "/listNotPage")
	 public Result<List<ProjectDeviceCode>> listNotPage(ProjectDeviceCode projectDeviceCode,HttpServletRequest req) {
		 QueryWrapper<ProjectDeviceCode> queryWrapper = QueryGenerator.initQueryWrapper(projectDeviceCode, req.getParameterMap());
		 // 按create_time倒序排序
		 queryWrapper.orderByDesc("create_time");

		 List<ProjectDeviceCode> pageList = projectDeviceCodeService.list( queryWrapper);
		 return Result.OK(pageList);
	 }
	/**
	 *   添加
	 *
	 * @param projectDeviceCode
	 * @return
	 */
	@AutoLog(value = "project_device_code-添加")
	@Operation(summary="project_device_code-添加")
	@RequiresPermissions("devicecode:project_device_code:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ProjectDeviceCode projectDeviceCode) {
		// 检查字段名称是否已存在
		if (projectDeviceCodeService.checkCodeNameExists(projectDeviceCode.getCodeName(), null)) {
			return Result.error("字段名称已存在，请使用其他名称！");
		}
		// 检查字段值是否已存在
		if (projectDeviceCodeService.checkCodeValueExists(projectDeviceCode.getCodeValue(), null)) {
			return Result.error("字段值已存在，请使用其他值！");
		}
		projectDeviceCodeService.save(projectDeviceCode);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param projectDeviceCode
	 * @return
	 */
	@AutoLog(value = "project_device_code-编辑")
	@Operation(summary="project_device_code-编辑")
	@RequiresPermissions("devicecode:project_device_code:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ProjectDeviceCode projectDeviceCode) {
		// 检查字段名称是否已存在（排除当前记录）
		if (projectDeviceCodeService.checkCodeNameExists(projectDeviceCode.getCodeName(), projectDeviceCode.getId())) {
			return Result.error("字段名称已存在，请使用其他名称！");
		}
		// 检查字段值是否已存在（排除当前记录）
		if (projectDeviceCodeService.checkCodeValueExists(projectDeviceCode.getCodeValue(), projectDeviceCode.getId())) {
			return Result.error("字段值已存在，请使用其他值！");
		}
		projectDeviceCodeService.updateById(projectDeviceCode);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "project_device_code-通过id删除")
	@Operation(summary="project_device_code-通过id删除")
	@RequiresPermissions("devicecode:project_device_code:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		projectDeviceCodeService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "project_device_code-批量删除")
	@Operation(summary="project_device_code-批量删除")
	@RequiresPermissions("devicecode:project_device_code:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.projectDeviceCodeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "project_device_code-通过id查询")
	@Operation(summary="project_device_code-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ProjectDeviceCode> queryById(@RequestParam(name="id",required=true) String id) {
		ProjectDeviceCode projectDeviceCode = projectDeviceCodeService.getById(id);
		if(projectDeviceCode==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(projectDeviceCode);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param projectDeviceCode
    */
    @RequiresPermissions("devicecode:project_device_code:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ProjectDeviceCode projectDeviceCode) {
        return super.exportXls(request, projectDeviceCode, ProjectDeviceCode.class, "project_device_code");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("devicecode:project_device_code:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ProjectDeviceCode.class);
    }

}
