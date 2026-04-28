package org.jeecg.modules.manage.pipelinepath.controller;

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
import org.jeecg.modules.manage.pipelinepath.entity.PipeLinePath;
import org.jeecg.modules.manage.pipelinepath.service.IPipeLinePathService;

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
 * @Description: pipe_line_path
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
@Tag(name="pipe_line_path")
@RestController
@RequestMapping("/pipelinepath/pipeLinePath")
@Slf4j
public class PipeLinePathController extends JeecgController<PipeLinePath, IPipeLinePathService> {
	@Autowired
	private IPipeLinePathService pipeLinePathService;
	
	/**
	 * 分页列表查询
	 *
	 * @param pipeLinePath
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "pipe_line_path-分页列表查询")
	@Operation(summary="pipe_line_path-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<PipeLinePath>> queryPageList(PipeLinePath pipeLinePath,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<PipeLinePath> queryWrapper = QueryGenerator.initQueryWrapper(pipeLinePath, req.getParameterMap());
		Page<PipeLinePath> page = new Page<PipeLinePath>(pageNo, pageSize);
		IPage<PipeLinePath> pageList = pipeLinePathService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param pipeLinePath
	 * @return
	 */
	@AutoLog(value = "pipe_line_path-添加")
	@Operation(summary="pipe_line_path-添加")
	@RequiresPermissions("pipelinepath:pipe_line_path:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody PipeLinePath pipeLinePath) {
		pipeLinePathService.save(pipeLinePath);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param pipeLinePath
	 * @return
	 */
	@AutoLog(value = "pipe_line_path-编辑")
	@Operation(summary="pipe_line_path-编辑")
	@RequiresPermissions("pipelinepath:pipe_line_path:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody PipeLinePath pipeLinePath) {
		pipeLinePathService.updateById(pipeLinePath);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "pipe_line_path-通过id删除")
	@Operation(summary="pipe_line_path-通过id删除")
	@RequiresPermissions("pipelinepath:pipe_line_path:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		pipeLinePathService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "pipe_line_path-批量删除")
	@Operation(summary="pipe_line_path-批量删除")
	@RequiresPermissions("pipelinepath:pipe_line_path:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.pipeLinePathService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "pipe_line_path-通过id查询")
	@Operation(summary="pipe_line_path-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<PipeLinePath> queryById(@RequestParam(name="id",required=true) String id) {
		PipeLinePath pipeLinePath = pipeLinePathService.getById(id);
		if(pipeLinePath==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(pipeLinePath);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param pipeLinePath
    */
    @RequiresPermissions("pipelinepath:pipe_line_path:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PipeLinePath pipeLinePath) {
        return super.exportXls(request, pipeLinePath, PipeLinePath.class, "pipe_line_path");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("pipelinepath:pipe_line_path:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, PipeLinePath.class);
    }

}
