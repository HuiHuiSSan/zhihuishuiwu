package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionDrop;
import org.jeecg.modules.inspection.entity.InspectionDropProject;
import org.jeecg.modules.inspection.entity.InspectionDropSubtable;
import org.jeecg.modules.inspection.mapper.InspectionDropProjectMapper;
import org.jeecg.modules.inspection.mapper.InspectionDropSubtableMapper;
import org.jeecg.modules.inspection.service.IInspectionDropService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.inspection.service.IInspectionDropSubtableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 巡检点
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
@Tag(name="巡检点")
@RestController
@RequestMapping("/inspection/inspectionDrop")
@Slf4j
public class InspectionDropController extends JeecgController<InspectionDrop, IInspectionDropService> {
	@Autowired
	private IInspectionDropService inspectionDropService;

	 @Autowired
	 private InspectionDropSubtableController inspectionDropSubtableController;

	 @Autowired
	 private IInspectionDropSubtableService inspectionDropSubtableService;

	 @Autowired
	 private InspectionDropSubtableMapper inspectionDropSubtableMapper;

	 @Autowired
	 private InspectionDropProjectMapper projectMapper;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionDrop
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "巡检点-分页列表查询")
	@Operation(summary="巡检点-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionDrop>> queryPageList(InspectionDrop inspectionDrop,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionDrop> queryWrapper = QueryGenerator.initQueryWrapper(inspectionDrop, req.getParameterMap());
		Page<InspectionDrop> page = new Page<InspectionDrop>(pageNo, pageSize);
		final IPage<InspectionDrop> dropPage = inspectionDropService.page(page, queryWrapper);
		if (dropPage.getRecords().size()>0) {
			for (int i = 0; i < dropPage.getRecords().size(); i++) {
				InspectionDropSubtable subtable = new InspectionDropSubtable();
				subtable.setDropId(dropPage.getRecords().get(i).getId());
				final List<InspectionDropSubtable> subtableList = inspectionDropSubtableMapper.getDataList(subtable);
				dropPage.getRecords().get(i).setDropSubtableList(subtableList);

				if (subtableList.size()>0) {
					for (int j = 0; j < subtableList.size(); j++) {
						InspectionDropProject project = new InspectionDropProject();
						project.setProjectId(subtableList.get(j).getId());
						final List<InspectionDropProject> dataList = projectMapper.getDataList(project);
						subtableList.get(j).setProjectSubtableList(dataList);
					}
				}
			}
		}
		IPage<InspectionDrop> pageList = dropPage;
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionDrop
	 * @return
	 */
	@AutoLog(value = "巡检点-添加")
	@Operation(summary="巡检点-添加")
	@RequiresPermissions("inspection:inspection_drop:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionDrop inspectionDrop) {
		inspectionDropService.save(inspectionDrop);
		final List<InspectionDropSubtable> subtableList = inspectionDrop.getDropSubtableList();
		if (subtableList.size()>0 && subtableList !=null) {
			for (int i = 0; i < subtableList.size(); i++) {
				InspectionDropSubtable subtable = new InspectionDropSubtable();
				subtable.setDropId(inspectionDrop.getId());
				subtable.setDropCode(inspectionDrop.getDropCode());
				subtable.setDropName(inspectionDrop.getDropName());
				subtable.setPatrolProject(subtableList.get(i).getPatrolProject());
				subtable.setProjectSubtableList(subtableList.get(i).getProjectSubtableList());
				inspectionDropSubtableController.add(subtable);
			}
		}
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionDrop
	 * @return
	 */
	@AutoLog(value = "巡检点-编辑")
	@Operation(summary="巡检点-编辑")
	@RequiresPermissions("inspection:inspection_drop:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionDrop inspectionDrop) {
		inspectionDropService.updateById(inspectionDrop);
		inspectionDropSubtableService.deleteByDropId(inspectionDrop.getId());
		final List<InspectionDropSubtable> subtableList = inspectionDrop.getDropSubtableList();
		if (subtableList.size()>0 && subtableList !=null) {
			for (int i = 0; i < subtableList.size(); i++) {
				InspectionDropSubtable subtable = new InspectionDropSubtable();
				subtable.setDropId(inspectionDrop.getId());
				subtable.setDropCode(inspectionDrop.getDropCode());
				subtable.setDropName(inspectionDrop.getDropName());
				subtable.setPatrolProject(subtableList.get(i).getPatrolProject());
				subtable.setProjectSubtableList(subtableList.get(i).getProjectSubtableList());
				inspectionDropSubtableController.add(subtable);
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
	@AutoLog(value = "巡检点-通过id删除")
	@Operation(summary="巡检点-通过id删除")
	@RequiresPermissions("inspection:inspection_drop:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionDropService.removeById(id);
		inspectionDropSubtableService.deleteByDropId(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检点-批量删除")
	@Operation(summary="巡检点-批量删除")
	@RequiresPermissions("inspection:inspection_drop:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionDropService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检点-通过id查询")
	@Operation(summary="巡检点-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionDrop> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionDrop inspectionDrop = inspectionDropService.getDataById(id);
		if(inspectionDrop==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionDrop);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionDrop
    */
    @RequiresPermissions("inspection:inspection_drop:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionDrop inspectionDrop) {
        return super.exportXls(request, inspectionDrop, InspectionDrop.class, "巡检点");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_drop:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionDrop.class);
    }

}
