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
import org.jeecg.modules.managesystem.entity.ManageArchives;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.service.IManageArchivesService;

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
 * @Description: 档案管理
 * @Author: jeecg-boot
 * @Date:   2026-01-22
 * @Version: V1.0
 */
@Tag(name="档案管理")
@RestController
@RequestMapping("/managearchives/manageArchives")
@Slf4j
public class ManageArchivesController extends JeecgController<ManageArchives, IManageArchivesService> {
	@Autowired
	private IManageArchivesService manageArchivesService;
	@Autowired
	private ITFilesService filesService;
	/**
	 * 分页列表查询
	 *
	 * @param manageArchives
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "档案管理-分页列表查询")
	@Operation(summary="档案管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ManageArchives>> queryPageList(ManageArchives manageArchives,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<ManageArchives> queryWrapper = QueryGenerator.initQueryWrapper(manageArchives, req.getParameterMap());
		Page<ManageArchives> page = new Page<ManageArchives>(pageNo, pageSize);
		IPage<ManageArchives> pageList = manageArchivesService.page(page, queryWrapper);
		if(pageList.getRecords().size()>0) {
			for(int i = 0; i < pageList.getRecords().size(); i++) {
				TFiles files = new TFiles();
				files.setPid(pageList.getRecords().get(i).getId());
				String manageType = getFilesValue(files,pageList.getRecords().get(i).getManageType());
				files.setFileType("0");
				files.setType(manageType);
				List<TFiles>filesList = filesService.getListByPid(files);
                pageList.getRecords().get(i).setFilesList(filesList);

			}
			for(int m = 0; m < pageList.getRecords().size(); m++) {
				TFiles tFiles = new TFiles();
				tFiles.setPid(pageList.getRecords().get(m).getId());
				String manageType = getFilesValue(tFiles,pageList.getRecords().get(m).getManageType());
				tFiles.setFileType("1");
				tFiles.setType(manageType);
				List<TFiles>imagesList = filesService.getListByPid(tFiles);
				pageList.getRecords().get(m).setImagesList(imagesList);
			}
		}
		return Result.OK(pageList);
	}

	 /**
	  * 公共方法，判断档案类型
	  * @param files
	  * @param manage_type
	  */
	private String getFilesValue(TFiles files, String manage_type){
		String manageType = "";
		switch(manage_type){
			case "前期档案":
				files.setType("qqda");
				break;
			case "设计档案":
				files.setType("sjda");
				break;
			case "施工档案":
				files.setType("sgda");
				break;
			case "监理档案":
				files.setType("jlda");
				break;
			case "竣工档案":
				files.setType("jgda");
				break;
		}
		manageType = files.getType();
		return manageType;
	}

	 /**
	  * 公共方法，删除文件
	  */
	private void getSomeValue(ManageArchives manageArchives){

		TFiles files = new TFiles();
		files.setPid(manageArchives.getId());
		String manageType = getFilesValue(files,manageArchives.getManageType());
		files.setType(manageType);
		QueryWrapper<TFiles> deleteQueryWrapper = new QueryWrapper<>();
		deleteQueryWrapper.eq("pid", manageArchives.getId());
		deleteQueryWrapper.eq("type", manageType);
		filesService.remove(deleteQueryWrapper);
	}
	/**
	 *   添加
	 *
	 * @param manageArchives
	 * @return
	 */
	@AutoLog(value = "档案管理-添加")
	@Operation(summary="档案管理-添加")
	@RequiresPermissions("managesystem:manage_archives:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ManageArchives manageArchives) {
		manageArchivesService.save(manageArchives);
		if(manageArchives.getFilesList() != null && !manageArchives.getFilesList().isEmpty()) {
			for(TFiles tFiles : manageArchives.getFilesList()) {
				tFiles.setFileType("0");
				String manageType = getFilesValue(tFiles,manageArchives.getManageType());
				tFiles.setType(manageType);
				tFiles.setPid(manageArchives.getId());
				tFiles.setFileName(tFiles.getFileName());
				tFiles.setFileUrl(tFiles.getFileUrl());
				tFiles.setOriginFileFame(tFiles.getFileName());
				tFiles.setFileExtension(tFiles.getFileExtension());
				tFiles.setOriginFileFame(tFiles.getFileName());
				filesService.save(tFiles);
			}
		}
		if(manageArchives.getImagesList() != null && !manageArchives.getImagesList().isEmpty()) {
			for(TFiles tFiles : manageArchives.getImagesList()) {
				tFiles.setFileType("1");
				String manageType = getFilesValue(tFiles,manageArchives.getManageType());
				tFiles.setType(manageType);
				tFiles.setPid(manageArchives.getId());  // 关联主表ID
				tFiles.setFileName(tFiles.getFileName());
				tFiles.setFileUrl(tFiles.getFileUrl());
				tFiles.setOriginFileFame(tFiles.getFileName());
				tFiles.setFileExtension(tFiles.getFileExtension());
				tFiles.setOriginFileFame(tFiles.getFileName());
				filesService.save(tFiles);
			}
		}
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param manageArchives
	 * @return
	 */
	@AutoLog(value = "档案管理-编辑")
	@Operation(summary="档案管理-编辑")
	@RequiresPermissions("managesystem:manage_archives:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ManageArchives manageArchives) {
		manageArchivesService.updateById(manageArchives);
		getSomeValue(manageArchives);
		if(manageArchives.getFilesList() != null && !manageArchives.getFilesList().isEmpty()) {
			for(TFiles tFiles : manageArchives.getFilesList()) {
				// 设置文件信息
				tFiles.setFileType("0");
				String manageType = getFilesValue(tFiles,manageArchives.getManageType());
				tFiles.setType(manageType);
				tFiles.setPid(manageArchives.getId());  // 关联主表ID
				tFiles.setFileName(tFiles.getFileName());
				tFiles.setFileUrl(tFiles.getFileUrl());
				tFiles.setOriginFileFame(tFiles.getFileName());
				tFiles.setFileExtension(tFiles.getFileExtension());
				tFiles.setOriginFileFame(tFiles.getFileName());
				filesService.save(tFiles);
			}
		}else{
			getSomeValue(manageArchives);
		}

		if(manageArchives.getImagesList() != null && !manageArchives.getImagesList().isEmpty()) {
			for(TFiles tFiles : manageArchives.getImagesList()) {
				// 设置文件信息
				tFiles.setFileType("1");
				String manageType = getFilesValue(tFiles,manageArchives.getManageType());
				tFiles.setType(manageType);
				tFiles.setPid(manageArchives.getId());  // 关联主表ID
				tFiles.setFileName(tFiles.getFileName());
				tFiles.setFileUrl(tFiles.getFileUrl());
				tFiles.setOriginFileFame(tFiles.getFileName());
				tFiles.setFileExtension(tFiles.getFileExtension());
				tFiles.setOriginFileFame(tFiles.getFileName());
				filesService.save(tFiles);
			}
		}else{
			getSomeValue(manageArchives);
		}
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "档案管理-通过id删除")
	@Operation(summary="档案管理-通过id删除")
	@RequiresPermissions("managesystem:manage_archives:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		manageArchivesService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "档案管理-批量删除")
	@Operation(summary="档案管理-批量删除")
	@RequiresPermissions("managesystem:manage_archives:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.manageArchivesService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "档案管理-通过id查询")
	@Operation(summary="档案管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ManageArchives> queryById(@RequestParam(name="id",required=true) String id) {
		ManageArchives manageArchives = manageArchivesService.getById(id);
		if(manageArchives==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(manageArchives);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param manageArchives
    */
    @RequiresPermissions("managesystem:manage_archives:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ManageArchives manageArchives) {
        return super.exportXls(request, manageArchives, ManageArchives.class, "档案管理");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:manage_archives:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ManageArchives.class);
    }

}
