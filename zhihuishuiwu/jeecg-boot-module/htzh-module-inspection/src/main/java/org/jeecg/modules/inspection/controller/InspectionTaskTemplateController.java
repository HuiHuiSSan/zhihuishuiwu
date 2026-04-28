package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.aliyun.oss.ServiceException;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionTaskTemplate;
import org.jeecg.modules.inspection.service.IInspectionTaskTemplateService;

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
 * @Description: 巡检任务模版
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Tag(name="巡检任务模版")
@RestController
@RequestMapping("/inspection/inspectionTaskTemplate")
@Slf4j
public class InspectionTaskTemplateController extends JeecgController<InspectionTaskTemplate, IInspectionTaskTemplateService> {
	@Autowired
	private IInspectionTaskTemplateService inspectionTaskTemplateService;

	/**
	 * 分页列表查询
	 *
	 * @param inspectionTaskTemplate
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
//@AutoLog(value = "巡检任务模版-分页列表查询")
	@Operation(summary="巡检任务模版-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionTaskTemplate>> queryPageList(InspectionTaskTemplate inspectionTaskTemplate,
															   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															   HttpServletRequest req) {
		QueryWrapper<InspectionTaskTemplate> queryWrapper = QueryGenerator.initQueryWrapper(inspectionTaskTemplate, req.getParameterMap());

		// 直接覆盖排序条件
		queryWrapper.last("ORDER BY task_state ASC");

		Page<InspectionTaskTemplate> page = new Page<InspectionTaskTemplate>(pageNo, pageSize);
		IPage<InspectionTaskTemplate> pageList = inspectionTaskTemplateService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param inspectionTaskTemplate
	 * @return
	 */
	@AutoLog(value = "巡检任务模版-添加")
	@Operation(summary="巡检任务模版-添加")
	@RequiresPermissions("inspection:inspection_task_template:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionTaskTemplate inspectionTaskTemplate) {
		inspectionTaskTemplateService.insertByTaks(inspectionTaskTemplate);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param inspectionTaskTemplate
	 * @return
	 */
	@AutoLog(value = "巡检任务模版-编辑")
	@Operation(summary="巡检任务模版-编辑")
	@RequiresPermissions("inspection:inspection_task_template:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionTaskTemplate inspectionTaskTemplate) {
		inspectionTaskTemplateService.updateByTaks(inspectionTaskTemplate);
		return Result.OK("编辑成功!");
	}

	/**
	 * 任务下发
	 *
	 * @param inspectionTaskTemplate
	 * @return
	 */
	@AutoLog(value = "巡检任务模版-任务下发")
	@Operation(summary="巡检任务模版-任务下发")
	@RequiresPermissions("inspection:inspection_task_template:distribute")
	@RequestMapping(value = "/distribute", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> distribute(@RequestBody InspectionTaskTemplate inspectionTaskTemplate) {
		try {
			inspectionTaskTemplateService.distributeTask(inspectionTaskTemplate);
			return Result.OK("任务下发成功!");
		} catch (ServiceException e) {
			log.error("任务下发失败", e);
			return Result.error(e.getMessage());
		} catch (Exception e) {
			log.error("任务下发失败", e);
			return Result.error("任务下发失败");
		}
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "巡检任务模版-通过id删除")
	@Operation(summary="巡检任务模版-通过id删除")
	@RequiresPermissions("inspection:inspection_task_template:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionTaskTemplateService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检任务模版-批量删除")
	@Operation(summary="巡检任务模版-批量删除")
	@RequiresPermissions("inspection:inspection_task_template:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionTaskTemplateService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检任务模版-通过id查询")
	@Operation(summary="巡检任务模版-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionTaskTemplate> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionTaskTemplate inspectionTaskTemplate = inspectionTaskTemplateService.getById(id);
		if(inspectionTaskTemplate==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionTaskTemplate);
	}

	/**
	 * 导出excel
	 *
	 * @param request
	 * @param inspectionTaskTemplate
	 */
	@RequiresPermissions("inspection:inspection_task_template:exportXls")
	@RequestMapping(value = "/exportXls")
	public ModelAndView exportXls(HttpServletRequest request, InspectionTaskTemplate inspectionTaskTemplate) {
		return super.exportXls(request, inspectionTaskTemplate, InspectionTaskTemplate.class, "巡检任务模版");
	}

	/**
	 * 通过excel导入数据
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequiresPermissions("inspection:inspection_task_template:importExcel")
	@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
	public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		return super.importExcel(request, response, InspectionTaskTemplate.class);
	}

}