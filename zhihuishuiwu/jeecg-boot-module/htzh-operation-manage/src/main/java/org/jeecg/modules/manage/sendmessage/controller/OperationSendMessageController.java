package org.jeecg.modules.manage.sendmessage.controller;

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
import org.jeecg.modules.manage.sendmessage.entity.OperationSendMessage;
import org.jeecg.modules.manage.sendmessage.service.IOperationSendMessageService;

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
 * @Description: operation_send_message
 * @Author: jeecg-boot
 * @Date:   2025-07-07
 * @Version: V1.0
 */
@Tag(name="operation_send_message")
@RestController
@RequestMapping("/sendmessage/operationSendMessage")
@Slf4j
public class OperationSendMessageController extends JeecgController<OperationSendMessage, IOperationSendMessageService> {
	@Autowired
	private IOperationSendMessageService operationSendMessageService;
	
	/**
	 * 分页列表查询
	 *
	 * @param operationSendMessage
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "operation_send_message-分页列表查询")
	@Operation(summary="operation_send_message-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<OperationSendMessage>> queryPageList(OperationSendMessage operationSendMessage,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<OperationSendMessage> queryWrapper = QueryGenerator.initQueryWrapper(operationSendMessage, req.getParameterMap());
		Page<OperationSendMessage> page = new Page<OperationSendMessage>(pageNo, pageSize);
		IPage<OperationSendMessage> pageList = operationSendMessageService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param operationSendMessage
	 * @return
	 */
	@AutoLog(value = "operation_send_message-添加")
	@Operation(summary="operation_send_message-添加")
	@RequiresPermissions("sendmessage:operation_send_message:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody OperationSendMessage operationSendMessage) {
		operationSendMessageService.save(operationSendMessage);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param operationSendMessage
	 * @return
	 */
	@AutoLog(value = "operation_send_message-编辑")
	@Operation(summary="operation_send_message-编辑")
	@RequiresPermissions("sendmessage:operation_send_message:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody OperationSendMessage operationSendMessage) {
		operationSendMessageService.updateById(operationSendMessage);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "operation_send_message-通过id删除")
	@Operation(summary="operation_send_message-通过id删除")
	@RequiresPermissions("sendmessage:operation_send_message:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		operationSendMessageService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "operation_send_message-批量删除")
	@Operation(summary="operation_send_message-批量删除")
	@RequiresPermissions("sendmessage:operation_send_message:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.operationSendMessageService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "operation_send_message-通过id查询")
	@Operation(summary="operation_send_message-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<OperationSendMessage> queryById(@RequestParam(name="id",required=true) String id) {
		OperationSendMessage operationSendMessage = operationSendMessageService.getById(id);
		if(operationSendMessage==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(operationSendMessage);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param operationSendMessage
    */
    @RequiresPermissions("sendmessage:operation_send_message:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OperationSendMessage operationSendMessage) {
        return super.exportXls(request, operationSendMessage, OperationSendMessage.class, "operation_send_message");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("sendmessage:operation_send_message:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, OperationSendMessage.class);
    }

}
