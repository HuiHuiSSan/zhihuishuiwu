package org.jeecg.modules.leakage.dmapoints.controller;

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
import org.jeecg.modules.leakage.dmapoints.entity.LeakageDmaPoints;
import org.jeecg.modules.leakage.dmapoints.service.ILeakageDmaPointsService;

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
 * @Description: leakage_dma_points
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
@Tag(name="leakage_dma_points")
@RestController
@RequestMapping("/dmapoints/leakageDmaPoints")
@Slf4j
public class LeakageDmaPointsController extends JeecgController<LeakageDmaPoints, ILeakageDmaPointsService> {
	@Autowired
	private ILeakageDmaPointsService leakageDmaPointsService;
	
	/**
	 * 分页列表查询
	 *
	 * @param leakageDmaPoints
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "leakage_dma_points-分页列表查询")
	@Operation(summary="leakage_dma_points-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<LeakageDmaPoints>> queryPageList(LeakageDmaPoints leakageDmaPoints,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<LeakageDmaPoints> queryWrapper = QueryGenerator.initQueryWrapper(leakageDmaPoints, req.getParameterMap());
		Page<LeakageDmaPoints> page = new Page<LeakageDmaPoints>(pageNo, pageSize);
		// 使用包含漏点记录统计信息的查询方法
		IPage<LeakageDmaPoints> pageList = leakageDmaPointsService.pageWithRecordStats(page, queryWrapper);
		return Result.OK(pageList);
	}
	 /**
	  * 分页列表查询
	  *
	  * @param leakageDmaPoints
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "leakage_dma_points-分页列表查询")
	 @Operation(summary="leakage_dma_points-不分页列表查询")
	 @GetMapping(value = "/listNotPage")
	 public Result<List<LeakageDmaPoints>> listNotPage(LeakageDmaPoints leakageDmaPoints,
														  HttpServletRequest req) {
		 QueryWrapper<LeakageDmaPoints> queryWrapper = QueryGenerator.initQueryWrapper(leakageDmaPoints, req.getParameterMap());
		 // 使用包含漏点记录统计信息的查询方法
		 List<LeakageDmaPoints> pageList = leakageDmaPointsService.listWithRecordStats(queryWrapper);
		 return Result.OK(pageList);
	 }
	/**
	 *   添加
	 *
	 * @param leakageDmaPoints
	 * @return
	 */
	@AutoLog(value = "leakage_dma_points-添加")
	@Operation(summary="leakage_dma_points-添加")
	@RequiresPermissions("dmapoints:leakage_dma_points:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody LeakageDmaPoints leakageDmaPoints) {
		leakageDmaPointsService.save(leakageDmaPoints);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param leakageDmaPoints
	 * @return
	 */
	@AutoLog(value = "leakage_dma_points-编辑")
	@Operation(summary="leakage_dma_points-编辑")
	@RequiresPermissions("dmapoints:leakage_dma_points:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody LeakageDmaPoints leakageDmaPoints) {
		leakageDmaPointsService.updateById(leakageDmaPoints);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "leakage_dma_points-通过id删除")
	@Operation(summary="leakage_dma_points-通过id删除")
	@RequiresPermissions("dmapoints:leakage_dma_points:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		leakageDmaPointsService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "leakage_dma_points-批量删除")
	@Operation(summary="leakage_dma_points-批量删除")
	@RequiresPermissions("dmapoints:leakage_dma_points:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.leakageDmaPointsService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "leakage_dma_points-通过id查询")
	@Operation(summary="leakage_dma_points-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<LeakageDmaPoints> queryById(@RequestParam(name="id",required=true) String id) {
		LeakageDmaPoints leakageDmaPoints = leakageDmaPointsService.selectById(id);
		if(leakageDmaPoints==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(leakageDmaPoints);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param leakageDmaPoints
    */
    @RequiresPermissions("dmapoints:leakage_dma_points:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LeakageDmaPoints leakageDmaPoints) {
        return super.exportXls(request, leakageDmaPoints, LeakageDmaPoints.class, "leakage_dma_points");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("dmapoints:leakage_dma_points:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LeakageDmaPoints.class);
    }

}
