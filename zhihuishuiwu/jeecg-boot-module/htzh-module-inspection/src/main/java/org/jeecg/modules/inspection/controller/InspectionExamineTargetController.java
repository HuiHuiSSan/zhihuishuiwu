package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionExamineTarget;
import org.jeecg.modules.inspection.service.IInspectionExamineTargetService;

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
 * @Description: 考核指标
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Tag(name="考核指标")
@RestController
@RequestMapping("/inspection/inspectionExamineTarget")
@Slf4j
public class InspectionExamineTargetController extends JeecgController<InspectionExamineTarget, IInspectionExamineTargetService> {
	@Autowired
	private IInspectionExamineTargetService inspectionExamineTargetService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionExamineTarget
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "考核指标-分页列表查询")
	@Operation(summary="考核指标-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionExamineTarget>> queryPageList(InspectionExamineTarget inspectionExamineTarget,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionExamineTarget> queryWrapper = QueryGenerator.initQueryWrapper(inspectionExamineTarget, req.getParameterMap());
		Page<InspectionExamineTarget> page = new Page<InspectionExamineTarget>(pageNo, pageSize);
		IPage<InspectionExamineTarget> pageList = inspectionExamineTargetService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param inspectionExamineTarget
	 * @return
	 */
	@AutoLog(value = "考核指标-添加")
	@Operation(summary="考核指标-添加")
	@RequiresPermissions("inspection:inspection_examine_target:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionExamineTarget inspectionExamineTarget) {
		inspectionExamineTargetService.save(inspectionExamineTarget);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionExamineTarget
	 * @return
	 */
	@AutoLog(value = "考核指标-编辑")
	@Operation(summary="考核指标-编辑")
	@RequiresPermissions("inspection:inspection_examine_target:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionExamineTarget inspectionExamineTarget) {
		inspectionExamineTargetService.updateById(inspectionExamineTarget);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "考核指标-通过id删除")
	@Operation(summary="考核指标-通过id删除")
	@RequiresPermissions("inspection:inspection_examine_target:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionExamineTargetService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "考核指标-批量删除")
	@Operation(summary="考核指标-批量删除")
	@RequiresPermissions("inspection:inspection_examine_target:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionExamineTargetService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "考核指标-通过id查询")
	@Operation(summary="考核指标-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionExamineTarget> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionExamineTarget inspectionExamineTarget = inspectionExamineTargetService.getById(id);
		if(inspectionExamineTarget==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionExamineTarget);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionExamineTarget
    */
    @RequiresPermissions("inspection:inspection_examine_target:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionExamineTarget inspectionExamineTarget) {
        return super.exportXls(request, inspectionExamineTarget, InspectionExamineTarget.class, "考核指标");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_examine_target:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionExamineTarget.class);
    }

}
