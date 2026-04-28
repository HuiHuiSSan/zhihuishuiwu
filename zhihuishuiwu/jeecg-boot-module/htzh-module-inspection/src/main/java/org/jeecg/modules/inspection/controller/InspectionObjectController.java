package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionObject;
import org.jeecg.modules.inspection.service.IInspectionObjectService;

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
 * @Description: 巡检对象
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
@Tag(name="巡检对象")
@RestController
@RequestMapping("/inspection/inspectionObject")
@Slf4j
public class InspectionObjectController extends JeecgController<InspectionObject, IInspectionObjectService> {
	@Autowired
	private IInspectionObjectService inspectionObjectService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionObject
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "巡检对象-分页列表查询")
	@Operation(summary="巡检对象-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionObject>> queryPageList(InspectionObject inspectionObject,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionObject> queryWrapper = QueryGenerator.initQueryWrapper(inspectionObject, req.getParameterMap());
		Page<InspectionObject> page = new Page<InspectionObject>(pageNo, pageSize);
		IPage<InspectionObject> pageList = inspectionObjectService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionObject
	 * @return
	 */
	@AutoLog(value = "巡检对象-添加")
	@Operation(summary="巡检对象-添加")
	@RequiresPermissions("inspection:inspection_object:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionObject inspectionObject) {
		inspectionObjectService.save(inspectionObject);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionObject
	 * @return
	 */
	@AutoLog(value = "巡检对象-编辑")
	@Operation(summary="巡检对象-编辑")
	@RequiresPermissions("inspection:inspection_object:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionObject inspectionObject) {
		inspectionObjectService.updateById(inspectionObject);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "巡检对象-通过id删除")
	@Operation(summary="巡检对象-通过id删除")
	@RequiresPermissions("inspection:inspection_object:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionObjectService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检对象-批量删除")
	@Operation(summary="巡检对象-批量删除")
	@RequiresPermissions("inspection:inspection_object:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionObjectService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检对象-通过id查询")
	@Operation(summary="巡检对象-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionObject> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionObject inspectionObject = inspectionObjectService.getById(id);
		if(inspectionObject==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionObject);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionObject
    */
    @RequiresPermissions("inspection:inspection_object:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionObject inspectionObject) {
        return super.exportXls(request, inspectionObject, InspectionObject.class, "巡检对象");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_object:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionObject.class);
    }

}
