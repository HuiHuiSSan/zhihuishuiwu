package org.htzh.module.management.deviceType.controller;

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
import org.htzh.module.management.deviceType.entity.ManageDeviceType;
import org.htzh.module.management.deviceType.service.IManageDeviceTypeService;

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
 * @Description: manage_device_type
 * @Author: jeecg-boot
 * @Date:   2025-07-04
 * @Version: V1.0
 */
@Tag(name="manage_device_type")
@RestController
@RequestMapping("/management/manageDeviceType")
@Slf4j
public class ManageDeviceTypeController extends JeecgController<ManageDeviceType, IManageDeviceTypeService> {
	@Autowired
	private IManageDeviceTypeService manageDeviceTypeService;
	
	/**
	 * 分页列表查询
	 *
	 * @param manageDeviceType
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "manage_device_type-分页列表查询")
	@Operation(summary="manage_device_type-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ManageDeviceType>> queryPageList(ManageDeviceType manageDeviceType,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<ManageDeviceType> queryWrapper = QueryGenerator.initQueryWrapper(manageDeviceType, req.getParameterMap());
		Page<ManageDeviceType> page = new Page<ManageDeviceType>(pageNo, pageSize);
		IPage<ManageDeviceType> pageList = manageDeviceTypeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param manageDeviceType
	 * @return
	 */
	@AutoLog(value = "manage_device_type-添加")
	@Operation(summary="manage_device_type-添加")
	@RequiresPermissions("deviceType:manage_device_type:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ManageDeviceType manageDeviceType) {
		manageDeviceTypeService.save(manageDeviceType);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param manageDeviceType
	 * @return
	 */
	@AutoLog(value = "manage_device_type-编辑")
	@Operation(summary="manage_device_type-编辑")
	@RequiresPermissions("deviceType:manage_device_type:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ManageDeviceType manageDeviceType) {
		manageDeviceTypeService.updateById(manageDeviceType);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "manage_device_type-通过id删除")
	@Operation(summary="manage_device_type-通过id删除")
	@RequiresPermissions("deviceType:manage_device_type:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		manageDeviceTypeService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "manage_device_type-批量删除")
	@Operation(summary="manage_device_type-批量删除")
	@RequiresPermissions("deviceType:manage_device_type:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.manageDeviceTypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "manage_device_type-通过id查询")
	@Operation(summary="manage_device_type-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ManageDeviceType> queryById(@RequestParam(name="id",required=true) String id) {
		ManageDeviceType manageDeviceType = manageDeviceTypeService.getById(id);
		if(manageDeviceType==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(manageDeviceType);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param manageDeviceType
    */
    @RequiresPermissions("deviceType:manage_device_type:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ManageDeviceType manageDeviceType) {
        return super.exportXls(request, manageDeviceType, ManageDeviceType.class, "manage_device_type");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("deviceType:manage_device_type:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ManageDeviceType.class);
    }

}
