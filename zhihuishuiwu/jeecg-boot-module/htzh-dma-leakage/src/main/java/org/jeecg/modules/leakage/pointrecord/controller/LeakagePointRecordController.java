package org.jeecg.modules.leakage.pointrecord.controller;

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
import org.jeecg.modules.leakage.pointrecord.entity.LeakagePointRecord;
import org.jeecg.modules.leakage.pointrecord.service.ILeakagePointRecordService;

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
 * @Description: leakage_point_record
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Tag(name="leakage_point_record")
@RestController
@RequestMapping("/pointrecord/leakagePointRecord")
@Slf4j
public class LeakagePointRecordController extends JeecgController<LeakagePointRecord, ILeakagePointRecordService> {
	@Autowired
	private ILeakagePointRecordService leakagePointRecordService;
	
	/**
	 * 分页列表查询
	 *
	 * @param leakagePointRecord
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "leakage_point_record-分页列表查询")
	@Operation(summary="leakage_point_record-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<LeakagePointRecord>> queryPageList(LeakagePointRecord leakagePointRecord,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<LeakagePointRecord> queryWrapper = QueryGenerator.initQueryWrapper(leakagePointRecord, req.getParameterMap());
		Page<LeakagePointRecord> page = new Page<LeakagePointRecord>(pageNo, pageSize);
		IPage<LeakagePointRecord> pageList = leakagePointRecordService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param leakagePointRecord
	 * @return
	 */
	@AutoLog(value = "leakage_point_record-添加")
	@Operation(summary="leakage_point_record-添加")
	@RequiresPermissions("pointrecord:leakage_point_record:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody LeakagePointRecord leakagePointRecord) {
		leakagePointRecordService.save(leakagePointRecord);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param leakagePointRecord
	 * @return
	 */
	@AutoLog(value = "leakage_point_record-编辑")
	@Operation(summary="leakage_point_record-编辑")
	@RequiresPermissions("pointrecord:leakage_point_record:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody LeakagePointRecord leakagePointRecord) {
		leakagePointRecordService.updateById(leakagePointRecord);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "leakage_point_record-通过id删除")
	@Operation(summary="leakage_point_record-通过id删除")
	@RequiresPermissions("pointrecord:leakage_point_record:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		leakagePointRecordService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "leakage_point_record-批量删除")
	@Operation(summary="leakage_point_record-批量删除")
	@RequiresPermissions("pointrecord:leakage_point_record:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.leakagePointRecordService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "leakage_point_record-通过id查询")
	@Operation(summary="leakage_point_record-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<LeakagePointRecord> queryById(@RequestParam(name="id",required=true) String id) {
		LeakagePointRecord leakagePointRecord = leakagePointRecordService.getById(id);
		if(leakagePointRecord==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(leakagePointRecord);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param leakagePointRecord
    */
    @RequiresPermissions("pointrecord:leakage_point_record:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LeakagePointRecord leakagePointRecord) {
        return super.exportXls(request, leakagePointRecord, LeakagePointRecord.class, "leakage_point_record");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("pointrecord:leakage_point_record:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LeakagePointRecord.class);
    }

}
