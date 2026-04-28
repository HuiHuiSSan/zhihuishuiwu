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
import org.jeecg.modules.managesystem.entity.ConstructionLog;
import org.jeecg.modules.managesystem.entity.ProgressManagement;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.mapper.TFilesMapper;
import org.jeecg.modules.managesystem.service.IConstructionLogService;
import org.jeecg.modules.managesystem.service.IProgressManagementService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.managesystem.service.ITFilesService;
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
 * @Description: 进度管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Tag(name="进度管理")
@RestController
@RequestMapping("/managesystem/progressManagement")
@Slf4j
public class ProgressManagementController extends JeecgController<ProgressManagement, IProgressManagementService> {
	@Autowired
	private IProgressManagementService progressManagementService;
    private TFilesMapper tFilesMapper;

	private ITFilesService tFilesService;
	/**
	 * 分页列表查询
	 *
	 * @param progressManagement
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "进度管理-分页列表查询")
	@Operation(summary="进度管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ProgressManagement>> queryPageList(ProgressManagement progressManagement,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<ProgressManagement> queryWrapper = QueryGenerator.initQueryWrapper(progressManagement, req.getParameterMap());
		Page<ProgressManagement> page = new Page<ProgressManagement>(pageNo, pageSize);
		//IPage<ProgressManagement> pageList = progressManagementService.page(page, queryWrapper);
		return Result.OK(progressManagementService.queryJoin(page, queryWrapper));
	}
	
	/**
	 *   添加
	 *
	 * @param progressManagement
	 * @return
	 */
	@AutoLog(value = "进度管理-添加")
	@Operation(summary="进度管理-添加")
	@RequiresPermissions("managesystem:progress_management:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ProgressManagement progressManagement) {
//		if(progressManagement.getTFilesList() != null && !progressManagement.getTFilesList().isEmpty()) {
//
//			for(TFiles tFiles:progressManagement.getTFilesList()){
//				tFiles.setType("jdgl");
//				tFiles.setPid(progressManagement.getId());
//				tFiles.setFileName(progressManagement.getTFilesList().get(0).getFileName());
//				tFiles.setFileUrl(progressManagement.getTFilesList().get(0).getFileUrl());
//				tFiles.setFileExtension(progressManagement.getTFilesList().get(0).getFileExtension());
//				tFiles.setFileType("0");
//				tFiles.setOriginFileFame(progressManagement.getTFilesList().get(0).getOriginFileFame());
//				tFilesService.save(tFiles);
//			}
//		}
		progressManagementService.save(progressManagement);
		return Result.OK("添加成功！");
	}
	/**
	 *  编辑
	 *
	 * @param progressManagement
	 * @return
	 */
	@AutoLog(value = "进度管理-编辑")
	@Operation(summary="进度管理-编辑")
	@RequiresPermissions("managesystem:progress_management:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ProgressManagement progressManagement) {
//		if(progressManagement.getTFilesList() != null && !progressManagement.getTFilesList().isEmpty()) {
//			tFilesMapper.deleteTFilesByPid("jdgl", progressManagement.getId());
//		}
//		if(progressManagement.getTFilesList() != null && !progressManagement.getTFilesList().isEmpty()){
//			for(TFiles tFile:progressManagement.getTFilesList()){
//
//				tFile.setType("jdgl");
//				tFile.setPid(progressManagement.getId());
//				tFile.setFileName(progressManagement.getTFilesList().get(0).getFileName());
//				tFile.setFileUrl(progressManagement.getTFilesList().get(0).getFileUrl());
//				tFile.setFileExtension(progressManagement.getTFilesList().get(0).getFileExtension());
//				tFile.setFileType("0");
//				tFile.setOriginFileFame(progressManagement.getTFilesList().get(0).getOriginFileFame());
//				tFilesService.save(tFile);
//			}
//		}
		progressManagementService.updateById(progressManagement);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "进度管理-通过id删除")
	@Operation(summary="进度管理-通过id删除")
	@RequiresPermissions("managesystem:progress_management:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		progressManagementService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "进度管理-批量删除")
	@Operation(summary="进度管理-批量删除")
	@RequiresPermissions("managesystem:progress_management:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.progressManagementService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "进度管理-通过id查询")
	@Operation(summary="进度管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ProgressManagement> queryById(@RequestParam(name="id",required=true) String id) {
		ProgressManagement progressManagement = progressManagementService.getById(id);
		if(progressManagement==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(progressManagement);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param progressManagement
    */
    @RequiresPermissions("managesystem:progress_management:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ProgressManagement progressManagement) {
        return super.exportXls(request, progressManagement, ProgressManagement.class, "进度管理");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:progress_management:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ProgressManagement.class);
    }

}
