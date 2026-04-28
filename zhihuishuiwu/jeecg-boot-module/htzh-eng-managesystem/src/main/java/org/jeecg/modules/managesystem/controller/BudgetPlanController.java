package org.jeecg.modules.managesystem.controller;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.prefs.BackingStoreException;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.jeecg.weibo.exception.BusinessException;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.managesystem.entity.ActualExpenditure;
import org.jeecg.modules.managesystem.entity.ActualSpend;
import org.jeecg.modules.managesystem.entity.BudgetPlan;
import org.jeecg.modules.managesystem.entity.PricesPlan;
import org.jeecg.modules.managesystem.service.IActualExpenditureService;
import org.jeecg.modules.managesystem.service.IActualSpendService;
import org.jeecg.modules.managesystem.service.IBudgetPlanService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.managesystem.service.IPricesPlanService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jetbrains.annotations.NotNull;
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
 * @Description: 预算计划
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Tag(name="预算计划")
@RestController
@RequestMapping("/managesystem/budgetPlan")
@Slf4j
public class BudgetPlanController extends JeecgController<BudgetPlan, IBudgetPlanService> {
	@Autowired
	private IBudgetPlanService budgetPlanService;
	 @Autowired
	private IPricesPlanService pricesPlanService;
	 @Autowired
	private IActualSpendService actualSpendService;
	/**
	 * 分页列表查询
	 *
	 * @param budgetPlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "预算计划-分页列表查询")
	@Operation(summary="预算计划-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<BudgetPlan>> queryPageList(BudgetPlan budgetPlan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<BudgetPlan> queryWrapper = QueryGenerator.initQueryWrapper(budgetPlan, req.getParameterMap());
		Page<BudgetPlan> page = new Page<BudgetPlan>(pageNo, pageSize);
		//IPage<BudgetPlan> pageList = budgetPlanService.page(page, queryWrapper);
		return Result.OK(budgetPlanService.queryJoin(page, queryWrapper));
	}
	 /**
	  * 综合分析-分页列表查询
	  *
	  * @param budgetPlan
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "预算计划-分页列表查询")
	 @Operation(summary="综合分析月度预算计划-分页列表查询")
	 @GetMapping(value = "/queryPricesPlanPageList")
	 public Result<IPage<BudgetPlan>> queryPricesPlanPageList(BudgetPlan budgetPlan,
													@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
													@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
													HttpServletRequest req) {
		 try{
			 QueryWrapper<BudgetPlan> queryWrapper = QueryGenerator.initQueryWrapper(budgetPlan, req.getParameterMap());
			 Page<BudgetPlan> page = new Page<BudgetPlan>(pageNo, pageSize);
			 return Result.OK(budgetPlanService.queryPricesPlanPageList(page, queryWrapper));
		 }catch(Exception e){
           log.error("查询失败：", e.getMessage());
			 return Result.error("查询失败: " + e.getMessage());
		 }

	 }
	 /**
	  * 综合分析-分页列表查询
	  *
	  * @param budgetPlan
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "支付计划-分页列表查询")
	 @Operation(summary="综合分析月度支付计划-分页列表查询")
	 @GetMapping(value = "/queryPricesPaymentPageList")
	 public Result<IPage<BudgetPlan>> queryPricesPaymentPageList(BudgetPlan budgetPlan,
															  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															  HttpServletRequest req) {
		 QueryWrapper<BudgetPlan> queryWrapper = QueryGenerator.initQueryWrapper(budgetPlan, req.getParameterMap());
		 Page<BudgetPlan> page = new Page<BudgetPlan>(pageNo, pageSize);
		 return Result.OK(budgetPlanService.queryPricesPaymentPageList(page, queryWrapper));
	 }
	 /**
	  * 综合分析-分页列表查询
	  *
	  * @param budgetPlan
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "支付计划-分页列表查询")
	 @Operation(summary="综合分析季度预算计划-分页列表查询")
	 @GetMapping(value = "/queryQuarterPlanPageList")
	 public Result<IPage<BudgetPlan>> queryQuarterPlanPageList(BudgetPlan budgetPlan,
																 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
																 @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
																 HttpServletRequest req) {
		 QueryWrapper<BudgetPlan> queryWrapper = QueryGenerator.initQueryWrapper(budgetPlan, req.getParameterMap());
		 Page<BudgetPlan> page = new Page<BudgetPlan>(pageNo, pageSize);
		 return Result.OK(budgetPlanService.queryQuarterPlanPageList(page, queryWrapper));
	 }
	 /**
	  * 综合分析-分页列表查询
	  *
	  * @param budgetPlan
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "支付计划-分页列表查询")
	 @Operation(summary="综合分析季度支付计划-分页列表查询")
	 @GetMapping(value = "/queryQuarterPaymentList")
	 public Result<IPage<BudgetPlan>> queryQuarterPaymentList(BudgetPlan budgetPlan,
															   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															   HttpServletRequest req) {
		 QueryWrapper<BudgetPlan> queryWrapper = QueryGenerator.initQueryWrapper(budgetPlan, req.getParameterMap());
		 Page<BudgetPlan> page = new Page<BudgetPlan>(pageNo, pageSize);
		 return Result.OK(budgetPlanService.queryQuarterPaymentPageList(page, queryWrapper));
	 }

	/**
	 *   添加
	 *
	 * @param budgetPlan
	 * @return
	 */
	@AutoLog(value = "预算计划-添加")
	@Operation(summary="预算计划-添加")
	@RequiresPermissions("managesystem:budget_plan:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody BudgetPlan budgetPlan) {
		if(budgetPlan == null) {
			return Result.error("参数不能为空");
		}
		BudgetPlan budgetPlan1 = new BudgetPlan();
		budgetPlan1.setId(budgetPlan.getId());
		budgetPlan1.setProjectCode(budgetPlan.getProjectCode());
		budgetPlan1.setTotalPrice(budgetPlan.getTotalPrice());
        budgetPlan1.setBudgetPlanTortal(budgetPlan.getBudgetPlanTortal());
		budgetPlan1.setBudgetPlanType(budgetPlan.getBudgetPlanType());
		// 1. 保存主表数据
		boolean mainSaved = budgetPlanService.save(budgetPlan1);
		if (!mainSaved) {
			throw new BusinessException("预算计划保存失败");
		}
		// 处理子表数据
		List<PricesPlan> pricePlans = budgetPlan.getPricesPlanList();
		if (CollectionUtils.isNotEmpty(pricePlans)) {
			//设置关联ID
			List<PricesPlan> validPlans = pricePlans.stream()
					.filter(Objects::nonNull)
					.peek(plan -> {
						plan.setBudgetPlanId(budgetPlan1.getId());
						plan.setYears(plan.getYears());
						plan.setMonths(plan.getMonths());
						plan.setQuarter(plan.getQuarter());
						plan.setPrices(plan.getPrices());
					})
					.collect(Collectors.toList());
			//批量插入子表
			boolean detailSaved = pricesPlanService.saveBatch(validPlans);
			if (!detailSaved) {
				throw new BusinessException("预算计划数据保存失败");
			}
		}

		return Result.OK("添加成功！");
	}
	 /**
	  *   添加
	  *
	  * @param budgetPlan
	  * @return
	  */
	 @AutoLog(value = "支付计划-添加")
	 @Operation(summary="支付计划-添加")
	 @RequiresPermissions("managesystem:budget_plan:addActualSpend")
	 @PostMapping(value = "/addActualSpend")
	 public Result<String> addActualSpend(@RequestBody BudgetPlan budgetPlan) {
		 if(budgetPlan == null) {
			 return Result.error("参数不能为空");
		 }
		 BudgetPlan budgetPlan1 = new BudgetPlan();
		 // 处理子表数据
		 List<ActualSpend> actualSpends = budgetPlan.getActualSpends();
		 budgetPlan1.setId(budgetPlan.getActualExpenditureId());
		 budgetPlan1.setPocketExpense(budgetPlan.getPocketExpense());
		 budgetPlanService.updateById(budgetPlan1);
		 if (CollectionUtils.isNotEmpty(actualSpends)) {
			 //设置关联ID
			 List<ActualSpend> validPlans = actualSpends.stream()
					 .filter(Objects::nonNull)
					 .peek(plan -> {
						 plan.setActualExpenditureId(budgetPlan.getActualExpenditureId());
						 plan.setYears(plan.getYears());
						 plan.setMonths(plan.getMonths());
						 plan.setQuarter(plan.getQuarter());
						 plan.setActulSpend(plan.getActulSpend());
					 })
					 .collect(Collectors.toList());
			 //批量插入子表
			 boolean detailSaved = actualSpendService.saveOrUpdateBatch(validPlans);
			 if (!detailSaved) {
				 throw new BusinessException("支付计划子表保存失败");
			 }
		 }

		 return Result.OK("添加成功！");
	 }
	/**
	 *  编辑
	 *
	 * @param budgetPlan
	 * @return
	 */
	@AutoLog(value = "预算计划-编辑")
	@Operation(summary = "预算计划-编辑")
	@RequiresPermissions("managesystem:budget_plan:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
	public Result<String> edit(@RequestBody BudgetPlan budgetPlan) {
		BudgetPlan budgetPlan1 = new BudgetPlan();
		budgetPlan1.setId(budgetPlan.getId());
		budgetPlan1.setBudgetPlanTortal(budgetPlan.getBudgetPlanTortal());
		budgetPlan1.setTotalPrice(budgetPlan.getTotalPrice());
		if (budgetPlan.getId() == null) {
			throw new BusinessException("主键ID不能为null");
		}
		budgetPlanService.updateById(budgetPlan1);
		if (CollectionUtils.isNotEmpty(budgetPlan.getPricesPlanList())) {
			LambdaQueryWrapper<PricesPlan> deleteWrapper = new LambdaQueryWrapper<>();
			deleteWrapper.eq(PricesPlan::getBudgetPlanId, budgetPlan.getId());
			pricesPlanService.remove(deleteWrapper);
			List<PricesPlan> newPlans = budgetPlan.getPricesPlanList().stream()
					.filter(Objects::nonNull)
					.map(pricePlan -> {
						PricesPlan newPlan = new PricesPlan();
						newPlan.setBudgetPlanId(budgetPlan.getId());
						newPlan.setMonths(pricePlan.getMonths());
						newPlan.setQuarter(pricePlan.getQuarter());
						newPlan.setYears(pricePlan.getYears());
						newPlan.setPrices(pricePlan.getPrices());
						return newPlan;
					})
					.collect(Collectors.toList());
			pricesPlanService.saveBatch(newPlans);
		}
		return Result.OK("编辑成功!");
	}

	 /**
	  *   通过id删除
	  *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算计划-通过id删除")
	@Operation(summary="预算计划-通过id删除")
	@RequiresPermissions("managesystem:budget_plan:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		budgetPlanService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "预算计划-批量删除")
	@Operation(summary="预算计划-批量删除")
	@RequiresPermissions("managesystem:budget_plan:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.budgetPlanService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "预算计划-通过id查询")
	@Operation(summary="预算计划-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<BudgetPlan> queryById(@RequestParam(name="id",required=true) String id) {
		BudgetPlan budgetPlan = budgetPlanService.getById(id);
		if(budgetPlan==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(budgetPlan);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param budgetPlan
    */
    @RequiresPermissions("managesystem:budget_plan:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BudgetPlan budgetPlan) {
        return super.exportXls(request, budgetPlan, BudgetPlan.class, "预算计划");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:budget_plan:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, BudgetPlan.class);
    }

	 /**
	  * 综合分析
	  */
	 @RequestMapping(value = "/comprehensiveAnalysis")
	 public Result<Map<String, Object>> comprehensiveAnalysis(BudgetPlan budgetPlan) {
		 Map<String,Object> resultMap = new HashMap<>();
		 //获取本年度计划统计
		 List<BudgetPlan> budgetPlans = budgetPlanService.queryPlanPrices(budgetPlan);
		 resultMap.put("txt","获取本年度预算计划和支付计划");
		 resultMap.put("data",budgetPlans);
         return Result.OK(resultMap);
	 }
 }
