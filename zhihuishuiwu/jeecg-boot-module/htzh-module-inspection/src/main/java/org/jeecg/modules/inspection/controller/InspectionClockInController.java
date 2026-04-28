package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionClockIn;
import org.jeecg.modules.inspection.service.IInspectionClockInService;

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
 * @Description: 巡检打卡记录
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Tag(name="巡检打卡记录")
@RestController
@RequestMapping("/inspection/inspectionClockIn")
@Slf4j
public class InspectionClockInController extends JeecgController<InspectionClockIn, IInspectionClockInService> {
	@Autowired
	private IInspectionClockInService inspectionClockInService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionClockIn
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "巡检打卡记录-分页列表查询")
	@Operation(summary="巡检打卡记录-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionClockIn>> queryPageList(InspectionClockIn inspectionClockIn,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionClockIn> queryWrapper = QueryGenerator.initQueryWrapper(inspectionClockIn, req.getParameterMap());
		Page<InspectionClockIn> page = new Page<InspectionClockIn>(pageNo, pageSize);
		IPage<InspectionClockIn> pageList = inspectionClockInService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionClockIn
	 * @return
	 */
	@AutoLog(value = "巡检打卡记录-添加")
	@Operation(summary="巡检打卡记录-添加")
//	@RequiresPermissions("inspection:inspection_clock_in:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionClockIn inspectionClockIn) {
		inspectionClockInService.save(inspectionClockIn);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionClockIn
	 * @return
	 */
	@AutoLog(value = "巡检打卡记录-编辑")
	@Operation(summary="巡检打卡记录-编辑")
//	@RequiresPermissions("inspection:inspection_clock_in:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionClockIn inspectionClockIn) {
		inspectionClockInService.updateById(inspectionClockIn);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "巡检打卡记录-通过id删除")
	@Operation(summary="巡检打卡记录-通过id删除")
//	@RequiresPermissions("inspection:inspection_clock_in:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionClockInService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检打卡记录-批量删除")
	@Operation(summary="巡检打卡记录-批量删除")
//	@RequiresPermissions("inspection:inspection_clock_in:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionClockInService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检打卡记录-通过id查询")
	@Operation(summary="巡检打卡记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionClockIn> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionClockIn inspectionClockIn = inspectionClockInService.getById(id);
		if(inspectionClockIn==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionClockIn);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionClockIn
    */
//    @RequiresPermissions("inspection:inspection_clock_in:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionClockIn inspectionClockIn) {
        return super.exportXls(request, inspectionClockIn, InspectionClockIn.class, "巡检打卡记录");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
//    @RequiresPermissions("inspection:inspection_clock_in:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionClockIn.class);
    }

}
