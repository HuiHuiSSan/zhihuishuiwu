package org.jeecg.modules.leakage.dmaproject.controller;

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

import com.alibaba.fastjson2.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.leakage.dmaproject.entity.LeakageDmaProject;
import org.jeecg.modules.leakage.dmaproject.service.ILeakageDmaProjectService;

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
 * @Description: leakage_dma_project
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
@Tag(name="leakage_dma_project")
@RestController
@RequestMapping("/dmaproject/leakageDmaProject")
@Slf4j
public class LeakageDmaProjectController extends JeecgController<LeakageDmaProject, ILeakageDmaProjectService> {
	@Autowired
	private ILeakageDmaProjectService leakageDmaProjectService;
	
	/**
	 * 分页列表查询
	 *
	 * @param leakageDmaProject
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "leakage_dma_project-分页列表查询")
	@Operation(summary="leakage_dma_project-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<LeakageDmaProject>> queryPageList(LeakageDmaProject leakageDmaProject,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<LeakageDmaProject> queryWrapper = QueryGenerator.initQueryWrapper(leakageDmaProject, req.getParameterMap());
		Page<LeakageDmaProject> page = new Page<LeakageDmaProject>(pageNo, pageSize);
		IPage<LeakageDmaProject> pageList = leakageDmaProjectService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param
	 * @return
	 */
	@AutoLog(value = "leakage_dma_project-添加")
	@Operation(summary="leakage_dma_project-添加")
	@RequiresPermissions("dmaproject:leakage_dma_project:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody JSONObject jsonObject) {
		leakageDmaProjectService.add(jsonObject);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param leakageDmaProject
	 * @return
	 */
	@AutoLog(value = "leakage_dma_project-编辑")
	@Operation(summary="leakage_dma_project-编辑")
	@RequiresPermissions("dmaproject:leakage_dma_project:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody LeakageDmaProject leakageDmaProject) {
		leakageDmaProjectService.updateById(leakageDmaProject);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "leakage_dma_project-通过id删除")
	@Operation(summary="leakage_dma_project-通过id删除")
	@RequiresPermissions("dmaproject:leakage_dma_project:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		leakageDmaProjectService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "leakage_dma_project-批量删除")
	@Operation(summary="leakage_dma_project-批量删除")
	@RequiresPermissions("dmaproject:leakage_dma_project:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.leakageDmaProjectService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "leakage_dma_project-通过id查询")
	@Operation(summary="leakage_dma_project-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<LeakageDmaProject> queryById(@RequestParam(name="id",required=true) String id) {
		LeakageDmaProject leakageDmaProject = leakageDmaProjectService.getById(id);
		if(leakageDmaProject==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(leakageDmaProject);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param leakageDmaProject
    */
    @RequiresPermissions("dmaproject:leakage_dma_project:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LeakageDmaProject leakageDmaProject) {
        return super.exportXls(request, leakageDmaProject, LeakageDmaProject.class, "leakage_dma_project");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("dmaproject:leakage_dma_project:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LeakageDmaProject.class);
    }

}
