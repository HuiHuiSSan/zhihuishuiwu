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
import org.jeecg.modules.managesystem.entity.BiddingManagement;
import org.jeecg.modules.managesystem.entity.EngProjectLedger;
import org.jeecg.modules.managesystem.entity.ProgressManagement;
import org.jeecg.modules.managesystem.service.IBiddingManagementService;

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
 * @Description: 工程招投标管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Tag(name="工程招投标管理")
@RestController
@RequestMapping("/managesystem/biddingManagement")
@Slf4j
public class BiddingManagementController extends JeecgController<BiddingManagement, IBiddingManagementService> {
	@Autowired
	private IBiddingManagementService biddingManagementService;
	
	/**
	 * 分页列表查询
	 *
	 * @param biddingManagement
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "工程招投标管理-分页列表查询")
	@Operation(summary="工程招投标管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<BiddingManagement>> queryPageList(BiddingManagement biddingManagement,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<BiddingManagement> queryWrapper = QueryGenerator.initQueryWrapper(biddingManagement, req.getParameterMap());
		Page<BiddingManagement> page = new Page<BiddingManagement>(pageNo, pageSize);
		//IPage<BiddingManagement> pageList = biddingManagementService.page(page, queryWrapper);
		return Result.OK(biddingManagementService.queryJoin(page, queryWrapper));
	}
	
	/**
	 *   添加
	 *
	 * @param biddingManagement
	 * @return
	 */
	@AutoLog(value = "工程招投标管理-添加")
	@Operation(summary="工程招投标管理-添加")
	@RequiresPermissions("managesystem:bidding_management:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody BiddingManagement biddingManagement) {
//		EngProjectLedger engProjectLedger = new EngProjectLedger();
//		biddingManagement.setProjectCode(engProjectLedger.getPlannedProjectNum());
		biddingManagementService.save(biddingManagement);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param biddingManagement
	 * @return
	 */
	@AutoLog(value = "工程招投标管理-编辑")
	@Operation(summary="工程招投标管理-编辑")
	@RequiresPermissions("managesystem:bidding_management:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody BiddingManagement biddingManagement) {
		biddingManagementService.updateById(biddingManagement);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工程招投标管理-通过id删除")
	@Operation(summary="工程招投标管理-通过id删除")
	@RequiresPermissions("managesystem:bidding_management:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		biddingManagementService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工程招投标管理-批量删除")
	@Operation(summary="工程招投标管理-批量删除")
	@RequiresPermissions("managesystem:bidding_management:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.biddingManagementService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "工程招投标管理-通过id查询")
	@Operation(summary="工程招投标管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<BiddingManagement> queryById(@RequestParam(name="id",required=true) String id) {
		BiddingManagement biddingManagement = biddingManagementService.getById(id);
		if(biddingManagement==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(biddingManagement);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param biddingManagement
    */
    @RequiresPermissions("managesystem:bidding_management:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BiddingManagement biddingManagement) {
        return super.exportXls(request, biddingManagement, BiddingManagement.class, "工程招投标管理");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:bidding_management:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, BiddingManagement.class);
    }

}
