package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.val;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionDropProject;
import org.jeecg.modules.inspection.entity.InspectionDropSubtable;
import org.jeecg.modules.inspection.mapper.InspectionDropProjectMapper;
import org.jeecg.modules.inspection.service.IInspectionDropProjectService;
import org.jeecg.modules.inspection.service.IInspectionDropSubtableService;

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
 * @Description: 巡检项目子表
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
@Tag(name="巡检项目子表")
@RestController
@RequestMapping("/inspection/inspectionDropSubtable")
@Slf4j
public class InspectionDropSubtableController extends JeecgController<InspectionDropSubtable, IInspectionDropSubtableService> {
	@Autowired
	private IInspectionDropSubtableService inspectionDropSubtableService;

	 @Autowired
	 private IInspectionDropProjectService projectService;

	 @Autowired
	 private InspectionDropProjectMapper projectMapper;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionDropSubtable
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "巡检项目子表-分页列表查询")
	@Operation(summary="巡检项目子表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionDropSubtable>> queryPageList(InspectionDropSubtable inspectionDropSubtable,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionDropSubtable> queryWrapper = QueryGenerator.initQueryWrapper(inspectionDropSubtable, req.getParameterMap());
		Page<InspectionDropSubtable> page = new Page<InspectionDropSubtable>(pageNo, pageSize);
		final IPage<InspectionDropSubtable> subtablePage = inspectionDropSubtableService.page(page, queryWrapper);
		if (subtablePage.getRecords().size()>0) {
			for (int i = 0; i < subtablePage.getRecords().size(); i++) {
				InspectionDropProject project = new InspectionDropProject();
				project.setProjectId(subtablePage.getRecords().get(i).getId());
				final List<InspectionDropProject> dataList = projectMapper.getDataList(project);
				subtablePage.getRecords().get(i).setProjectSubtableList(dataList);
			}
		}
		IPage<InspectionDropSubtable> pageList = subtablePage;
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionDropSubtable
	 * @return
	 */
	@AutoLog(value = "巡检项目子表-添加")
	@Operation(summary="巡检项目子表-添加")
//	@RequiresPermissions("inspection:inspection_drop_subtable:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionDropSubtable inspectionDropSubtable) {
		inspectionDropSubtableService.save(inspectionDropSubtable);
		final List<InspectionDropProject> list = inspectionDropSubtable.getProjectSubtableList();
		InspectionDropProject project = new InspectionDropProject();
		project.setProjectId(inspectionDropSubtable.getId());
		final List<InspectionDropProject> projectList = projectMapper.getDataList(project);
		if (projectList.size()>0) {
			if (list.size()>0) {
				projectMapper.deleteByProjectId(inspectionDropSubtable.getId());
				for (int i=0; i<list.size(); i++){
					InspectionDropProject subtable = new InspectionDropProject();
					subtable.setDropId(inspectionDropSubtable.getDropId());
					subtable.setDropCode(inspectionDropSubtable.getDropCode());
					subtable.setDropName(inspectionDropSubtable.getDropName());
					subtable.setProjectId(inspectionDropSubtable.getId());
					subtable.setPatrolProject(inspectionDropSubtable.getPatrolProject());
					subtable.setSubProject(list.get(i).getSubProject());
					projectService.save(subtable);
				}
			}
		}else {
			if (list.size()>0) {
				for (int i=0; i<list.size(); i++){
					InspectionDropProject subtable = new InspectionDropProject();
					subtable.setDropId(inspectionDropSubtable.getDropId());
					subtable.setDropCode(inspectionDropSubtable.getDropCode());
					subtable.setDropName(inspectionDropSubtable.getDropName());
					subtable.setProjectId(inspectionDropSubtable.getId());
					subtable.setPatrolProject(inspectionDropSubtable.getPatrolProject());
					subtable.setSubProject(list.get(i).getSubProject());
					projectService.save(subtable);
				}
			}
		}
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionDropSubtable
	 * @return
	 */
	@AutoLog(value = "巡检项目子表-编辑")
	@Operation(summary="巡检项目子表-编辑")
//	@RequiresPermissions("inspection:inspection_drop_subtable:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionDropSubtable inspectionDropSubtable) {
		inspectionDropSubtableService.updateById(inspectionDropSubtable);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "巡检项目子表-通过id删除")
	@Operation(summary="巡检项目子表-通过id删除")
//	@RequiresPermissions("inspection:inspection_drop_subtable:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionDropSubtableService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检项目子表-批量删除")
	@Operation(summary="巡检项目子表-批量删除")
//	@RequiresPermissions("inspection:inspection_drop_subtable:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionDropSubtableService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检项目子表-通过id查询")
	@Operation(summary="巡检项目子表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionDropSubtable> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionDropSubtable inspectionDropSubtable = inspectionDropSubtableService.getById(id);
		if(inspectionDropSubtable==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionDropSubtable);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionDropSubtable
    */
//    @RequiresPermissions("inspection:inspection_drop_subtable:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionDropSubtable inspectionDropSubtable) {
        return super.exportXls(request, inspectionDropSubtable, InspectionDropSubtable.class, "巡检项目子表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
//    @RequiresPermissions("inspection:inspection_drop_subtable:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionDropSubtable.class);
    }

}
