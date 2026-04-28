package org.jeecg.modules.leakage.leakageequipment.controller;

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

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.leakage.dmaproject.entity.LeakageDmaProject;
import org.jeecg.modules.leakage.dmaproject.service.ILeakageDmaProjectService;
import org.jeecg.modules.leakage.leakageequipment.entity.LeakageEquipment;
import org.jeecg.modules.leakage.leakageequipment.service.ILeakageEquipmentService;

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
 * @Description: leakage_equipment
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
@Tag(name="leakage_equipment")
@RestController
@RequestMapping("/leakageequipment/leakageEquipment")
@Slf4j
public class LeakageEquipmentController extends JeecgController<LeakageEquipment, ILeakageEquipmentService> {
	@Autowired
	private ILeakageEquipmentService leakageEquipmentService;
	@Autowired
	private ILeakageDmaProjectService leakageDmaProjectService;
	
	/**
	 * 分页列表查询
	 *
	 * @param leakageEquipment
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "leakage_equipment-分页列表查询")
	@Operation(summary="leakage_equipment-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<LeakageEquipment>> queryPageList(LeakageEquipment leakageEquipment,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {

		LambdaQueryWrapper<LeakageDmaProject> leakageDmaProjectLambdaQueryWrapper = new LambdaQueryWrapper<>();
		if (StringUtils.isNotEmpty(leakageEquipment.getDmaInfoId())){
			leakageDmaProjectLambdaQueryWrapper.eq(LeakageDmaProject::getDmaInfoId, leakageEquipment.getDmaInfoId());
		}
		List<LeakageDmaProject> LeakageDmaProjectList = leakageDmaProjectService.list(leakageDmaProjectLambdaQueryWrapper);

		if (LeakageDmaProjectList.size()>0){
			List<String> collect = LeakageDmaProjectList.stream()
					.map(LeakageDmaProject::getProjectDeviceId)
					.distinct()
					.collect(Collectors.toList());
			// 自定义查询规则
			LambdaQueryWrapper<LeakageEquipment> queryWrapper = new LambdaQueryWrapper<LeakageEquipment>();
			queryWrapper.in(LeakageEquipment::getProjectId,collect);
			if (StringUtils.isNotBlank(leakageEquipment.getDeviceName())){
				queryWrapper.like(LeakageEquipment::getDeviceName,leakageEquipment.getDeviceName());
			}
			Page<LeakageEquipment> page = new Page<LeakageEquipment>(pageNo, pageSize);
			IPage<LeakageEquipment> pageList = leakageEquipmentService.page(page, queryWrapper);
			return Result.OK(pageList);
		}
		return Result.OK();
	}
	 /**
	  * 查询已配置工程信息
	  *
	  * @param
	  * @return
	  */
	 @Operation(summary="leakage_equipment-查询已配置工程信息")
	 @GetMapping(value = "/listExist")
	 public Result<List<JSONObject>> listExist(@RequestParam  String dmaInfoId) {
		 return Result.OK(leakageEquipmentService.listExist(dmaInfoId));
	 }
	 /**
	  * 查询当前分区设备信息和下级分区设备信息
	  *
	  * @param
	  * @return
	  */
	 @Operation(summary="leakage_equipment-查询当前分区设备信息和下级分区设备信息")
	 @GetMapping(value = "/listDMADeviceAndNext")
	 public Result<Map<String,List<JSONObject>>> listDMADeviceAndNext(@RequestParam  String dmaInfoId) {
		 return Result.OK(leakageEquipmentService.listDMADeviceAndNext(dmaInfoId));
	 }
	/**
	 *   添加
	 *
	 * @param leakageEquipment
	 * @return
	 */
	@AutoLog(value = "leakage_equipment-添加")
	@Operation(summary="leakage_equipment-添加")
	@RequiresPermissions("leakageequipment:manage_device:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody LeakageEquipment leakageEquipment) {
		leakageEquipmentService.save(leakageEquipment);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param leakageEquipment
	 * @return
	 */
	@AutoLog(value = "leakage_equipment-编辑")
	@Operation(summary="leakage_equipment-编辑")
	@RequiresPermissions("leakageequipment:manage_device:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody LeakageEquipment leakageEquipment) {
		leakageEquipmentService.updateById(leakageEquipment);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "leakage_equipment-通过id删除")
	@Operation(summary="leakage_equipment-通过id删除")
	@RequiresPermissions("leakageequipment:manage_device:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		leakageEquipmentService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "leakage_equipment-批量删除")
	@Operation(summary="leakage_equipment-批量删除")
	@RequiresPermissions("leakageequipment:manage_device:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.leakageEquipmentService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "leakage_equipment-通过id查询")
	@Operation(summary="leakage_equipment-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<LeakageEquipment> queryById(@RequestParam(name="id",required=true) String id) {
		LeakageEquipment leakageEquipment = leakageEquipmentService.getById(id);
		if(leakageEquipment==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(leakageEquipment);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param leakageEquipment
    */
    @RequiresPermissions("leakageequipment:manage_device:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LeakageEquipment leakageEquipment) {
        return super.exportXls(request, leakageEquipment, LeakageEquipment.class, "leakage_equipment");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("leakageequipment:manage_device:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LeakageEquipment.class);
    }

}
