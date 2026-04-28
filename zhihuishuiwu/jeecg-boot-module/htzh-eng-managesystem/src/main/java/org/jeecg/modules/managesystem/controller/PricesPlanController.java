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
import org.jeecg.modules.managesystem.entity.BudgetPlan;
import org.jeecg.modules.managesystem.entity.PricesPlan;
import org.jeecg.modules.managesystem.service.IPricesPlanService;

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
 * @Description: 预算计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-08
 * @Version: V1.0
 */
@Tag(name="预算计划子表")
@RestController
@RequestMapping("/managesystem/pricesPlan")
@Slf4j
public class PricesPlanController extends JeecgController<PricesPlan, IPricesPlanService> {
	@Autowired
	private IPricesPlanService pricesPlanService;
	
	/**
	 * 分页列表查询
	 *
	 * @param pricesPlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "预算计划子表-分页列表查询")
	@Operation(summary="预算计划子表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<PricesPlan>> queryPageList(PricesPlan pricesPlan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<PricesPlan> queryWrapper = QueryGenerator.initQueryWrapper(pricesPlan, req.getParameterMap());
		Page<PricesPlan> page = new Page<PricesPlan>(pageNo, pageSize);
		IPage<PricesPlan> pageList = pricesPlanService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 //@AutoLog(value = "预算计划-分页列表查询")
	 @Operation(summary="综合分析月度预算计划-分页列表查询")
	 @GetMapping(value = "/queryPricesPlanPageList")
	 public Result<IPage<PricesPlan>> queryPricesPlanPageList(String projectCode,
															  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															  HttpServletRequest req) {
		 try{
			 PricesPlan pricesPlan = new PricesPlan();
			 pricesPlan.setProjectCode(projectCode);
			 QueryWrapper<PricesPlan> queryWrapper = QueryGenerator.initQueryWrapper(pricesPlan, req.getParameterMap());
			 Page<PricesPlan> page = new Page<PricesPlan>(pageNo, pageSize);
			 return Result.OK(pricesPlanService.queryPricesPlanPageList(page, queryWrapper,projectCode));
		 }catch(Exception e){
			 log.error("查询失败：", e.getMessage());
			 return Result.error("查询失败: " + e.getMessage());
		 }

	 }
	 /**
	  * 综合分析-分页列表查询
	  *
	  * @param projectCode
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "支付计划-分页列表查询")
	 @Operation(summary="综合分析季度预算计划-分页列表查询")
	 @GetMapping(value = "/queryQuarterPlanPageList")
	 public Result<IPage<PricesPlan>> queryQuarterPlanPageList(String projectCode,
															   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															   HttpServletRequest req) {
		 PricesPlan pricesPlan = new PricesPlan();
		 pricesPlan.setProjectCode(projectCode);
		 QueryWrapper<PricesPlan> queryWrapper = QueryGenerator.initQueryWrapper(pricesPlan, req.getParameterMap());
		 Page<PricesPlan> page = new Page<PricesPlan>(pageNo, pageSize);
		 return Result.OK(pricesPlanService.queryQuarterPlanPageList(page, queryWrapper,projectCode));
	 }
	/**
	 *   添加
	 *
	 * @param pricesPlan
	 * @return
	 */
	@AutoLog(value = "预算计划子表-添加")
	@Operation(summary="预算计划子表-添加")
	@RequiresPermissions("managesystem:prices_plan:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody PricesPlan pricesPlan) {
		pricesPlanService.save(pricesPlan);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param pricesPlan
	 * @return
	 */
	@AutoLog(value = "预算计划子表-编辑")
	@Operation(summary="预算计划子表-编辑")
	@RequiresPermissions("managesystem:prices_plan:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody PricesPlan pricesPlan) {
		pricesPlanService.updateById(pricesPlan);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算计划子表-通过id删除")
	@Operation(summary="预算计划子表-通过id删除")
	@RequiresPermissions("managesystem:prices_plan:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		pricesPlanService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "预算计划子表-批量删除")
	@Operation(summary="预算计划子表-批量删除")
	@RequiresPermissions("managesystem:prices_plan:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.pricesPlanService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "预算计划子表-通过id查询")
	@Operation(summary="预算计划子表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<PricesPlan> queryById(@RequestParam(name="id",required=true) String id) {
		PricesPlan pricesPlan = pricesPlanService.getById(id);
		if(pricesPlan==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(pricesPlan);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param pricesPlan
    */
    @RequiresPermissions("managesystem:prices_plan:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PricesPlan pricesPlan) {
        return super.exportXls(request, pricesPlan, PricesPlan.class, "预算计划子表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:prices_plan:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, PricesPlan.class);
    }

}
