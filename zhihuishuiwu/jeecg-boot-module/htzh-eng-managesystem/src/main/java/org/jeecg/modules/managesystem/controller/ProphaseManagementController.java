package org.jeecg.modules.managesystem.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.managesystem.entity.ProphaseManagement;
import org.jeecg.modules.managesystem.service.IProphaseManagementService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 前期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Tag(name="前期管理")
@RestController
@RequestMapping("/managesystem/prophaseManagement")
@Slf4j
public class ProphaseManagementController extends JeecgController<ProphaseManagement, IProphaseManagementService> {
	@Autowired
	private IProphaseManagementService prophaseManagementService;
	
	/**
	 * 分页列表查询
	 *
	 * @param prophaseManagement
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "前期管理-分页列表查询")
	@Operation(summary="前期管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ProphaseManagement>> queryPageList(ProphaseManagement prophaseManagement,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, @RequestParam(name="projectCode", defaultValue="") String projectCode,
								   HttpServletRequest req) {
        QueryWrapper<ProphaseManagement> queryWrapper = QueryGenerator.initQueryWrapper(prophaseManagement, req.getParameterMap());
		Page<ProphaseManagement> page = new Page<ProphaseManagement>(pageNo, pageSize);
		//IPage<ProphaseManagement> pageList = prophaseManagementService.page(page, queryWrapper);
		return Result.OK(prophaseManagementService.queryJoin(page, queryWrapper,projectCode));
	}
	
	/**
	 *   添加
	 *
	 * @param prophaseManagement
	 * @return
	 */
	@AutoLog(value = "前期管理-添加")
	@Operation(summary="前期管理-添加")
	@RequiresPermissions("managesystem:prophase_management:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ProphaseManagement prophaseManagement) {
		prophaseManagement.setProjectCode(prophaseManagement.getPlannedProjectNum());
		prophaseManagementService.save(prophaseManagement);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param prophaseManagement
	 * @return
	 */
	@AutoLog(value = "前期管理-编辑")
	@Operation(summary="前期管理-编辑")
	@RequiresPermissions("managesystem:prophase_management:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ProphaseManagement prophaseManagement) {
		prophaseManagementService.updateById(prophaseManagement);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "前期管理-通过id删除")
	@Operation(summary="前期管理-通过id删除")
	@RequiresPermissions("managesystem:prophase_management:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		prophaseManagementService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "前期管理-批量删除")
	@Operation(summary="前期管理-批量删除")
	@RequiresPermissions("managesystem:prophase_management:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.prophaseManagementService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "前期管理-通过id查询")
	@Operation(summary="前期管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ProphaseManagement> queryById(@RequestParam(name="id",required=true) String id) {
		ProphaseManagement prophaseManagement = prophaseManagementService.getById(id);
		if(prophaseManagement==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(prophaseManagement);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param prophaseManagement
    */
    @RequiresPermissions("managesystem:prophase_management:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ProphaseManagement prophaseManagement) {
        return super.exportXls(request, prophaseManagement, ProphaseManagement.class, "前期管理");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:prophase_management:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ProphaseManagement.class);
    }

}
