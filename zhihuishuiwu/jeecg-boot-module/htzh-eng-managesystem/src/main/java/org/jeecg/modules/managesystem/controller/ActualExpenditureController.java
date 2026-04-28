package org.jeecg.modules.managesystem.controller;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.managesystem.entity.ActualExpenditure;
import org.jeecg.modules.managesystem.entity.ActualSpend;
import org.jeecg.modules.managesystem.service.IActualExpenditureService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.managesystem.service.IActualSpendService;
import org.jeecg.modules.managesystem.service.impl.ActualSpendServiceImpl;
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
 * @Description: 实际花销表
 * @Author: jeecg-boot
 * @Date:   2025-08-08
 * @Version: V1.0
 */
@Tag(name="实际花销表")
@RestController
@RequestMapping("/managesystem/actualExpenditure")
@Slf4j
public class ActualExpenditureController extends JeecgController<ActualExpenditure, IActualExpenditureService> {
	@Autowired
	private IActualExpenditureService actualExpenditureService;
	 @Autowired
	private IActualSpendService actualSpendService;
	
	/**
	 * 分页列表查询
	 *
	 * @param actualExpenditure
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "实际花销表-分页列表查询")
	@Operation(summary="支付计划-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ActualExpenditure>> queryPageList(ActualExpenditure actualExpenditure,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<ActualExpenditure> queryWrapper = QueryGenerator.initQueryWrapper(actualExpenditure, req.getParameterMap());
		Page<ActualExpenditure> page = new Page<ActualExpenditure>(pageNo, pageSize);
		IPage<ActualExpenditure> pageList = actualExpenditureService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param actualExpenditure
	 * @return
	 */
	@AutoLog(value = "支付计划-添加")
	@Operation(summary="支付计划-添加")
	@RequiresPermissions("managesystem:actual_expenditure:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ActualExpenditure actualExpenditure) {
		ActualExpenditure actual = new ActualExpenditure();
		actual.setPricesPlan(actualExpenditure.getPricesPlan());
		actual.setPricesPlanTotal(actualExpenditure.getPricesPlanTotal());
		actualExpenditureService.save(actual);
		if (CollectionUtils.isNotEmpty(actualExpenditure.getActualSpendList())) {
			List<ActualSpend> newPlans = actualExpenditure.getActualSpendList().stream()
					.filter(Objects::nonNull)
					.map(pricePlan -> {
						ActualSpend newPlan = new ActualSpend();
						newPlan.setActualExpenditureId(actual.getId());
						newPlan.setActulSpend(pricePlan.getActulSpend());
						newPlan.setYears(pricePlan.getYears());
						newPlan.setQuarter(pricePlan.getQuarter());
						newPlan.setMonths(pricePlan.getMonths());
						return newPlan;
					})
					.collect(Collectors.toList());
			actualSpendService.saveBatch(newPlans);
		}
//		if(actualExpenditure.getId() != null){
//			for(ActualSpend actualSpend : actualExpenditure.getActualSpendList()){
//				actualSpend.setActualExpenditureId(actualExpenditure.getId());
//				actualSpend.setActulSpend(actualSpend.getActulSpend());
//				actualSpend.setYears(actualSpend.getYears());
//				actualSpend.setMonths(actualSpend.getMonths());
//				actualSpend.setQuarter(actualSpend.getQuarter());
//				actualSpendService.save(actualSpend);
//			}
//		}
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param actualExpenditure
	 * @return
	 */
	@AutoLog(value = "支付计划-编辑")
	@Operation(summary="实际花销表-编辑")
	@RequiresPermissions("managesystem:actual_expenditure:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ActualExpenditure actualExpenditure) {
		actualExpenditureService.updateById(actualExpenditure);
		if(actualExpenditure.getId() != null){
			for(ActualSpend actualSpend : actualExpenditure.getActualSpendList()){
				actualSpend.setActualExpenditureId(actualExpenditure.getId());
				actualSpend.setActulSpend(actualSpend.getActulSpend());
			}
		}
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "支付计划-通过id删除")
	@Operation(summary="支付计划-通过id删除")
	@RequiresPermissions("managesystem:actual_expenditure:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		actualExpenditureService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "支付计划-批量删除")
	@Operation(summary="支付计划-批量删除")
	@RequiresPermissions("managesystem:actual_expenditure:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.actualExpenditureService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "实际花销表-通过id查询")
	@Operation(summary="支付计划-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ActualExpenditure> queryById(@RequestParam(name="id",required=true) String id) {
		ActualExpenditure actualExpenditure = actualExpenditureService.getById(id);
		if(actualExpenditure==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(actualExpenditure);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param actualExpenditure
    */
    @RequiresPermissions("managesystem:actual_expenditure:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ActualExpenditure actualExpenditure) {
        return super.exportXls(request, actualExpenditure, ActualExpenditure.class, "实际花销表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:actual_expenditure:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ActualExpenditure.class);
    }

}
