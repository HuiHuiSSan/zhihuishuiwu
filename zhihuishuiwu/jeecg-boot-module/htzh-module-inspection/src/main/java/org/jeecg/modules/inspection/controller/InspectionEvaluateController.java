package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.inspection.entity.InspectionEvaluate;
import org.jeecg.modules.inspection.service.IInspectionEvaluateService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 系统/人工评价
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Tag(name="系统/人工评价")
@RestController
@RequestMapping("/inspection/inspectionEvaluate")
@Slf4j
public class InspectionEvaluateController extends JeecgController<InspectionEvaluate, IInspectionEvaluateService> {
	@Autowired
	private IInspectionEvaluateService inspectionEvaluateService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionEvaluate
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "系统/人工评价-分页列表查询")
	@Operation(summary="系统/人工评价-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionEvaluate>> queryPageList(InspectionEvaluate inspectionEvaluate,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionEvaluate> queryWrapper = QueryGenerator.initQueryWrapper(inspectionEvaluate, req.getParameterMap());
		Page<InspectionEvaluate> page = new Page<InspectionEvaluate>(pageNo, pageSize);
		IPage<InspectionEvaluate> pageList = inspectionEvaluateService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
//	 /**
//	  * 考核评价列表
//	  */
//	 @AutoLog(value = "考核评价列表")
//	 @Operation(summary="考核评价列表")
//	 @GetMapping(value = "/statByExecutor")
//	 public Result<?> statByExecutor(
//			 @RequestParam(name = "evaluate", required = false) InspectionEvaluate evaluate,
//			 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
//			 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize
//	 ) {
//		 try {
//			 Page<InspectionEvaluate> page = new Page<>(pageNo, pageSize);
//			 IPage<InspectionEvaluate> pageList = inspectionEvaluateService.getEvaluateStatByExecutor(page, evaluate);
//			 return Result.OK(pageList);
//		 } catch (Exception e) {
//			 log.error("评价得分统计失败", e);
//			 return Result.error("评价得分统计失败: " + e.getMessage());
//		 }
//	 }

	 @AutoLog(value = "考核评价列表")
	 @Operation(summary="考核评价列表")
	 @GetMapping(value = "/statByExecutor")
	 public Result<?> statByExecutor(
			 @RequestParam(name = "executeBy", required = false) String executeBy,
			 @RequestParam(name = "executeDeptName", required = false) String executeDeptName,
			 @RequestParam(name = "month", required = false) String month,
			 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
			 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize
	 ) {
		 try {
			 // 手动创建对象并设置属性
			 InspectionEvaluate evaluate = new InspectionEvaluate();
			 evaluate.setExecuteBy(executeBy);
			 evaluate.setExecuteDeptName(executeDeptName);
			 evaluate.setMonth(month);

			 Page<InspectionEvaluate> page = new Page<>(pageNo, pageSize);
			 IPage<InspectionEvaluate> pageList = inspectionEvaluateService.getEvaluateStatByExecutor(page, evaluate);
			 return Result.OK(pageList);
		 } catch (Exception e) {
			 log.error("评价得分统计失败", e);
			 return Result.error("评价得分统计失败: " + e.getMessage());
		 }
	 }

	/**
	 *   添加
	 *
	 * @param inspectionEvaluate
	 * @return
	 */
	@AutoLog(value = "系统/人工评价-添加")
	@Operation(summary="系统/人工评价-添加")
	@RequiresPermissions("inspection:inspection_evaluate:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionEvaluate inspectionEvaluate) {
		inspectionEvaluateService.save(inspectionEvaluate);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionEvaluate
	 * @return
	 */
	@AutoLog(value = "系统/人工评价-编辑")
	@Operation(summary="系统/人工评价-编辑")
	@RequiresPermissions("inspection:inspection_evaluate:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionEvaluate inspectionEvaluate) {
		inspectionEvaluateService.updateById(inspectionEvaluate);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "系统/人工评价-通过id删除")
	@Operation(summary="系统/人工评价-通过id删除")
	@RequiresPermissions("inspection:inspection_evaluate:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionEvaluateService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "系统/人工评价-批量删除")
	@Operation(summary="系统/人工评价-批量删除")
	@RequiresPermissions("inspection:inspection_evaluate:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionEvaluateService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "系统/人工评价-通过id查询")
	@Operation(summary="系统/人工评价-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionEvaluate> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionEvaluate inspectionEvaluate = inspectionEvaluateService.getById(id);
		if(inspectionEvaluate==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionEvaluate);
	}

    /**
    * 导出系统评价记录excel
    *
    * @param request
    * @param inspectionEvaluate
    */
    @RequiresPermissions("inspection:inspection_evaluate:exportXls")
    @RequestMapping(value = "/sysExportXls")
    public ModelAndView sysExportXls(HttpServletRequest request, InspectionEvaluate inspectionEvaluate) {
		inspectionEvaluate.setEvaluateType("0");
        return super.exportXls(request, inspectionEvaluate, InspectionEvaluate.class, "系统评价");
    }

	 /**
	  * 导出系人工价记录excel
	  *
	  * @param request
	  * @param inspectionEvaluate
	  */
	 @RequiresPermissions("inspection:inspection_evaluate:exportXls")
	 @RequestMapping(value = "/artificialExportXls")
	 public ModelAndView artificialExportXls(HttpServletRequest request, InspectionEvaluate inspectionEvaluate) {
		 inspectionEvaluate.setEvaluateType("1");
		 return super.exportXls(request, inspectionEvaluate, InspectionEvaluate.class, "人工评价");
	 }

	 /**
	  * 导出excel（不变）
	  */
	 @RequestMapping(value = "/exportStatXls")
	 public ModelAndView exportStatXls(
			 HttpServletRequest request,
			 @RequestParam(name = "evaluate", required = false) InspectionEvaluate evaluate
	 ) {
		 try {
			 // 不分页查询所有数据用于导出
			 List<InspectionEvaluate> list = inspectionEvaluateService.getEvaluateStatByExecutor(
					 new Page<>(1, -1), evaluate
			 ).getRecords();

			 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
			 mv.addObject(NormalExcelConstants.FILE_NAME, "考核评价列表");
			 mv.addObject(NormalExcelConstants.CLASS, InspectionEvaluate.class);
			 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("考核评价列表", "导出", "考核评价列表统计"));
			 mv.addObject(NormalExcelConstants.DATA_LIST, list);
			 return mv;
		 } catch (Exception e) {
			 log.error("导出执考核评价列表失败", e);
			 return null;
		 }
	 }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_evaluate:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionEvaluate.class);
    }

}
