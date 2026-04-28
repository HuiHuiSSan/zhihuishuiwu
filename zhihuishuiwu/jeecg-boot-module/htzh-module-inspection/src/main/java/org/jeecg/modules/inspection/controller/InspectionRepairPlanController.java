package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionRepairPlan;
import org.jeecg.modules.inspection.service.IInspectionRepairPlanService;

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
 * @Description: 维修方案
 * @Author: jeecg-boot
 * @Date:   2025-07-16
 * @Version: V1.0
 */
@Tag(name="维修方案")
@RestController
@RequestMapping("/inspection/inspectionRepairPlan")
@Slf4j
public class InspectionRepairPlanController extends JeecgController<InspectionRepairPlan, IInspectionRepairPlanService> {
	@Autowired
	private IInspectionRepairPlanService inspectionRepairPlanService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionRepairPlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "维修方案-分页列表查询")
	@Operation(summary="维修方案-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionRepairPlan>> queryPageList(InspectionRepairPlan inspectionRepairPlan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionRepairPlan> queryWrapper = QueryGenerator.initQueryWrapper(inspectionRepairPlan, req.getParameterMap());
		Page<InspectionRepairPlan> page = new Page<InspectionRepairPlan>(pageNo, pageSize);
		IPage<InspectionRepairPlan> pageList = inspectionRepairPlanService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionRepairPlan
	 * @return
	 */
	@AutoLog(value = "维修方案-添加")
	@Operation(summary="维修方案-添加")
	@RequiresPermissions("inspection:inspection_repair_plan:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionRepairPlan inspectionRepairPlan) {
		inspectionRepairPlanService.save(inspectionRepairPlan);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionRepairPlan
	 * @return
	 */
	@AutoLog(value = "维修方案-编辑")
	@Operation(summary="维修方案-编辑")
	@RequiresPermissions("inspection:inspection_repair_plan:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionRepairPlan inspectionRepairPlan) {
		inspectionRepairPlanService.updateById(inspectionRepairPlan);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "维修方案-通过id删除")
	@Operation(summary="维修方案-通过id删除")
	@RequiresPermissions("inspection:inspection_repair_plan:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionRepairPlanService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "维修方案-批量删除")
	@Operation(summary="维修方案-批量删除")
	@RequiresPermissions("inspection:inspection_repair_plan:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionRepairPlanService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "维修方案-通过id查询")
	@Operation(summary="维修方案-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionRepairPlan> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionRepairPlan inspectionRepairPlan = inspectionRepairPlanService.getById(id);
		if(inspectionRepairPlan==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionRepairPlan);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionRepairPlan
    */
    @RequiresPermissions("inspection:inspection_repair_plan:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionRepairPlan inspectionRepairPlan) {
        return super.exportXls(request, inspectionRepairPlan, InspectionRepairPlan.class, "维修方案");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_repair_plan:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionRepairPlan.class);
    }

}
