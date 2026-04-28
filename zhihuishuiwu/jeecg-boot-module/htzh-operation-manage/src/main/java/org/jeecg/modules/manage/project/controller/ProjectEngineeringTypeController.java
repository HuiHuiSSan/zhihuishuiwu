package org.jeecg.modules.manage.project.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.modules.manage.project.entity.ProjectEngineeringType;
import org.jeecg.modules.manage.project.service.IProjectEngineeringTypeService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: project_engineering_type
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
@Tag(name="project_engineering_type")
@RestController
@RequestMapping("/operationmanage/projectEngineeringType")
@Slf4j
public class ProjectEngineeringTypeController extends JeecgController<ProjectEngineeringType, IProjectEngineeringTypeService> {
	@Autowired
	private IProjectEngineeringTypeService projectEngineeringTypeService;
	
	/**
	 * 分页列表查询
	 *
	 * @param projectEngineeringType
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "project_engineering_type-分页列表查询")
	@Operation(summary="project_engineering_type-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ProjectEngineeringType>> queryPageList(ProjectEngineeringType projectEngineeringType,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="100") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<ProjectEngineeringType> queryWrapper = QueryGenerator.initQueryWrapper(projectEngineeringType, req.getParameterMap()).orderByDesc("create_time");
		Page<ProjectEngineeringType> page = new Page<ProjectEngineeringType>(pageNo, pageSize);
		IPage<ProjectEngineeringType> pageList = projectEngineeringTypeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 /**
	  * 不分页列表查询
	  *
	  * @param projectEngineeringType
	  * @param req
	  * @return
	  */
	 @Operation(summary="project_engineering_type-不分页列表查询")
	 @GetMapping(value = "/listNotPage")
	 public Result<List<ProjectEngineeringType>> listNotPage(ProjectEngineeringType projectEngineeringType,
																HttpServletRequest req) {
		 QueryWrapper<ProjectEngineeringType> queryWrapper = QueryGenerator.initQueryWrapper(projectEngineeringType, req.getParameterMap()).orderByDesc("create_time");
		 List<ProjectEngineeringType> pageList = projectEngineeringTypeService.list( queryWrapper);
		 return Result.OK(pageList);
	 }

	 /**
	 *   添加
	 *
	 * @param projectEngineeringType
	 * @return
	 */
	@AutoLog(value = "project_engineering_type-添加")
	@Operation(summary="project_engineering_type-添加")
	@RequiresPermissions("operationmanage:project_engineering_type:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ProjectEngineeringType projectEngineeringType) {
		// 检查工程类型名称是否重复
		QueryWrapper<ProjectEngineeringType> nameQuery = new QueryWrapper<>();
		nameQuery.eq("name", projectEngineeringType.getName());
		ProjectEngineeringType existingName = projectEngineeringTypeService.getOne(nameQuery);
		if (existingName != null) {
			return Result.error("工程类型名称不能重复！");
		}
		
		// 检查工程类型编码是否重复
		QueryWrapper<ProjectEngineeringType> codeQuery = new QueryWrapper<>();
		codeQuery.eq("code", projectEngineeringType.getCode());
		ProjectEngineeringType existingCode = projectEngineeringTypeService.getOne(codeQuery);
		if (existingCode != null) {
			return Result.error("工程类型编码不能重复！");
		}
		
		projectEngineeringTypeService.save(projectEngineeringType);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param projectEngineeringType
	 * @return
	 */
	@AutoLog(value = "project_engineering_type-编辑")
	@Operation(summary="project_engineering_type-编辑")
	@RequiresPermissions("operationmanage:project_engineering_type:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ProjectEngineeringType projectEngineeringType) {
		// 检查工程类型名称是否重复（排除当前记录）
		QueryWrapper<ProjectEngineeringType> nameQuery = new QueryWrapper<>();
		nameQuery.eq("name", projectEngineeringType.getName())
				.ne("id", projectEngineeringType.getId());
		ProjectEngineeringType existingName = projectEngineeringTypeService.getOne(nameQuery);
		if (existingName != null) {
			return Result.error("工程类型名称不能重复！");
		}
		
		// 检查工程类型编码是否重复（排除当前记录）
		QueryWrapper<ProjectEngineeringType> codeQuery = new QueryWrapper<>();
		codeQuery.eq("code", projectEngineeringType.getCode())
				.ne("id", projectEngineeringType.getId());
		ProjectEngineeringType existingCode = projectEngineeringTypeService.getOne(codeQuery);
		if (existingCode != null) {
			return Result.error("工程类型编码不能重复！");
		}
		
		projectEngineeringTypeService.updateById(projectEngineeringType);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "project_engineering_type-通过id删除")
	@Operation(summary="project_engineering_type-通过id删除")
	@RequiresPermissions("operationmanage:project_engineering_type:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		projectEngineeringTypeService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "project_engineering_type-批量删除")
	@Operation(summary="project_engineering_type-批量删除")
	@RequiresPermissions("operationmanage:project_engineering_type:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.projectEngineeringTypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "project_engineering_type-通过id查询")
	@Operation(summary="project_engineering_type-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ProjectEngineeringType> queryById(@RequestParam(name="id",required=true) String id) {
		ProjectEngineeringType projectEngineeringType = projectEngineeringTypeService.getById(id);
		if(projectEngineeringType==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(projectEngineeringType);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param projectEngineeringType
    */
    @RequiresPermissions("operationmanage:project_engineering_type:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ProjectEngineeringType projectEngineeringType) {
        return super.exportXls(request, projectEngineeringType, ProjectEngineeringType.class, "project_engineering_type");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("operationmanage:project_engineering_type:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ProjectEngineeringType.class);
    }

}
