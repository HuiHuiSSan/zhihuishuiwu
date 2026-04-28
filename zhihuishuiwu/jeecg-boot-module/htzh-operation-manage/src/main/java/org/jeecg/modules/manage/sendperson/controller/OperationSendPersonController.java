package org.jeecg.modules.manage.sendperson.controller;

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
import org.jeecg.modules.manage.sendperson.entity.OperationSendPerson;
import org.jeecg.modules.manage.sendperson.service.IOperationSendPersonService;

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
 * @Description: operation_send_person
 * @Author: jeecg-boot
 * @Date:   2025-07-07
 * @Version: V1.0
 */
@Tag(name="operation_send_person")
@RestController
@RequestMapping("/sendperson/operationSendPerson")
@Slf4j
public class OperationSendPersonController extends JeecgController<OperationSendPerson, IOperationSendPersonService> {
	@Autowired
	private IOperationSendPersonService operationSendPersonService;
	
	/**
	 * 分页列表查询
	 *
	 * @param operationSendPerson
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "operation_send_person-分页列表查询")
	@Operation(summary="operation_send_person-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<OperationSendPerson>> queryPageList(OperationSendPerson operationSendPerson,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<OperationSendPerson> queryWrapper = QueryGenerator.initQueryWrapper(operationSendPerson, req.getParameterMap());
		Page<OperationSendPerson> page = new Page<OperationSendPerson>(pageNo, pageSize);
		IPage<OperationSendPerson> pageList = operationSendPersonService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param operationSendPerson
	 * @return
	 */
	@AutoLog(value = "operation_send_person-添加")
	@Operation(summary="operation_send_person-添加")
	@RequiresPermissions("sendperson:operation_send_person:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody OperationSendPerson operationSendPerson) {
		operationSendPersonService.save(operationSendPerson);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param operationSendPerson
	 * @return
	 */
	@AutoLog(value = "operation_send_person-编辑")
	@Operation(summary="operation_send_person-编辑")
	@RequiresPermissions("sendperson:operation_send_person:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody OperationSendPerson operationSendPerson) {
		operationSendPersonService.updateById(operationSendPerson);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "operation_send_person-通过id删除")
	@Operation(summary="operation_send_person-通过id删除")
	@RequiresPermissions("sendperson:operation_send_person:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		operationSendPersonService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "operation_send_person-批量删除")
	@Operation(summary="operation_send_person-批量删除")
	@RequiresPermissions("sendperson:operation_send_person:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.operationSendPersonService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "operation_send_person-通过id查询")
	@Operation(summary="operation_send_person-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<OperationSendPerson> queryById(@RequestParam(name="id",required=true) String id) {
		OperationSendPerson operationSendPerson = operationSendPersonService.getById(id);
		if(operationSendPerson==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(operationSendPerson);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param operationSendPerson
    */
    @RequiresPermissions("sendperson:operation_send_person:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OperationSendPerson operationSendPerson) {
        return super.exportXls(request, operationSendPerson, OperationSendPerson.class, "operation_send_person");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("sendperson:operation_send_person:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, OperationSendPerson.class);
    }

}
