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
import org.jeecg.modules.managesystem.entity.ActualSpend;
import org.jeecg.modules.managesystem.entity.BudgetPlan;
import org.jeecg.modules.managesystem.entity.PricesPlan;
import org.jeecg.modules.managesystem.service.IActualSpendService;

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
 * @Description: 支付计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-14
 * @Version: V1.0
 */
@Tag(name="支付计划子表")
@RestController
@RequestMapping("/managesystem/actualSpend")
@Slf4j
public class ActualSpendController extends JeecgController<ActualSpend, IActualSpendService> {
	@Autowired
	private IActualSpendService actualSpendService;
	
	/**
	 * 分页列表查询
	 *
	 * @param actualSpend
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "支付计划子表-分页列表查询")
	@Operation(summary="支付计划子表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ActualSpend>> queryPageList(ActualSpend actualSpend,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<ActualSpend> queryWrapper = QueryGenerator.initQueryWrapper(actualSpend, req.getParameterMap());
		Page<ActualSpend> page = new Page<ActualSpend>(pageNo, pageSize);
		IPage<ActualSpend> pageList = actualSpendService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 //@AutoLog(value = "预算计划-分页列表查询")
	 @Operation(summary="综合分析月度预算计划-分页列表查询")
	 @GetMapping(value = "/queryPricesPaymentPageList")
	 public Result<IPage<ActualSpend>> queryPricesPaymentPageList(String projectCode,
															  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															  HttpServletRequest req) {
		 try{
			 ActualSpend actualSpend = new ActualSpend();
			 actualSpend.setProjectCode(projectCode);
			 QueryWrapper<ActualSpend> queryWrapper = QueryGenerator.initQueryWrapper(actualSpend, req.getParameterMap());
			 Page<ActualSpend> page = new Page<ActualSpend>(pageNo, pageSize);
			 return Result.OK(actualSpendService.queryPricesPaymentPageList(page, queryWrapper,projectCode));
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
	 @Operation(summary="综合分析季度支付计划-分页列表查询")
	 @GetMapping(value = "/queryQuarterPaymentList")
	 public Result<IPage<ActualSpend>> queryQuarterPaymentList(String projectCode,
															  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															  HttpServletRequest req) {
		 ActualSpend actualSpend = new ActualSpend();
		 actualSpend.setProjectCode(projectCode);
		 QueryWrapper<ActualSpend> queryWrapper = QueryGenerator.initQueryWrapper(actualSpend, req.getParameterMap());
		 Page<ActualSpend> page = new Page<ActualSpend>(pageNo, pageSize);
		 return Result.OK(actualSpendService.queryQuarterPaymentPageList(page, queryWrapper,projectCode));
	 }

	 /**
	 *   添加
	 *
	 * @param actualSpend
	 * @return
	 */
	@AutoLog(value = "支付计划子表-添加")
	@Operation(summary="支付计划子表-添加")
	@RequiresPermissions("managesystem:actual_spend:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ActualSpend actualSpend) {

		actualSpendService.save(actualSpend);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param actualSpend
	 * @return
	 */
	@AutoLog(value = "支付计划子表-编辑")
	@Operation(summary="支付计划子表-编辑")
	@RequiresPermissions("managesystem:actual_spend:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ActualSpend actualSpend) {
		actualSpendService.updateById(actualSpend);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "支付计划子表-通过id删除")
	@Operation(summary="支付计划子表-通过id删除")
	@RequiresPermissions("managesystem:actual_spend:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		actualSpendService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "支付计划子表-批量删除")
	@Operation(summary="支付计划子表-批量删除")
	@RequiresPermissions("managesystem:actual_spend:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.actualSpendService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "支付计划子表-通过id查询")
	@Operation(summary="支付计划子表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ActualSpend> queryById(@RequestParam(name="id",required=true) String id) {
		ActualSpend actualSpend = actualSpendService.getById(id);
		if(actualSpend==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(actualSpend);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param actualSpend
    */
    @RequiresPermissions("managesystem:actual_spend:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ActualSpend actualSpend) {
        return super.exportXls(request, actualSpend, ActualSpend.class, "支付计划子表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:actual_spend:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ActualSpend.class);
    }

}
