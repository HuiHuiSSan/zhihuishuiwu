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
import org.jeecg.modules.managesystem.entity.ConstructionStatus;
import org.jeecg.modules.managesystem.service.IConstructionStatusService;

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
 * @Description: 施工任务表
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
@Tag(name="施工任务表")
@RestController
@RequestMapping("/managesystem/constructionStatus")
@Slf4j
public class ConstructionStatusController extends JeecgController<ConstructionStatus, IConstructionStatusService> {
	@Autowired
	private IConstructionStatusService constructionStatusService;
	
	/**
	 * 分页列表查询
	 *
	 * @param constructionStatus
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "施工任务表-分页列表查询")
	@Operation(summary="施工任务表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ConstructionStatus>> queryPageList(ConstructionStatus constructionStatus,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<ConstructionStatus> queryWrapper = QueryGenerator.initQueryWrapper(constructionStatus, req.getParameterMap());
		Page<ConstructionStatus> page = new Page<ConstructionStatus>(pageNo, pageSize);
		//IPage<ConstructionStatus> pageList = constructionStatusService.page(page, queryWrapper);
		return Result.OK(constructionStatusService.queryJoin(page, queryWrapper));
	}
	
	/**
	 *   添加
	 *
	 * @param constructionStatus
	 * @return
	 */
	@AutoLog(value = "施工任务表-添加")
	@Operation(summary="施工任务表-添加")
	@RequiresPermissions("managesystem:construction_status:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ConstructionStatus constructionStatus) {

		constructionStatusService.save(constructionStatus);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param constructionStatus
	 * @return
	 */
	@AutoLog(value = "施工任务表-编辑")
	@Operation(summary="施工任务表-编辑")
	@RequiresPermissions("managesystem:construction_status:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ConstructionStatus constructionStatus) {
		constructionStatusService.updateById(constructionStatus);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "施工任务表-通过id删除")
	@Operation(summary="施工任务表-通过id删除")
	@RequiresPermissions("managesystem:construction_status:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		constructionStatusService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "施工任务表-批量删除")
	@Operation(summary="施工任务表-批量删除")
	@RequiresPermissions("managesystem:construction_status:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.constructionStatusService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "施工任务表-通过id查询")
	@Operation(summary="施工任务表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ConstructionStatus> queryById(@RequestParam(name="id",required=true) String id) {
		ConstructionStatus constructionStatus = constructionStatusService.getById(id);
		if(constructionStatus==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(constructionStatus);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param constructionStatus
    */
    @RequiresPermissions("managesystem:construction_status:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ConstructionStatus constructionStatus) {
        return super.exportXls(request, constructionStatus, ConstructionStatus.class, "施工任务表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:construction_status:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ConstructionStatus.class);
    }

}
