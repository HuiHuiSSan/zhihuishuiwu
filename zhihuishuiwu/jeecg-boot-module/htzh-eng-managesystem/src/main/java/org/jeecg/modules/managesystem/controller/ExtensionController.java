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
import org.jeecg.modules.managesystem.entity.Extension;
import org.jeecg.modules.managesystem.entity.ProgressManagement;
import org.jeecg.modules.managesystem.entity.ProphaseManagement;
import org.jeecg.modules.managesystem.service.IExtensionService;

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
 * @Description: 延期
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
@Tag(name="延期")
@RestController
@RequestMapping("/managesystem/extension")
@Slf4j
public class ExtensionController extends JeecgController<Extension, IExtensionService> {
	@Autowired
	private IExtensionService extensionService;
	
	/**
	 * 分页列表查询
	 *
	 * @param extension
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "延期-分页列表查询")
	@Operation(summary="延期-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<Extension>> queryPageList(Extension extension,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<Extension> queryWrapper = QueryGenerator.initQueryWrapper(extension, req.getParameterMap());
		Page<Extension> page = new Page<Extension>(pageNo, pageSize);
		IPage<Extension> pageList = extensionService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param extension
	 * @return
	 */
	@AutoLog(value = "延期-添加")
	@Operation(summary="延期-添加")
	@RequiresPermissions("managesystem:extension:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody Extension extension) {
		ProgressManagement prophaseManagement = new ProgressManagement();
		extension.setProphaseCode(prophaseManagement.getId());
		extensionService.save(extension);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param extension
	 * @return
	 */
	@AutoLog(value = "延期-编辑")
	@Operation(summary="延期-编辑")
	@RequiresPermissions("managesystem:extension:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody Extension extension) {
		extensionService.updateById(extension);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "延期-通过id删除")
	@Operation(summary="延期-通过id删除")
	@RequiresPermissions("managesystem:extension:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		extensionService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "延期-批量删除")
	@Operation(summary="延期-批量删除")
	@RequiresPermissions("managesystem:extension:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.extensionService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "延期-通过id查询")
	@Operation(summary="延期-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<Extension> queryById(@RequestParam(name="id",required=true) String id) {
		Extension extension = extensionService.getById(id);
		if(extension==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(extension);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param extension
    */
    @RequiresPermissions("managesystem:extension:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Extension extension) {
        return super.exportXls(request, extension, Extension.class, "延期");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:extension:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, Extension.class);
    }

}
