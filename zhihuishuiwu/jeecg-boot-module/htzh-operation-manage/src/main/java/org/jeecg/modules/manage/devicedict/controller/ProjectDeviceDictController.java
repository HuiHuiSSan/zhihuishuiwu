package org.jeecg.modules.manage.devicedict.controller;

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

import org.jeecg.modules.manage.devicedict.entity.ProjectDeviceDict;
import org.jeecg.modules.manage.devicedict.service.IProjectDeviceDictService;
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
 * @Description: project_device_dict
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
@Tag(name="project_device_dict")
@RestController
@RequestMapping("/devicedict/projectDeviceDict")
@Slf4j
public class ProjectDeviceDictController extends JeecgController<ProjectDeviceDict, IProjectDeviceDictService> {
	@Autowired
	private IProjectDeviceDictService projectDeviceDictService;
	
	/**
	 * 分页列表查询
	 *
	 * @param projectDeviceDict
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "project_device_dict-分页列表查询")
	@Operation(summary="project_device_dict-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ProjectDeviceDict>> queryPageList(ProjectDeviceDict projectDeviceDict,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        customeRuleMap.put("dictName", QueryRuleEnum.LIKE_WITH_OR);
        QueryWrapper<ProjectDeviceDict> queryWrapper = QueryGenerator.initQueryWrapper(projectDeviceDict, req.getParameterMap(),customeRuleMap);
		Page<ProjectDeviceDict> page = new Page<ProjectDeviceDict>(pageNo, pageSize);
		IPage<ProjectDeviceDict> pageList = projectDeviceDictService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 /**
	  * 不分页列表查询
	  *
	  * @param projectDeviceDict

	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "project_device_dict-不分页列表查询")
	 @Operation(summary="project_device_dict-不分页列表查询")
	 @GetMapping(value = "/listNotPage")
	 public Result<List<ProjectDeviceDict>> listNotPage(ProjectDeviceDict projectDeviceDict,
														   HttpServletRequest req) {
		 // 自定义查询规则
		 Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
		 // 自定义多选的查询规则为：LIKE_WITH_OR
		 customeRuleMap.put("dictName", QueryRuleEnum.LIKE_WITH_OR);
		 QueryWrapper<ProjectDeviceDict> queryWrapper = QueryGenerator.initQueryWrapper(projectDeviceDict, req.getParameterMap(),customeRuleMap);
		 List<ProjectDeviceDict> pageList = projectDeviceDictService.list( queryWrapper);
		 return Result.OK(pageList);
	 }
	/**
	 *   添加
	 *
	 * @param projectDeviceDict
	 * @return
	 */
	@AutoLog(value = "project_device_dict-添加")
	@Operation(summary="project_device_dict-添加")
	@RequiresPermissions("devicedict:project_device_dict:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ProjectDeviceDict projectDeviceDict) {
		// 检查字段名称是否已存在
		if (projectDeviceDictService.checkDictNameExists(projectDeviceDict.getProjectTypeId(), projectDeviceDict.getDictName(), null)) {
			return Result.error("该工程类型下字段名称已存在，请使用其他名称！");
		}
		projectDeviceDictService.save(projectDeviceDict);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param projectDeviceDict
	 * @return
	 */
	@AutoLog(value = "project_device_dict-编辑")
	@Operation(summary="project_device_dict-编辑")
	@RequiresPermissions("devicedict:project_device_dict:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ProjectDeviceDict projectDeviceDict) {
		// 检查字段名称是否已存在（排除当前记录）
		if (projectDeviceDictService.checkDictNameExists(projectDeviceDict.getProjectTypeId(), projectDeviceDict.getDictName(), projectDeviceDict.getId())) {
			return Result.error("该工程类型下字段名称已存在，请使用其他名称！");
		}
		projectDeviceDictService.updateById(projectDeviceDict);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "project_device_dict-通过id删除")
	@Operation(summary="project_device_dict-通过id删除")
	@RequiresPermissions("devicedict:project_device_dict:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		projectDeviceDictService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "project_device_dict-批量删除")
	@Operation(summary="project_device_dict-批量删除")
	@RequiresPermissions("devicedict:project_device_dict:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.projectDeviceDictService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "project_device_dict-通过id查询")
	@Operation(summary="project_device_dict-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ProjectDeviceDict> queryById(@RequestParam(name="id",required=true) String id) {
		ProjectDeviceDict projectDeviceDict = projectDeviceDictService.getById(id);
		if(projectDeviceDict==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(projectDeviceDict);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param projectDeviceDict
    */
    @RequiresPermissions("devicedict:project_device_dict:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ProjectDeviceDict projectDeviceDict) {
        return super.exportXls(request, projectDeviceDict, ProjectDeviceDict.class, "project_device_dict");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("devicedict:project_device_dict:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ProjectDeviceDict.class);
    }

}
