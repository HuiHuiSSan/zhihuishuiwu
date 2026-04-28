package org.jeecg.modules.managesystem.controller;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.ArrayUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.managesystem.entity.XzqhManage;
import org.jeecg.modules.managesystem.service.IXzqhManageService;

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
 * @Description: 行政区划表
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
@Tag(name="行政区划表")
@RestController
@RequestMapping("/managesystem/xzqhManage")
@Slf4j
public class XzqhManageController extends JeecgController<XzqhManage, IXzqhManageService> {
	@Autowired
	private IXzqhManageService xzqhManageService;
	
	/**
	 * 分页列表查询
	 *
	 * @param xzqhManage
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "行政区划表-分页列表查询")
	@Operation(summary="行政区划表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<XzqhManage>> queryPageList(XzqhManage xzqhManage,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<XzqhManage> queryWrapper = QueryGenerator.initQueryWrapper(xzqhManage, req.getParameterMap());
		Page<XzqhManage> page = new Page<XzqhManage>(pageNo, pageSize);
		IPage<XzqhManage> pageList = xzqhManageService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 /**
	  * 获取类别下拉树列表
	  */
	 @GetMapping("/treeselect")
	 public Result treeselect(XzqhManage xzqhManage)
	 {
		 List<XzqhManage> types = xzqhManageService.selectXzqhManageList(xzqhManage);
		 return Result.ok(xzqhManageService.buildTreeSelect(types));
	 }

	 /**
	  * 查询列表（排除节点）
	  */
	 @GetMapping("/list/exclude/{id}")
	 public Result excludeChild(@PathVariable(value = "id", required = false) Long id)
	 {
		 List<XzqhManage> mtTypes = xzqhManageService.selectXzqhManageList(new XzqhManage());
		 Iterator<XzqhManage> it = mtTypes.iterator();
		 while (it.hasNext())
		 {
			 XzqhManage d = (XzqhManage) it.next();
			 if (d.getId().equals(id) || containsAncestor(d, id)) {
				 it.remove();
			 }
		 }
		 return Result.ok(mtTypes);
	 }
	 // 辅助方法：检查祖先ID是否包含目标ID
	 private boolean containsAncestor(XzqhManage d, Long targetId) {
		 if (d.getAncestors() == null) return false;
		 String[] ancestors = d.getAncestors().split(",");
		 for (String ancestor : ancestors) {
			 if (ancestor.equals(targetId.toString())) {
				 return true;
			 }
		 }
		 return false;
	 }
	/**
	 *   添加
	 *
	 * @param xzqhManage
	 * @return
	 */
	@AutoLog(value = "行政区划表-添加")
	@Operation(summary="行政区划表-添加")
	@RequiresPermissions("xzqhmanage:xzqh_manage:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody XzqhManage xzqhManage) {
		xzqhManageService.save(xzqhManage);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param xzqhManage
	 * @return
	 */
	@AutoLog(value = "行政区划表-编辑")
	@Operation(summary="行政区划表-编辑")
	@RequiresPermissions("xzqhmanage:xzqh_manage:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody XzqhManage xzqhManage) {
		xzqhManageService.updateById(xzqhManage);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "行政区划表-通过id删除")
	@Operation(summary="行政区划表-通过id删除")
	@RequiresPermissions("xzqhmanage:xzqh_manage:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		xzqhManageService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "行政区划表-批量删除")
	@Operation(summary="行政区划表-批量删除")
	@RequiresPermissions("xzqhmanage:xzqh_manage:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.xzqhManageService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "行政区划表-通过id查询")
	@Operation(summary="行政区划表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<XzqhManage> queryById(@RequestParam(name="id",required=true) String id) {
		XzqhManage xzqhManage = xzqhManageService.getById(id);
		if(xzqhManage==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(xzqhManage);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param xzqhManage
    */
    @RequiresPermissions("xzqhmanage:xzqh_manage:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, XzqhManage xzqhManage) {
        return super.exportXls(request, xzqhManage, XzqhManage.class, "行政区划表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("xzqhmanage:xzqh_manage:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, XzqhManage.class);
    }

}
