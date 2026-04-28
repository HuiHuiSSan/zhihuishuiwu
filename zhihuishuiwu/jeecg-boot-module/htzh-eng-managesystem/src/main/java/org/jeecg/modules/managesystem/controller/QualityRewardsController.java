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
import org.jeecg.modules.managesystem.entity.QualityRewards;
import org.jeecg.modules.managesystem.service.IQualityRewardsService;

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
 * @Description: 质量奖惩
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
@Tag(name="质量奖惩")
@RestController
@RequestMapping("/managesystem/qualityRewards")
@Slf4j
public class QualityRewardsController extends JeecgController<QualityRewards, IQualityRewardsService> {
	@Autowired
	private IQualityRewardsService qualityRewardsService;
	
	/**
	 * 分页列表查询
	 *
	 * @param qualityRewards
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "质量奖惩-分页列表查询")
	@Operation(summary="质量奖惩-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<QualityRewards>> queryPageList(QualityRewards qualityRewards,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<QualityRewards> queryWrapper = QueryGenerator.initQueryWrapper(qualityRewards, req.getParameterMap());
		Page<QualityRewards> page = new Page<QualityRewards>(pageNo, pageSize);
		//IPage<QualityRewards> pageList = qualityRewardsService.page(page, queryWrapper);
		return Result.OK(qualityRewardsService.queryJoin(page, queryWrapper));
	}
	
	/**
	 *   添加
	 *
	 * @param qualityRewards
	 * @return
	 */
	@AutoLog(value = "质量奖惩-添加")
	@Operation(summary="质量奖惩-添加")
	@RequiresPermissions("managesystem:quality_rewards:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody QualityRewards qualityRewards) {
		qualityRewardsService.save(qualityRewards);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param qualityRewards
	 * @return
	 */
	@AutoLog(value = "质量奖惩-编辑")
	@Operation(summary="质量奖惩-编辑")
	@RequiresPermissions("managesystem:quality_rewards:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody QualityRewards qualityRewards) {
		qualityRewardsService.updateById(qualityRewards);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "质量奖惩-通过id删除")
	@Operation(summary="质量奖惩-通过id删除")
	@RequiresPermissions("managesystem:quality_rewards:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		qualityRewardsService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "质量奖惩-批量删除")
	@Operation(summary="质量奖惩-批量删除")
	@RequiresPermissions("managesystem:quality_rewards:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.qualityRewardsService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "质量奖惩-通过id查询")
	@Operation(summary="质量奖惩-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<QualityRewards> queryById(@RequestParam(name="id",required=true) String id) {
		QualityRewards qualityRewards = qualityRewardsService.getById(id);
		if(qualityRewards==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(qualityRewards);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param qualityRewards
    */
    @RequiresPermissions("managesystem:quality_rewards:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, QualityRewards qualityRewards) {
        return super.exportXls(request, qualityRewards, QualityRewards.class, "质量奖惩");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:quality_rewards:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, QualityRewards.class);
    }

}
