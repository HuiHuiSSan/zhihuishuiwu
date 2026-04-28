package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionDropSubtable;
import org.jeecg.modules.inspection.entity.InspectionRoute;
import org.jeecg.modules.inspection.entity.InspectionRouteSubtable;
import org.jeecg.modules.inspection.mapper.InspectionRouteSubtableMapper;
import org.jeecg.modules.inspection.service.IInspectionRouteService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.inspection.service.IInspectionRouteSubtableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 巡检路线
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
@Tag(name="巡检路线")
@RestController
@RequestMapping("/inspection/inspectionRoute")
@Slf4j
public class InspectionRouteController extends JeecgController<InspectionRoute, IInspectionRouteService> {
	@Autowired
	private IInspectionRouteService inspectionRouteService;

	 @Autowired
	 private IInspectionRouteSubtableService subtableService;

	 @Autowired
	 private InspectionRouteSubtableMapper subtableMapper;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionRoute
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "巡检路线-分页列表查询")
	@Operation(summary="巡检路线-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionRoute>> queryPageList(InspectionRoute inspectionRoute,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionRoute> queryWrapper = QueryGenerator.initQueryWrapper(inspectionRoute, req.getParameterMap());
		Page<InspectionRoute> page = new Page<InspectionRoute>(pageNo, pageSize);
		final IPage<InspectionRoute> routePage = inspectionRouteService.page(page, queryWrapper);
		if (routePage.getRecords().size()>0) {
			for (int i = 0; i < routePage.getRecords().size(); i++) {
				InspectionRouteSubtable subtable = new InspectionRouteSubtable();
				subtable.setRouteId(routePage.getRecords().get(i).getId());
				final List<InspectionRouteSubtable> dataList = subtableMapper.getDataList(subtable);
				routePage.getRecords().get(i).setSubtableList(dataList);
			}
		}
		IPage<InspectionRoute> pageList = routePage;
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionRoute
	 * @return
	 */
	@AutoLog(value = "巡检路线-添加")
	@Operation(summary="巡检路线-添加")
	@RequiresPermissions("inspection:inspection_route:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionRoute inspectionRoute) {
		inspectionRouteService.save(inspectionRoute);
		final List<InspectionRouteSubtable> subtableList = inspectionRoute.getSubtableList();
		if (subtableList.size()>0 && subtableList !=null) {
			for (int i = 0; i < subtableList.size(); i++) {
				InspectionRouteSubtable subtable = new InspectionRouteSubtable();
				subtable.setRouteId(inspectionRoute.getId());
				subtable.setRouteName(inspectionRoute.getRouteName());
				subtable.setObjectId(inspectionRoute.getObjectId());
				subtable.setObjectName(inspectionRoute.getObjectName());
				subtable.setDropId(subtableList.get(i).getDropId());
				subtable.setDropName(subtableList.get(i).getDropName());
				subtable.setDropCode(subtableList.get(i).getDropCode());
				subtable.setRouteNum(subtableList.get(i).getRouteNum());
				subtableService.save(subtable);
			}
		}
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionRoute
	 * @return
	 */
	@AutoLog(value = "巡检路线-编辑")
	@Operation(summary="巡检路线-编辑")
	@RequiresPermissions("inspection:inspection_route:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionRoute inspectionRoute) {
		inspectionRouteService.updateById(inspectionRoute);
		subtableMapper.deleteByRouteId(inspectionRoute.getId());
		final List<InspectionRouteSubtable> subtableList = inspectionRoute.getSubtableList();
		if (subtableList.size()>0 && subtableList !=null) {
			for (int i = 0; i < subtableList.size(); i++) {
				InspectionRouteSubtable subtable = new InspectionRouteSubtable();
				subtable.setRouteId(inspectionRoute.getId());
				subtable.setRouteName(inspectionRoute.getRouteName());
				subtable.setObjectId(inspectionRoute.getObjectId());
				subtable.setObjectName(inspectionRoute.getObjectName());
				subtable.setDropId(subtableList.get(i).getDropId());
				subtable.setDropName(subtableList.get(i).getDropName());
				subtable.setDropCode(subtableList.get(i).getDropCode());
				subtable.setRouteNum(subtableList.get(i).getRouteNum());
				subtableService.save(subtable);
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
	@AutoLog(value = "巡检路线-通过id删除")
	@Operation(summary="巡检路线-通过id删除")
	@RequiresPermissions("inspection:inspection_route:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionRouteService.removeById(id);
		subtableMapper.deleteByRouteId(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检路线-批量删除")
	@Operation(summary="巡检路线-批量删除")
	@RequiresPermissions("inspection:inspection_route:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionRouteService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检路线-通过id查询")
	@Operation(summary="巡检路线-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionRoute> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionRoute inspectionRoute = inspectionRouteService.getById(id);
		if(inspectionRoute==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionRoute);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionRoute
    */
    @RequiresPermissions("inspection:inspection_route:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionRoute inspectionRoute) {
        return super.exportXls(request, inspectionRoute, InspectionRoute.class, "巡检路线");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_route:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionRoute.class);
    }

}
