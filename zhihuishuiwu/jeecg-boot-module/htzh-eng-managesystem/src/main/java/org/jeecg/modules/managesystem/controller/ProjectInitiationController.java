package org.jeecg.modules.managesystem.controller;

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
import org.jeecg.modules.managesystem.entity.ProjectInitiation;
import org.jeecg.modules.managesystem.service.IProjectInitiationService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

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
 * @Description: 计划项目台账
 * @Author: jeecg-boot
 * @Date:   2025-07-29
 * @Version: V1.0
 */
@Tag(name="工程项目立项")
@RestController
@RequestMapping("/managesystem/projectInitiation")
@Slf4j
public class ProjectInitiationController extends JeecgController<ProjectInitiation, IProjectInitiationService> {
	@Autowired
	private IProjectInitiationService projectInitiationService;
	
	/**
	 * 分页列表查询
	 *
	 * @param projectInitiation
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "工程项目立项-分页列表查询")
	@Operation(summary="工程项目立项-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ProjectInitiation>> queryPageList(ProjectInitiation projectInitiation,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        customeRuleMap.put("approvalStatus", QueryRuleEnum.LIKE_WITH_OR);
        QueryWrapper<ProjectInitiation> queryWrapper = QueryGenerator.initQueryWrapper(projectInitiation, req.getParameterMap(),customeRuleMap);
//		queryWrapper.eq("plan_logo", projectInitiation.getPlanLogo());
		Page<ProjectInitiation> page = new Page<ProjectInitiation>(pageNo, pageSize);
		IPage<ProjectInitiation> pageList = projectInitiationService.page(page, queryWrapper);
		return Result.OK(pageList);
		//return Result.OK(projectInitiationService.queryJoin(page, queryWrapper));

	}
	
	/**
	 *   添加
	 *
	 * @param projectInitiation
	 * @return
	 */
	@AutoLog(value = "工程项目立项-添加")
	@Operation(summary="工程项目立项-添加")
	@RequiresPermissions("managesystem:projectInitiation:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ProjectInitiation projectInitiation) {
		try {
			QueryWrapper<ProjectInitiation> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("planned_project_num", projectInitiation.getPlannedProjectNum());
			long count = projectInitiationService.count(queryWrapper);

			if (count > 0) {
				return Result.error("计划项目编号已存在，请重新输入");
			}
			projectInitiationService.save(projectInitiation);
			return Result.OK("添加成功！");
		} catch (Exception e) {
			log.error("添加失败", e);
			if (e.getMessage().contains("Duplicate entry") || e.getMessage().contains("唯一约束")) {
				return Result.error("计划项目编号已存在，请重新输入");
			}
			return Result.error("添加失败：" + e.getMessage());
		}
	}
	
	/**
	 *  编辑
	 *	
	 * @param projectInitiation
	 * @return
	 */
	@AutoLog(value = "工程项目立项-编辑")
	@Operation(summary="工程项目立项-编辑")
	@RequiresPermissions("managesystem:projectInitiation:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ProjectInitiation projectInitiation) {
		try {

			QueryWrapper<ProjectInitiation> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("planned_project_num", projectInitiation.getPlannedProjectNum());
			queryWrapper.ne("id", projectInitiation.getId()); // 排除自身

			long count = projectInitiationService.count(queryWrapper);

			if (count > 0) {
				return Result.error("计划项目编号已存在，请重新输入");
			}

			projectInitiationService.updateById(projectInitiation);
			return Result.OK("编辑成功!");

		} catch (Exception e) {
			log.error("编辑失败", e);

			// 捕获数据库唯一约束异常
			if (e.getMessage().contains("Duplicate entry") ||
					e.getMessage().contains("唯一约束") ||
					e.getMessage().contains("Duplicate key")) {
				return Result.error("计划项目编号已存在，请重新输入");
			}

			return Result.error("编辑失败：" + e.getMessage());
		}
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工程项目立项-通过id删除")
	@Operation(summary="工程项目立项-通过id删除")
	@RequiresPermissions("managesystem:projectInitiation:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		projectInitiationService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工程项目立项-批量删除")
	@Operation(summary="工程项目立项-批量删除")
	@RequiresPermissions("managesystem:projectInitiation:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.projectInitiationService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "工程项目立项-通过id查询")
	@Operation(summary="工程项目立项-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ProjectInitiation> queryById(@RequestParam(name="id",required=true) String id) {
		ProjectInitiation projectInitiation = projectInitiationService.getById(id);
		if(projectInitiation==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(projectInitiation);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param projectInitiation
    */
    @RequiresPermissions("managesystem:projectInitiation:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ProjectInitiation projectInitiation) {
        return super.exportXls(request, projectInitiation, ProjectInitiation.class, "计划项目台账");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:projectInitiation:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ProjectInitiation.class);
    }

}
