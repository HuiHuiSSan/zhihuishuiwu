package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionCheckAccept;
import org.jeecg.modules.inspection.service.IInspectionCheckAcceptService;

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
 * @Description: 维修验收
 * @Author: jeecg-boot
 * @Date:   2025-07-22
 * @Version: V1.0
 */
@Tag(name="维修验收")
@RestController
@RequestMapping("/inspection/inspectionCheckAccept")
@Slf4j
public class InspectionCheckAcceptController extends JeecgController<InspectionCheckAccept, IInspectionCheckAcceptService> {
	@Autowired
	private IInspectionCheckAcceptService inspectionCheckAcceptService;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionCheckAccept
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "维修验收-分页列表查询")
	@Operation(summary="维修验收-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionCheckAccept>> queryPageList(InspectionCheckAccept inspectionCheckAccept,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionCheckAccept> queryWrapper = QueryGenerator.initQueryWrapper(inspectionCheckAccept, req.getParameterMap());
		Page<InspectionCheckAccept> page = new Page<InspectionCheckAccept>(pageNo, pageSize);
		IPage<InspectionCheckAccept> pageList = inspectionCheckAcceptService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionCheckAccept
	 * @return
	 */
	@AutoLog(value = "维修验收-添加")
	@Operation(summary="维修验收-添加")
	@RequiresPermissions("inspection:inspection_check_accept:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionCheckAccept inspectionCheckAccept) {
		inspectionCheckAcceptService.save(inspectionCheckAccept);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionCheckAccept
	 * @return
	 */
	@AutoLog(value = "维修验收-编辑")
	@Operation(summary="维修验收-编辑")
	@RequiresPermissions("inspection:inspection_check_accept:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionCheckAccept inspectionCheckAccept) {
		inspectionCheckAcceptService.updateById(inspectionCheckAccept);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "维修验收-通过id删除")
	@Operation(summary="维修验收-通过id删除")
	@RequiresPermissions("inspection:inspection_check_accept:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionCheckAcceptService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "维修验收-批量删除")
	@Operation(summary="维修验收-批量删除")
	@RequiresPermissions("inspection:inspection_check_accept:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionCheckAcceptService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "维修验收-通过id查询")
	@Operation(summary="维修验收-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionCheckAccept> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionCheckAccept inspectionCheckAccept = inspectionCheckAcceptService.getById(id);
		if(inspectionCheckAccept==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionCheckAccept);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionCheckAccept
    */
    @RequiresPermissions("inspection:inspection_check_accept:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionCheckAccept inspectionCheckAccept) {
        return super.exportXls(request, inspectionCheckAccept, InspectionCheckAccept.class, "维修验收");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_check_accept:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionCheckAccept.class);
    }

}
