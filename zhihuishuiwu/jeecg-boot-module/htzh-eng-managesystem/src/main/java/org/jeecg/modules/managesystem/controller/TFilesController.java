package org.jeecg.modules.managesystem.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.managesystem.entity.MultiFileUploadDTO;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.service.ITFilesService;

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
 * @Description: 工程档案
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
@Tag(name="工程档案")
@RestController
@RequestMapping("/managesystem/tFiles")
@Slf4j
public class TFilesController extends JeecgController<TFiles, ITFilesService> {
	@Autowired
	private ITFilesService tFilesService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tFiles
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "工程档案-分页列表查询")
	@Operation(summary="工程档案-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<TFiles>> queryPageList(TFiles tFiles,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<TFiles> queryWrapper = QueryGenerator.initQueryWrapper(tFiles, req.getParameterMap());
		Page<TFiles> page = new Page<TFiles>(pageNo, pageSize);
		IPage<TFiles> pageList = tFilesService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 /**
	  * 分页列表查询
	  *
	  * @param projectCode
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "工程档案-分页列表查询")
	 @Operation(summary="工程档案-分页列表查询第二种")
	 @GetMapping(value = "/queryListOfProgress")
	 public Result<IPage<TFiles>> queryListOfProgress(String projectCode,
												@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
												@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
												HttpServletRequest req) {
		 TFiles tFiles = new TFiles();
		 tFiles.setProjectCode(projectCode);
		 QueryWrapper<TFiles> queryWrapper = QueryGenerator.initQueryWrapper(tFiles, req.getParameterMap());
		 Page<TFiles> page = new Page<TFiles>(pageNo, pageSize);
		 //IPage<TFiles> pageList = tFilesService.page(page, queryWrapper);
		 IPage<TFiles> pageList = tFilesService.queryJoin(page, queryWrapper,projectCode);
		 return Result.OK(pageList);
	 }
	/**
	 *   添加
	 *
	 * @param requestMap
	 * @return
	 */
	@AutoLog(value = "工程档案-添加")
	@Operation(summary="工程档案-添加")
	@RequiresPermissions("managesystem:t_files:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody Map<String,Object> requestMap) {
//		tFilesService.save(tFiles);
//		return Result.OK("添加成功！");
		try {
			//
			String pid = (String) requestMap.get("pid");
			String filesList = (String) requestMap.get("filesList");
			String type = (String) requestMap.get("type");

			//获取文件列表数组
			List<Map<String, Object>> tFilesList = (List<Map<String, Object>>) requestMap.get("tFilesList");
			if (tFilesList == null || tFilesList.isEmpty()) {
				return Result.error("文件列表不能为空");
			}
			//处理每个文件
			List<TFiles> filesToSave = new ArrayList<>();
			for (Map<String, Object> fileItem : tFilesList) {
				TFiles file = new TFiles();

				// 设置公共属性
				file.setPid(pid);
				file.setFilesList(filesList);
				file.setType(type);

				// 设置文件特有属性
				file.setFileName((String) fileItem.get("fileName"));
				file.setFileExtension((String) fileItem.get("fileExtension"));
				file.setFileUrl(normalizeFilePath((String) fileItem.get("fileUrl")));
				file.setOriginFileFame((String) fileItem.get("originFileName"));
				file.setFileType((String) fileItem.get("fileType"));

				// 设置默认值
				file.setCreateTime(LocalDate.now());
				file.setUpdateTime(LocalDate.now());
				file.setDelFlag("0");

				// 文件名唯一性校验
				LambdaQueryWrapper<TFiles> queryWrapper = new LambdaQueryWrapper<>();
				queryWrapper.eq(TFiles::getOriginFileFame, file.getOriginFileFame());
				if (tFilesService.count(queryWrapper) > 0) {
					return Result.error("文件已存在: " + file.getOriginFileFame());
				}
				filesToSave.add(file);
			}
			// 4. 批量保存
			boolean saveSuccess = tFilesService.saveBatch(filesToSave);

			if (saveSuccess) {
				// 记录操作日志
				log.info("成功添加 {} 个工程档案, 关联主ID: {}", filesToSave.size(), pid);
				return Result.OK("添加成功！");
			}
			return Result.error("添加失败，请稍后重试");

		} catch (Exception e) {
			log.error("添加工程档案异常: {}", e.getMessage(), e);
			return Result.error("添加失败: " + e.getMessage());
		}
	}
	 private String normalizeFilePath(String path) {
		 if (path == null) return null;

		 // 替换反斜杠为正斜杠
		 path = path.replace("\\", "/");

		 // 移除多余斜杠
		 path = path.replaceAll("/+", "/");

		 // 确保不以斜杠开头（相对路径）
		 if (path.startsWith("/")) {
			 path = path.substring(1);
		 }

		 return path;
	 }
	/**
	 *  编辑
	 *
	 * @param tFiles
	 * @return
	 */
	@AutoLog(value = "工程档案-编辑")
	@Operation(summary="工程档案-编辑")
	@RequiresPermissions("managesystem:t_files:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody TFiles tFiles) {
		tFilesService.updateById(tFiles);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工程档案-通过id删除")
	@Operation(summary="工程档案-通过id删除")
	@RequiresPermissions("managesystem:t_files:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		tFilesService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工程档案-批量删除")
	@Operation(summary="工程档案-批量删除")
	@RequiresPermissions("managesystem:t_files:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tFilesService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "工程档案-通过id查询")
	@Operation(summary="工程档案-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<TFiles> queryById(@RequestParam(name="id",required=true) String id) {
		TFiles tFiles = tFilesService.getById(id);
		if(tFiles==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(tFiles);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tFiles
    */
    @RequiresPermissions("managesystem:t_files:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TFiles tFiles) {
        return super.exportXls(request, tFiles, TFiles.class, "工程档案");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("managesystem:t_files:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TFiles.class);
    }

}
