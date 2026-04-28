package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionDropProject;
import org.jeecg.modules.inspection.service.IInspectionDropProjectService;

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
 * @Description: 巡检子项目
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
@Tag(name="巡检子项目")
@RestController
@RequestMapping("/inspection/inspectionDropProject")
@Slf4j
public class InspectionDropProjectController extends JeecgController<InspectionDropProject, IInspectionDropProjectService> {
	@Autowired
	private IInspectionDropProjectService inspectionDropProjectService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionDropProject
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "巡检子项目-分页列表查询")
	@Operation(summary="巡检子项目-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionDropProject>> queryPageList(InspectionDropProject inspectionDropProject,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionDropProject> queryWrapper = QueryGenerator.initQueryWrapper(inspectionDropProject, req.getParameterMap());
		Page<InspectionDropProject> page = new Page<InspectionDropProject>(pageNo, pageSize);
		IPage<InspectionDropProject> pageList = inspectionDropProjectService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionDropProject
	 * @return
	 */
	@AutoLog(value = "巡检子项目-添加")
	@Operation(summary="巡检子项目-添加")
//	@RequiresPermissions("inspection:inspection_drop_project:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionDropProject inspectionDropProject) {
		inspectionDropProjectService.save(inspectionDropProject);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionDropProject
	 * @return
	 */
	@AutoLog(value = "巡检子项目-编辑")
	@Operation(summary="巡检子项目-编辑")
//	@RequiresPermissions("inspection:inspection_drop_project:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionDropProject inspectionDropProject) {
		inspectionDropProjectService.updateById(inspectionDropProject);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "巡检子项目-通过id删除")
	@Operation(summary="巡检子项目-通过id删除")
//	@RequiresPermissions("inspection:inspection_drop_project:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionDropProjectService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检子项目-批量删除")
	@Operation(summary="巡检子项目-批量删除")
//	@RequiresPermissions("inspection:inspection_drop_project:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionDropProjectService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检子项目-通过id查询")
	@Operation(summary="巡检子项目-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionDropProject> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionDropProject inspectionDropProject = inspectionDropProjectService.getById(id);
		if(inspectionDropProject==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionDropProject);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionDropProject
    */
//    @RequiresPermissions("inspection:inspection_drop_project:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionDropProject inspectionDropProject) {
        return super.exportXls(request, inspectionDropProject, InspectionDropProject.class, "巡检子项目");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
//    @RequiresPermissions("inspection:inspection_drop_project:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionDropProject.class);
    }

}
