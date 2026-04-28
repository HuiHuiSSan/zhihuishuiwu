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
import org.jeecg.modules.managesystem.entity.QualityAccident;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.service.IQualityAccidentService;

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
 * @Description: 质量事故
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
@Tag(name="质量事故")
@RestController
@RequestMapping("/managesystem/qualityAccident")
@Slf4j
public class QualityAccidentController extends JeecgController<QualityAccident, IQualityAccidentService> {
	@Autowired
	private IQualityAccidentService qualityAccidentService;
	@Autowired
	private ITFilesService filesService;
	/**
	 * 分页列表查询
	 *
	 * @param qualityAccident
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "质量事故-分页列表查询")
	@Operation(summary="质量事故-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<QualityAccident>> queryPageList(QualityAccident qualityAccident,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<QualityAccident> queryWrapper = QueryGenerator.initQueryWrapper(qualityAccident, req.getParameterMap());
		Page<QualityAccident> page = new Page<QualityAccident>(pageNo, pageSize);
		//IPage<QualityAccident> pageList = qualityAccidentService.page(page, queryWrapper);
		IPage<QualityAccident> pageList = qualityAccidentService.queryJoin(page, queryWrapper);
		if(pageList.getRecords().size()>0){
			for(int i = 0; i < pageList.getRecords().size(); i++){
				TFiles tFiles = new TFiles();
				tFiles.setPid(pageList.getRecords().get(i).getId());
				tFiles.setType("zlsg");
				tFiles.setFileType("0");
				List<TFiles> filesList = filesService.getListByPid(tFiles);
				pageList.getRecords().get(i).setFilesList(filesList);
			}
			for(int i = 0; i < pageList.getRecords().size(); i++){
				TFiles tFiles = new TFiles();
				tFiles.setPid(pageList.getRecords().get(i).getId());
				tFiles.setType("zlsg");
				tFiles.setFileType("1");
				List<TFiles> imagesList = filesService.getListByPid(tFiles);
				pageList.getRecords().get(i).setImagesList(imagesList);
			}
		}
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param qualityAccident
	 * @return
	 */
	@AutoLog(value = "质量事故-添加")
	@Operation(summary="质量事故-添加")
	@RequiresPermissions("managesystem:quality_accident:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody QualityAccident qualityAccident) {
		try{
			qualityAccidentService.save(qualityAccident);
			if(qualityAccident.getFilesList() != null && !qualityAccident.getFilesList().isEmpty()){
				for(TFiles tFiles : qualityAccident.getFilesList()){
					tFiles.setPid(qualityAccident.getId());
					tFiles.setType("zlsg");
					tFiles.setFileType("0");
					tFiles.setFileName(tFiles.getFileName());
					tFiles.setFileUrl(tFiles.getFileUrl());
					tFiles.setOriginFileFame(tFiles.getFileName());
					tFiles.setFileExtension(tFiles.getFileExtension());
					filesService.save(tFiles);
				}
			}
			if(qualityAccident.getImagesList() != null && !qualityAccident.getImagesList().isEmpty()){
				for(TFiles tFiles : qualityAccident.getImagesList()){
					tFiles.setPid(qualityAccident.getId());
					tFiles.setType("zlsg");
					tFiles.setFileType("1");
					tFiles.setFileName(tFiles.getFileName());
					tFiles.setFileUrl(tFiles.getFileUrl());
					tFiles.setOriginFileFame(tFiles.getFileName());
					tFiles.setFileExtension(tFiles.getFileExtension());
					filesService.save(tFiles);
				}
			}
			return Result.OK("添加成功！");
		}catch(Exception e){
			e.printStackTrace();
			return Result.error(e.getMessage());
		}
	}
	
	/**
	 *  编辑
	 *
	 * @param qualityAccident
	 * @return
	 */
	@AutoLog(value = "质量事故-编辑")
	@Operation(summary="质量事故-编辑")
	@RequiresPermissions("managesystem:quality_accident:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody QualityAccident qualityAccident) {
		try{
			qualityAccidentService.updateById(qualityAccident);
			getsomevalue(qualityAccident);
			if(qualityAccident.getFilesList() != null && !qualityAccident.getFilesList().isEmpty()){

				for(TFiles tFiles : qualityAccident.getFilesList()){
					tFiles.setPid(qualityAccident.getId());
					tFiles.setType("zlsg");
					tFiles.setFileType("0");
					tFiles.setFileName(tFiles.getFileName());
					tFiles.setFileUrl(tFiles.getFileUrl());
					tFiles.setOriginFileFame(tFiles.getFileName());
					tFiles.setFileExtension(tFiles.getFileExtension());
					filesService.save(tFiles);

				}
			}else{
				getsomevalue(qualityAccident);
			}if(qualityAccident.getImagesList() != null && !qualityAccident.getImagesList().isEmpty()){
				for(TFiles tFiles : qualityAccident.getImagesList()){
					tFiles.setPid(qualityAccident.getId());
					tFiles.setType("zlsg");
					tFiles.setFileType("1");
					tFiles.setFileName(tFiles.getFileName());
					tFiles.setFileUrl(tFiles.getFileUrl());
					tFiles.setOriginFileFame(tFiles.getFileName());
					tFiles.setFileExtension(tFiles.getFileExtension());
					filesService.save(tFiles);
				}
			}else{
				getsomevalue(qualityAccident);
			}
			return Result.OK("编辑成功!");
		}catch (Exception e){
			e.printStackTrace();
			return Result.error("添加失败：" + e.getMessage());
		}
	}
	public void getsomevalue(QualityAccident qualityAccident ){
		String pid = qualityAccident.getId();
        String type = "zlsg";
		QueryWrapper<TFiles> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("pid", pid);
		queryWrapper.eq("type", type);
		filesService.remove(queryWrapper);
	}
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "质量事故-通过id删除")
	@Operation(summary="质量事故-通过id删除")
	@RequiresPermissions("managesystem:quality_accident:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		qualityAccidentService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "质量事故-批量删除")
	@Operation(summary="质量事故-批量删除")
	@RequiresPermissions("managesystem:quality_accident:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.qualityAccidentService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "质量事故-通过id查询")
	@Operation(summary="质量事故-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<QualityAccident> queryById(@RequestParam(name="id",required=true) String id) {
		QualityAccident qualityAccident = qualityAccidentService.getById(id);
		if(qualityAccident==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(qualityAccident);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param qualityAccident
    */
    @RequiresPermissions("managesystem:quality_accident:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, QualityAccident qualityAccident) {
        return super.exportXls(request, qualityAccident, QualityAccident.class, "质量事故");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:quality_accident:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, QualityAccident.class);
    }

}
