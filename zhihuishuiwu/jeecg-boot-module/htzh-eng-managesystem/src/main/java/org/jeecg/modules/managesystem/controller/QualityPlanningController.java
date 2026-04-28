package org.jeecg.modules.managesystem.controller;

import java.sql.SQLException;
import java.util.*;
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
import org.jeecg.modules.managesystem.entity.QualityPlanning;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.service.IQualityPlanningService;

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
import org.springframework.dao.DataIntegrityViolationException;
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
 * @Description: 质量策划
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
@Tag(name="质量策划")
@RestController
@RequestMapping("/managesystem/qualityPlanning")
@Slf4j
public class QualityPlanningController extends JeecgController<QualityPlanning, IQualityPlanningService> {
	@Autowired
	private IQualityPlanningService qualityPlanningService;
	@Autowired
	private ITFilesService filesService;
	/**
	 * 分页列表查询
	 *
	 * @param qualityPlanning
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "质量策划-分页列表查询")
	@Operation(summary="质量策划-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<QualityPlanning>> queryPageList(QualityPlanning qualityPlanning,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<QualityPlanning> queryWrapper = QueryGenerator.initQueryWrapper(qualityPlanning, req.getParameterMap());
		Page<QualityPlanning> page = new Page<>(pageNo, pageSize);
		IPage<QualityPlanning> pageList = qualityPlanningService.queryJoin(page, queryWrapper);
		if(pageList.getRecords().size() > 0) {

			for(int i = 0; i < pageList.getRecords().size(); i++) {

				TFiles files = new TFiles();
				files.setPid(pageList.getRecords().get(i).getId());
				files.setFileType("0");
				files.setType("zlch");
                List<TFiles> filesList = filesService.getListByPid(files);
				pageList.getRecords().get(i).setFilesList(filesList);
			}
			for(int i = 0; i < pageList.getRecords().size(); i++) {

				TFiles files = new TFiles();
				files.setPid(pageList.getRecords().get(i).getId());
				files.setFileType("1");
				files.setType("zlch");
				List<TFiles> imagesList = filesService.getListByPid(files);
				pageList.getRecords().get(i).setImagesList(imagesList);
			}
		}
		IPage<QualityPlanning> queryPageList = pageList;
		return Result.OK(queryPageList);
	}
	
	/**
	 *   添加
	 *
	 * @param qualityPlanning
	 * @return
	 */
	@AutoLog(value = "质量策划-添加")
	@Operation(summary="质量策划-添加")
	@RequiresPermissions("managesystem:quality_planning:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody QualityPlanning qualityPlanning) {
		try {
			qualityPlanningService.save(qualityPlanning);

			if(qualityPlanning.getFilesList() != null && !qualityPlanning.getFilesList().isEmpty()){
				for(TFiles ffile : qualityPlanning.getFilesList()){
					// 设置文件信息
					ffile.setFileType("0");
					ffile.setType("zlch");
					ffile.setPid(qualityPlanning.getId());  // 关联主表ID
					ffile.setFileName(ffile.getFileName());
					ffile.setFileUrl(ffile.getFileUrl());
					ffile.setOriginFileFame(ffile.getFileName());
					ffile.setFileExtension(ffile.getFileExtension());
					filesService.save(ffile);
				}
			}
			if(qualityPlanning.getImagesList() != null && !qualityPlanning.getImagesList().isEmpty()){
				for(TFiles tfile : qualityPlanning.getImagesList()){
					// 设置图片信息
					tfile.setFileType("1");
					tfile.setType("zlch");
					tfile.setPid(qualityPlanning.getId());  // 关联主表ID
					tfile.setFileName(tfile.getFileName());
					tfile.setFileUrl(tfile.getFileUrl());
					tfile.setOriginFileFame(tfile.getFileName());
					tfile.setFileExtension(tfile.getFileExtension());
					filesService.save(tfile);
				}
			}
			return Result.OK("添加成功！");

		} catch (Exception e) {
			// 记录异常日志
			log.error("新增质量策划失败，错误信息：", e);
			// 可以根据异常类型返回更具体的错误信息
			if (e instanceof DataIntegrityViolationException) {
				return Result.error("保存失败，数据完整性约束冲突，请检查必填字段！");
			} else if (e instanceof SQLException) {
				return Result.error("保存失败，数据库操作异常！");
			} else if (e instanceof NullPointerException) {
				return Result.error("保存失败，存在空指针异常，请检查数据完整性！");
			} else {
				return Result.error("添加失败：" + e.getMessage());
			}
		}
	}
	
	/**
	 *  编辑
	 *
	 * @param qualityPlanning
	 * @return
	 */
	@AutoLog(value = "质量策划-编辑")
	@Operation(summary="质量策划-编辑")
	@RequiresPermissions("managesystem:quality_planning:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody QualityPlanning qualityPlanning) {
		try{
			qualityPlanningService.updateById(qualityPlanning);
			getsomevalue(qualityPlanning);
            if(qualityPlanning.getFilesList() != null && !qualityPlanning.getFilesList().isEmpty()){
				for(TFiles ffile : qualityPlanning.getFilesList()){
					ffile.setFileType("0");
					ffile.setType("zlch");
					ffile.setPid(qualityPlanning.getId());
					ffile.setFileName(ffile.getFileName());
					ffile.setFileUrl(ffile.getFileUrl());
					ffile.setOriginFileFame(ffile.getFileName());
					ffile.setFileExtension(ffile.getFileExtension());
					filesService.save(ffile);
				}
			}else{
				getsomevalue(qualityPlanning);
			}
			if(qualityPlanning.getImagesList() != null && !qualityPlanning.getImagesList().isEmpty()){
				for(TFiles tfile : qualityPlanning.getImagesList()){
					tfile.setFileType("1");
					tfile.setType("zlch");
					tfile.setPid(qualityPlanning.getId());
					tfile.setFileName(tfile.getFileName());
					tfile.setFileUrl(tfile.getFileUrl());
					tfile.setOriginFileFame(tfile.getFileName());
					tfile.setFileExtension(tfile.getFileExtension());
					filesService.save(tfile);
				}
			}else{
				getsomevalue(qualityPlanning);
			}
			return Result.OK("编辑成功!");
		}catch (Exception e){
             log.error("编辑质量策划失败，错误信息：", e);
			// 可以根据异常类型返回更具体的错误信息
			if (e instanceof DataIntegrityViolationException) {
				return Result.error("保存失败，数据完整性约束冲突，请检查必填字段！");
			} else if (e instanceof SQLException) {
				return Result.error("保存失败，数据库操作异常！");
			} else if (e instanceof NullPointerException) {
				return Result.error("保存失败，存在空指针异常，请检查数据完整性！");
			} else {
				return Result.error("添加失败：" + e.getMessage());
			}
		}

	}
	public void getsomevalue(QualityPlanning qualityPlanning){
		String pid = qualityPlanning.getId();
		String type = "zlch";
		QueryWrapper<TFiles> deleteQueryWrapper = new QueryWrapper<>();
		deleteQueryWrapper.eq("pid", pid);
		deleteQueryWrapper.eq("type", type);
		filesService.remove(deleteQueryWrapper);
	}
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "质量策划-通过id删除")
	@Operation(summary="质量策划-通过id删除")
	@RequiresPermissions("managesystem:quality_planning:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		qualityPlanningService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "质量策划-批量删除")
	@Operation(summary="质量策划-批量删除")
	@RequiresPermissions("managesystem:quality_planning:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.qualityPlanningService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "质量策划-通过id查询")
	@Operation(summary="质量策划-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<QualityPlanning> queryById(@RequestParam(name="id",required=true) String id) {
		QualityPlanning qualityPlanning = qualityPlanningService.getById(id);
		if(qualityPlanning==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(qualityPlanning);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param qualityPlanning
    */
    @RequiresPermissions("managesystem:quality_planning:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, QualityPlanning qualityPlanning) {
        return super.exportXls(request, qualityPlanning, QualityPlanning.class, "质量策划");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:quality_planning:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, QualityPlanning.class);
    }

}
