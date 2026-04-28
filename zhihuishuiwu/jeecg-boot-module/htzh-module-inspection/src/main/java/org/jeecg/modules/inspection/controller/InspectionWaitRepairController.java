package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionWaitRepair;
import org.jeecg.modules.inspection.service.IInspectionWaitRepairService;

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
 * @Description: 维修等待记录单
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
@Tag(name="维修等待记录单")
@RestController
@RequestMapping("/inspection/inspectionWaitRepair")
@Slf4j
public class InspectionWaitRepairController extends JeecgController<InspectionWaitRepair, IInspectionWaitRepairService> {
	@Autowired
	private IInspectionWaitRepairService inspectionWaitRepairService;

	/**
	 * 分页列表查询
	 *
	 * @param inspectionWaitRepair
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "维修等待记录单-分页列表查询")
	@Operation(summary="维修等待记录单-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionWaitRepair>> queryPageList(InspectionWaitRepair inspectionWaitRepair,
															 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															 @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															 HttpServletRequest req) {
		QueryWrapper<InspectionWaitRepair> queryWrapper = QueryGenerator.initQueryWrapper(inspectionWaitRepair, req.getParameterMap());

		// 直接覆盖排序条件
		queryWrapper.last("ORDER BY repair_state ASC");

		Page<InspectionWaitRepair> page = new Page<InspectionWaitRepair>(pageNo, pageSize);
		IPage<InspectionWaitRepair> pageList = inspectionWaitRepairService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param inspectionWaitRepair
	 * @return
	 */
	@AutoLog(value = "维修等待记录单-添加")
	@Operation(summary="维修等待记录单-添加")
	@RequiresPermissions("inspection:inspection_wait_repair:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionWaitRepair inspectionWaitRepair) {
		inspectionWaitRepairService.save(inspectionWaitRepair);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param inspectionWaitRepair
	 * @return
	 */
	@AutoLog(value = "维修等待记录单-编辑")
	@Operation(summary="维修等待记录单-编辑")
	@RequiresPermissions("inspection:inspection_wait_repair:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionWaitRepair inspectionWaitRepair) {
		inspectionWaitRepairService.updateById(inspectionWaitRepair);
		return Result.OK("编辑成功!");
	}

	/**
	 *  派发工单
	 *
	 * @param inspectionWaitRepair
	 * @return
	 */
	@AutoLog(value = "维修等待记录单-派发工单")
	@Operation(summary="维修等待记录单-派发工单")
	@RequiresPermissions("inspection:inspection_wait_repair:distribute")
	@RequestMapping(value = "/distribute", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> distributeWorkOrder(@RequestBody InspectionWaitRepair inspectionWaitRepair) {
		try {
			inspectionWaitRepairService.distributeWorkOrder(inspectionWaitRepair);
			return Result.OK("派发工单成功!");
		} catch (Exception e) {
			log.error("派发工单失败", e);
			return Result.error("派发工单失败：" + e.getMessage());
		}
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "维修等待记录单-通过id删除")
	@Operation(summary="维修等待记录单-通过id删除")
	@RequiresPermissions("inspection:inspection_wait_repair:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionWaitRepairService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "维修等待记录单-批量删除")
	@Operation(summary="维修等待记录单-批量删除")
	@RequiresPermissions("inspection:inspection_wait_repair:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionWaitRepairService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "维修等待记录单-通过id查询")
	@Operation(summary="维修等待记录单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionWaitRepair> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionWaitRepair inspectionWaitRepair = inspectionWaitRepairService.getById(id);
		if(inspectionWaitRepair==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionWaitRepair);
	}

	/**
	 * 导出excel
	 *
	 * @param request
	 * @param inspectionWaitRepair
	 */
	@RequiresPermissions("inspection:inspection_wait_repair:exportXls")
	@RequestMapping(value = "/exportXls")
	public ModelAndView exportXls(HttpServletRequest request, InspectionWaitRepair inspectionWaitRepair) {
		return super.exportXls(request, inspectionWaitRepair, InspectionWaitRepair.class, "维修等待记录单");
	}

	/**
	 * 通过excel导入数据
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequiresPermissions("inspection:inspection_wait_repair:importExcel")
	@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
	public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		return super.importExcel(request, response, InspectionWaitRepair.class);
	}

}