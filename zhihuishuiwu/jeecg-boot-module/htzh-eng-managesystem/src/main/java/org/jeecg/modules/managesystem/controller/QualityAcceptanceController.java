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
import org.jeecg.modules.managesystem.entity.QualityAcceptance;
import org.jeecg.modules.managesystem.service.IQualityAcceptanceService;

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
 * @Description: 质量验收
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
@Tag(name="质量验收")
@RestController
@RequestMapping("/managesystem/qualityAcceptance")
@Slf4j
public class QualityAcceptanceController extends JeecgController<QualityAcceptance, IQualityAcceptanceService> {
	@Autowired
	private IQualityAcceptanceService qualityAcceptanceService;
	
	/**
	 * 分页列表查询
	 *
	 * @param qualityAcceptance
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "质量验收-分页列表查询")
	@Operation(summary="质量验收-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<QualityAcceptance>> queryPageList(QualityAcceptance qualityAcceptance,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<QualityAcceptance> queryWrapper = QueryGenerator.initQueryWrapper(qualityAcceptance, req.getParameterMap());
		Page<QualityAcceptance> page = new Page<QualityAcceptance>(pageNo, pageSize);
		//IPage<QualityAcceptance> pageList = qualityAcceptanceService.page(page, queryWrapper);
		return Result.OK(qualityAcceptanceService.queryJoin(page, queryWrapper));
	}
	
	/**
	 *   添加
	 *
	 * @param qualityAcceptance
	 * @return
	 */
	@AutoLog(value = "质量验收-添加")
	@Operation(summary="质量验收-添加")
	@RequiresPermissions("managesystem:quality_acceptance:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody QualityAcceptance qualityAcceptance) {
		qualityAcceptanceService.save(qualityAcceptance);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param qualityAcceptance
	 * @return
	 */
	@AutoLog(value = "质量验收-编辑")
	@Operation(summary="质量验收-编辑")
	@RequiresPermissions("managesystem:quality_acceptance:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody QualityAcceptance qualityAcceptance) {
		qualityAcceptanceService.updateById(qualityAcceptance);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "质量验收-通过id删除")
	@Operation(summary="质量验收-通过id删除")
	@RequiresPermissions("managesystem:quality_acceptance:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		qualityAcceptanceService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "质量验收-批量删除")
	@Operation(summary="质量验收-批量删除")
	@RequiresPermissions("managesystem:quality_acceptance:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.qualityAcceptanceService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "质量验收-通过id查询")
	@Operation(summary="质量验收-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<QualityAcceptance> queryById(@RequestParam(name="id",required=true) String id) {
		QualityAcceptance qualityAcceptance = qualityAcceptanceService.getById(id);
		if(qualityAcceptance==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(qualityAcceptance);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param qualityAcceptance
    */
    @RequiresPermissions("managesystem:quality_acceptance:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, QualityAcceptance qualityAcceptance) {
        return super.exportXls(request, qualityAcceptance, QualityAcceptance.class, "质量验收");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:quality_acceptance:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, QualityAcceptance.class);
    }

}
