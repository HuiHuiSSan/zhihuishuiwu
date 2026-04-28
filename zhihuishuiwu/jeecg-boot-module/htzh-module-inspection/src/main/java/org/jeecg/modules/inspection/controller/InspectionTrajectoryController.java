package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionTrajectory;
import org.jeecg.modules.inspection.service.IInspectionTrajectoryService;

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
 * @Description: 巡检轨迹上报
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Tag(name="巡检轨迹上报")
@RestController
@RequestMapping("/inspection/inspectionTrajectory")
@Slf4j
public class InspectionTrajectoryController extends JeecgController<InspectionTrajectory, IInspectionTrajectoryService> {
	@Autowired
	private IInspectionTrajectoryService inspectionTrajectoryService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionTrajectory
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "巡检轨迹上报-分页列表查询")
	@Operation(summary="巡检轨迹上报-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionTrajectory>> queryPageList(InspectionTrajectory inspectionTrajectory,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionTrajectory> queryWrapper = QueryGenerator.initQueryWrapper(inspectionTrajectory, req.getParameterMap());
		Page<InspectionTrajectory> page = new Page<InspectionTrajectory>(pageNo, pageSize);
		IPage<InspectionTrajectory> pageList = inspectionTrajectoryService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionTrajectory
	 * @return
	 */
	@AutoLog(value = "巡检轨迹上报-添加")
	@Operation(summary="巡检轨迹上报-添加")
//	@RequiresPermissions("inspection:inspection_trajectory:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionTrajectory inspectionTrajectory) {
		inspectionTrajectoryService.save(inspectionTrajectory);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionTrajectory
	 * @return
	 */
	@AutoLog(value = "巡检轨迹上报-编辑")
	@Operation(summary="巡检轨迹上报-编辑")
//	@RequiresPermissions("inspection:inspection_trajectory:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionTrajectory inspectionTrajectory) {
		inspectionTrajectoryService.updateById(inspectionTrajectory);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "巡检轨迹上报-通过id删除")
	@Operation(summary="巡检轨迹上报-通过id删除")
//	@RequiresPermissions("inspection:inspection_trajectory:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionTrajectoryService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检轨迹上报-批量删除")
	@Operation(summary="巡检轨迹上报-批量删除")
//	@RequiresPermissions("inspection:inspection_trajectory:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionTrajectoryService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检轨迹上报-通过id查询")
	@Operation(summary="巡检轨迹上报-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionTrajectory> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionTrajectory inspectionTrajectory = inspectionTrajectoryService.getById(id);
		if(inspectionTrajectory==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionTrajectory);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionTrajectory
    */
//    @RequiresPermissions("inspection:inspection_trajectory:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionTrajectory inspectionTrajectory) {
        return super.exportXls(request, inspectionTrajectory, InspectionTrajectory.class, "巡检轨迹上报");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
//    @RequiresPermissions("inspection:inspection_trajectory:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionTrajectory.class);
    }

}
