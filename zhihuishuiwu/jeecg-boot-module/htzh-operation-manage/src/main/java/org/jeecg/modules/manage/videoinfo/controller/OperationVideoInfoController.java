package org.jeecg.modules.manage.videoinfo.controller;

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
import org.jeecg.modules.manage.videoinfo.entity.OperationVideoInfo;
import org.jeecg.modules.manage.videoinfo.service.IOperationVideoInfoService;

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
 * @Description: operation_video_info
 * @Author: jeecg-boot
 * @Date:   2025-07-03
 * @Version: V1.0
 */
@Tag(name="operation_video_info")
@RestController
@RequestMapping("/videoinfo/operationVideoInfo")
@Slf4j
public class OperationVideoInfoController extends JeecgController<OperationVideoInfo, IOperationVideoInfoService> {
	@Autowired
	private IOperationVideoInfoService operationVideoInfoService;
	
	/**
	 * 分页列表查询
	 *
	 * @param operationVideoInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "operation_video_info-分页列表查询")
	@Operation(summary="operation_video_info-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<OperationVideoInfo>> queryPageList(OperationVideoInfo operationVideoInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<OperationVideoInfo> queryWrapper = QueryGenerator.initQueryWrapper(operationVideoInfo, req.getParameterMap());
		Page<OperationVideoInfo> page = new Page<OperationVideoInfo>(pageNo, pageSize);
		IPage<OperationVideoInfo> pageList = operationVideoInfoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param operationVideoInfo
	 * @return
	 */
	@AutoLog(value = "operation_video_info-添加")
	@Operation(summary="operation_video_info-添加")
	@RequiresPermissions("videoinfo:operation_video_info:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody OperationVideoInfo operationVideoInfo) {
		operationVideoInfoService.save(operationVideoInfo);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param operationVideoInfo
	 * @return
	 */
	@AutoLog(value = "operation_video_info-编辑")
	@Operation(summary="operation_video_info-编辑")
	@RequiresPermissions("videoinfo:operation_video_info:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody OperationVideoInfo operationVideoInfo) {
		operationVideoInfoService.updateById(operationVideoInfo);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "operation_video_info-通过id删除")
	@Operation(summary="operation_video_info-通过id删除")
	@RequiresPermissions("videoinfo:operation_video_info:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		operationVideoInfoService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "operation_video_info-批量删除")
	@Operation(summary="operation_video_info-批量删除")
	@RequiresPermissions("videoinfo:operation_video_info:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.operationVideoInfoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "operation_video_info-通过id查询")
	@Operation(summary="operation_video_info-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<OperationVideoInfo> queryById(@RequestParam(name="id",required=true) String id) {
		OperationVideoInfo operationVideoInfo = operationVideoInfoService.getById(id);
		if(operationVideoInfo==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(operationVideoInfo);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param operationVideoInfo
    */
    @RequiresPermissions("videoinfo:operation_video_info:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OperationVideoInfo operationVideoInfo) {
        return super.exportXls(request, operationVideoInfo, OperationVideoInfo.class, "operation_video_info");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("videoinfo:operation_video_info:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, OperationVideoInfo.class);
    }

}
