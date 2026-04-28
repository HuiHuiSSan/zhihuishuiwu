package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionRouteSubtable;
import org.jeecg.modules.inspection.service.IInspectionRouteSubtableService;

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
 * @Description: 巡检路线子表
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
@Tag(name="巡检路线子表")
@RestController
@RequestMapping("/inspection/inspectionRouteSubtable")
@Slf4j
public class InspectionRouteSubtableController extends JeecgController<InspectionRouteSubtable, IInspectionRouteSubtableService> {
	@Autowired
	private IInspectionRouteSubtableService inspectionRouteSubtableService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionRouteSubtable
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "巡检路线子表-分页列表查询")
	@Operation(summary="巡检路线子表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionRouteSubtable>> queryPageList(InspectionRouteSubtable inspectionRouteSubtable,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionRouteSubtable> queryWrapper = QueryGenerator.initQueryWrapper(inspectionRouteSubtable, req.getParameterMap());
		Page<InspectionRouteSubtable> page = new Page<InspectionRouteSubtable>(pageNo, pageSize);
		IPage<InspectionRouteSubtable> pageList = inspectionRouteSubtableService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionRouteSubtable
	 * @return
	 */
	@AutoLog(value = "巡检路线子表-添加")
	@Operation(summary="巡检路线子表-添加")
//	@RequiresPermissions("inspection:inspection_route_subtable:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionRouteSubtable inspectionRouteSubtable) {
		inspectionRouteSubtableService.save(inspectionRouteSubtable);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionRouteSubtable
	 * @return
	 */
	@AutoLog(value = "巡检路线子表-编辑")
	@Operation(summary="巡检路线子表-编辑")
//	@RequiresPermissions("inspection:inspection_route_subtable:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionRouteSubtable inspectionRouteSubtable) {
		inspectionRouteSubtableService.updateById(inspectionRouteSubtable);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "巡检路线子表-通过id删除")
	@Operation(summary="巡检路线子表-通过id删除")
//	@RequiresPermissions("inspection:inspection_route_subtable:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionRouteSubtableService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检路线子表-批量删除")
	@Operation(summary="巡检路线子表-批量删除")
//	@RequiresPermissions("inspection:inspection_route_subtable:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionRouteSubtableService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检路线子表-通过id查询")
	@Operation(summary="巡检路线子表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionRouteSubtable> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionRouteSubtable inspectionRouteSubtable = inspectionRouteSubtableService.getById(id);
		if(inspectionRouteSubtable==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionRouteSubtable);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionRouteSubtable
    */
//    @RequiresPermissions("inspection:inspection_route_subtable:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionRouteSubtable inspectionRouteSubtable) {
        return super.exportXls(request, inspectionRouteSubtable, InspectionRouteSubtable.class, "巡检路线子表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_route_subtable:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionRouteSubtable.class);
    }

}
