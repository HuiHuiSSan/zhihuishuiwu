package org.jeecg.modules.manage.waterquality.controller;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.modules.manage.waterquality.entity.*;
import org.jeecg.modules.manage.waterquality.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;

/**
 * @Description: 水厂详情信息接口
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Tag(name="水厂详情信息")
@RestController
@RequestMapping("/waterquality/plantDetail")
@Slf4j
public class WaterPlantDetailController {
	
	@Autowired
	private IWaterPlantDocumentService documentService;
	
	@Autowired
	private IWaterPlantSourceService sourceService;
	
	@Autowired
	private IWaterPlantPipelineSummaryService pipelineSummaryService;
	
	@Autowired
	private IWaterPlantManagementService managementService;
	
	@Autowired
	private IWaterPlantBasicInfoService basicInfoService;
	
	/**
	 * 根据水厂ID获取所有详情信息（统一接口）
	 *
	 * @param projectId 水厂ID
	 * @return
	 */
	@Operation(summary="根据水厂ID获取所有详情信息")
	@GetMapping(value = "/getAllByProjectId")
	public Result<Map<String, Object>> getAllByProjectId(@RequestParam(name="projectId", required=true) String projectId) {
		try {
			Map<String, Object> result = new HashMap<>();
			
			// 1. 水质监测报告
			QueryWrapper<WaterPlantDocument> qualityWrapper = new QueryWrapper<>();
			qualityWrapper.eq("project_id", projectId);
			qualityWrapper.eq("document_type", "quality_report");
			qualityWrapper.orderByDesc("create_time");
			List<WaterPlantDocument> qualityReports = documentService.list(qualityWrapper);
			result.put("qualityReports", qualityReports);
			
			// 2. 应急预案
			QueryWrapper<WaterPlantDocument> emergencyWrapper = new QueryWrapper<>();
			emergencyWrapper.eq("project_id", projectId);
			emergencyWrapper.eq("document_type", "emergency_plan");
			emergencyWrapper.orderByDesc("create_time");
			List<WaterPlantDocument> emergencyPlans = documentService.list(emergencyWrapper);
			result.put("emergencyPlans", emergencyPlans);
			
			// 3. 水源基本信息
			QueryWrapper<WaterPlantSource> sourceWrapper = new QueryWrapper<>();
			sourceWrapper.eq("project_id", projectId);
			sourceWrapper.orderByAsc("sort_order", "create_time");
			List<WaterPlantSource> sources = sourceService.list(sourceWrapper);
			result.put("sources", sources);
			
			// 4. 管网基础信息
			QueryWrapper<WaterPlantPipelineSummary> pipelineWrapper = new QueryWrapper<>();
			pipelineWrapper.eq("project_id", projectId);
			WaterPlantPipelineSummary pipelineSummary = pipelineSummaryService.getOne(pipelineWrapper);
			result.put("pipelineSummary", pipelineSummary);
			
			// 5. 管理单位
			QueryWrapper<WaterPlantManagement> managementWrapper = new QueryWrapper<>();
			managementWrapper.eq("project_id", projectId);
			WaterPlantManagement management = managementService.getOne(managementWrapper);
			result.put("management", management);
			
			// 6. 水厂基本信息
			QueryWrapper<WaterPlantBasicInfo> basicInfoWrapper = new QueryWrapper<>();
			basicInfoWrapper.eq("project_id", projectId);
			WaterPlantBasicInfo basicInfo = basicInfoService.getOne(basicInfoWrapper);
			result.put("basicInfo", basicInfo);
			
			return Result.OK(result);
		} catch (Exception e) {
			log.error("根据水厂ID获取详情信息失败", e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}
	
	/**
	 * 根据水厂ID获取水质监测报告列表
	 *
	 * @param projectId 水厂ID
	 * @return
	 */
	@Operation(summary="根据水厂ID获取水质监测报告列表")
	@GetMapping(value = "/getQualityReports")
	public Result<List<WaterPlantDocument>> getQualityReports(@RequestParam(name="projectId", required=true) String projectId) {
		try {
			QueryWrapper<WaterPlantDocument> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("project_id", projectId);
			queryWrapper.eq("document_type", "quality_report");
			queryWrapper.orderByDesc("create_time");
			List<WaterPlantDocument> list = documentService.list(queryWrapper);
			return Result.OK(list);
		} catch (Exception e) {
			log.error("获取水质监测报告列表失败", e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}
	
	/**
	 * 根据水厂ID获取应急预案列表
	 *
	 * @param projectId 水厂ID
	 * @return
	 */
	@Operation(summary="根据水厂ID获取应急预案列表")
	@GetMapping(value = "/getEmergencyPlans")
	public Result<List<WaterPlantDocument>> getEmergencyPlans(@RequestParam(name="projectId", required=true) String projectId) {
		try {
			QueryWrapper<WaterPlantDocument> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("project_id", projectId);
			queryWrapper.eq("document_type", "emergency_plan");
			queryWrapper.orderByDesc("create_time");
			List<WaterPlantDocument> list = documentService.list(queryWrapper);
			return Result.OK(list);
		} catch (Exception e) {
			log.error("获取应急预案列表失败", e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}
	
	/**
	 * 根据水厂ID获取水源基本信息列表
	 *
	 * @param projectId 水厂ID
	 * @return
	 */
	@Operation(summary="根据水厂ID获取水源基本信息列表")
	@GetMapping(value = "/getSources")
	public Result<List<WaterPlantSource>> getSources(@RequestParam(name="projectId", required=true) String projectId) {
		try {
			QueryWrapper<WaterPlantSource> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("project_id", projectId);
			queryWrapper.orderByAsc("sort_order", "create_time");
			List<WaterPlantSource> list = sourceService.list(queryWrapper);
			return Result.OK(list);
		} catch (Exception e) {
			log.error("获取水源基本信息列表失败", e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}
	
	/**
	 * 根据水厂ID获取管网基础信息
	 *
	 * @param projectId 水厂ID
	 * @return
	 */
	@Operation(summary="根据水厂ID获取管网基础信息")
	@GetMapping(value = "/getPipelineSummary")
	public Result<WaterPlantPipelineSummary> getPipelineSummary(@RequestParam(name="projectId", required=true) String projectId) {
		try {
			QueryWrapper<WaterPlantPipelineSummary> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("project_id", projectId);
			WaterPlantPipelineSummary summary = pipelineSummaryService.getOne(queryWrapper);
			return Result.OK(summary);
		} catch (Exception e) {
			log.error("获取管网基础信息失败", e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}
	
	/**
	 * 根据水厂ID获取管理单位信息
	 *
	 * @param projectId 水厂ID
	 * @return
	 */
	@Operation(summary="根据水厂ID获取管理单位信息")
	@GetMapping(value = "/getManagement")
	public Result<WaterPlantManagement> getManagement(@RequestParam(name="projectId", required=true) String projectId) {
		try {
			QueryWrapper<WaterPlantManagement> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("project_id", projectId);
			WaterPlantManagement management = managementService.getOne(queryWrapper);
			return Result.OK(management);
		} catch (Exception e) {
			log.error("获取管理单位信息失败", e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}
	
	/**
	 * 根据水厂ID获取水厂基本信息
	 *
	 * @param projectId 水厂ID
	 * @return
	 */
	@Operation(summary="根据水厂ID获取水厂基本信息")
	@GetMapping(value = "/getBasicInfo")
	public Result<WaterPlantBasicInfo> getBasicInfo(@RequestParam(name="projectId", required=true) String projectId) {
		try {
			QueryWrapper<WaterPlantBasicInfo> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("project_id", projectId);
			WaterPlantBasicInfo basicInfo = basicInfoService.getOne(queryWrapper);
			return Result.OK(basicInfo);
		} catch (Exception e) {
			log.error("获取水厂基本信息失败", e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}
	
	// ==================== 水厂基本信息管理 ====================
	
	/**
	 * 水厂基本信息分页列表查询
	 */
	@Operation(summary="水厂基本信息-分页列表查询")
	@GetMapping(value = "/basicInfo/list")
	public Result<IPage<WaterPlantBasicInfo>> basicInfoPageList(WaterPlantBasicInfo basicInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WaterPlantBasicInfo> queryWrapper = QueryGenerator.initQueryWrapper(basicInfo, req.getParameterMap());
		Page<WaterPlantBasicInfo> page = new Page<>(pageNo, pageSize);
		IPage<WaterPlantBasicInfo> pageList = basicInfoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 * 水厂基本信息添加
	 */
	@AutoLog(value = "水厂基本信息-添加")
	@Operation(summary="水厂基本信息-添加")
	@PostMapping(value = "/basicInfo/add")
	public Result<String> basicInfoAdd(@RequestBody WaterPlantBasicInfo basicInfo, HttpServletRequest req) {
		basicInfo.setCreateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		basicInfo.setCreateBy(username);
		basicInfoService.save(basicInfo);
		return Result.OK("添加成功！");
	}
	
	/**
	 * 水厂基本信息编辑
	 */
	@AutoLog(value = "水厂基本信息-编辑")
	@Operation(summary="水厂基本信息-编辑")
	@RequestMapping(value = "/basicInfo/edit", method = {RequestMethod.PUT, RequestMethod.POST})
	public Result<String> basicInfoEdit(@RequestBody WaterPlantBasicInfo basicInfo, HttpServletRequest req) {
		basicInfo.setUpdateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		basicInfo.setUpdateBy(username);
		basicInfoService.updateById(basicInfo);
		return Result.OK("编辑成功!");
	}
	
	/**
	 * 水厂基本信息通过id删除
	 */
	@AutoLog(value = "水厂基本信息-通过id删除")
	@Operation(summary="水厂基本信息-通过id删除")
	@DeleteMapping(value = "/basicInfo/delete")
	public Result<String> basicInfoDelete(@RequestParam(name="id", required=true) String id) {
		basicInfoService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 * 水厂基本信息批量删除
	 */
	@AutoLog(value = "水厂基本信息-批量删除")
	@Operation(summary="水厂基本信息-批量删除")
	@DeleteMapping(value = "/basicInfo/deleteBatch")
	public Result<String> basicInfoDeleteBatch(@RequestParam(name="ids", required=true) String ids) {
		List<String> idList = Arrays.asList(ids.split(","));
		basicInfoService.removeByIds(idList);
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 水厂基本信息通过id查询
	 */
	@Operation(summary="水厂基本信息-通过id查询")
	@GetMapping(value = "/basicInfo/queryById")
	public Result<WaterPlantBasicInfo> basicInfoQueryById(@RequestParam(name="id", required=true) String id) {
		WaterPlantBasicInfo basicInfo = basicInfoService.getById(id);
		if(basicInfo == null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(basicInfo);
	}
	
	// ==================== 文档管理（水质监测报告、应急预案） ====================
	
	/**
	 * 文档分页列表查询
	 */
	@Operation(summary="文档-分页列表查询")
	@GetMapping(value = "/document/list")
	public Result<IPage<WaterPlantDocument>> documentPageList(WaterPlantDocument document,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WaterPlantDocument> queryWrapper = QueryGenerator.initQueryWrapper(document, req.getParameterMap());
		Page<WaterPlantDocument> page = new Page<>(pageNo, pageSize);
		IPage<WaterPlantDocument> pageList = documentService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 * 文档添加
	 */
	@AutoLog(value = "文档-添加")
	@Operation(summary="文档-添加")
	@PostMapping(value = "/document/add")
	public Result<String> documentAdd(@RequestBody WaterPlantDocument document, HttpServletRequest req) {
		document.setCreateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		document.setCreateBy(username);
		documentService.save(document);
		return Result.OK("添加成功！");
	}
	
	/**
	 * 文档编辑
	 */
	@AutoLog(value = "文档-编辑")
	@Operation(summary="文档-编辑")
	@RequestMapping(value = "/document/edit", method = {RequestMethod.PUT, RequestMethod.POST})
	public Result<String> documentEdit(@RequestBody WaterPlantDocument document, HttpServletRequest req) {
		document.setUpdateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		document.setUpdateBy(username);
		documentService.updateById(document);
		return Result.OK("编辑成功!");
	}
	
	/**
	 * 文档通过id删除
	 */
	@AutoLog(value = "文档-通过id删除")
	@Operation(summary="文档-通过id删除")
	@DeleteMapping(value = "/document/delete")
	public Result<String> documentDelete(@RequestParam(name="id", required=true) String id) {
		documentService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 * 文档批量删除
	 */
	@AutoLog(value = "文档-批量删除")
	@Operation(summary="文档-批量删除")
	@DeleteMapping(value = "/document/deleteBatch")
	public Result<String> documentDeleteBatch(@RequestParam(name="ids", required=true) String ids) {
		List<String> idList = Arrays.asList(ids.split(","));
		documentService.removeByIds(idList);
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 文档通过id查询
	 */
	@Operation(summary="文档-通过id查询")
	@GetMapping(value = "/document/queryById")
	public Result<WaterPlantDocument> documentQueryById(@RequestParam(name="id", required=true) String id) {
		WaterPlantDocument document = documentService.getById(id);
		if(document == null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(document);
	}
	
	// ==================== 水源信息管理 ====================
	
	/**
	 * 水源分页列表查询
	 */
	@Operation(summary="水源信息-分页列表查询")
	@GetMapping(value = "/source/list")
	public Result<IPage<WaterPlantSource>> sourcePageList(WaterPlantSource source,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WaterPlantSource> queryWrapper = QueryGenerator.initQueryWrapper(source, req.getParameterMap());
		Page<WaterPlantSource> page = new Page<>(pageNo, pageSize);
		IPage<WaterPlantSource> pageList = sourceService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 * 水源添加
	 */
	@AutoLog(value = "水源信息-添加")
	@Operation(summary="水源信息-添加")
	@PostMapping(value = "/source/add")
	public Result<String> sourceAdd(@RequestBody WaterPlantSource source, HttpServletRequest req) {
		source.setCreateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		source.setCreateBy(username);
		sourceService.save(source);
		return Result.OK("添加成功！");
	}
	
	/**
	 * 水源编辑
	 */
	@AutoLog(value = "水源信息-编辑")
	@Operation(summary="水源信息-编辑")
	@RequestMapping(value = "/source/edit", method = {RequestMethod.PUT, RequestMethod.POST})
	public Result<String> sourceEdit(@RequestBody WaterPlantSource source, HttpServletRequest req) {
		source.setUpdateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		source.setUpdateBy(username);
		sourceService.updateById(source);
		return Result.OK("编辑成功!");
	}
	
	/**
	 * 水源通过id删除
	 */
	@AutoLog(value = "水源信息-通过id删除")
	@Operation(summary="水源信息-通过id删除")
	@DeleteMapping(value = "/source/delete")
	public Result<String> sourceDelete(@RequestParam(name="id", required=true) String id) {
		sourceService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 * 水源批量删除
	 */
	@AutoLog(value = "水源信息-批量删除")
	@Operation(summary="水源信息-批量删除")
	@DeleteMapping(value = "/source/deleteBatch")
	public Result<String> sourceDeleteBatch(@RequestParam(name="ids", required=true) String ids) {
		List<String> idList = Arrays.asList(ids.split(","));
		sourceService.removeByIds(idList);
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 水源通过id查询
	 */
	@Operation(summary="水源信息-通过id查询")
	@GetMapping(value = "/source/queryById")
	public Result<WaterPlantSource> sourceQueryById(@RequestParam(name="id", required=true) String id) {
		WaterPlantSource source = sourceService.getById(id);
		if(source == null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(source);
	}
	
	// ==================== 管网汇总信息管理 ====================
	
	/**
	 * 管网汇总分页列表查询
	 */
	@Operation(summary="管网汇总信息-分页列表查询")
	@GetMapping(value = "/pipeline/list")
	public Result<IPage<WaterPlantPipelineSummary>> pipelinePageList(WaterPlantPipelineSummary pipeline,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WaterPlantPipelineSummary> queryWrapper = QueryGenerator.initQueryWrapper(pipeline, req.getParameterMap());
		Page<WaterPlantPipelineSummary> page = new Page<>(pageNo, pageSize);
		IPage<WaterPlantPipelineSummary> pageList = pipelineSummaryService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 * 管网汇总添加
	 */
	@AutoLog(value = "管网汇总信息-添加")
	@Operation(summary="管网汇总信息-添加")
	@PostMapping(value = "/pipeline/add")
	public Result<String> pipelineAdd(@RequestBody WaterPlantPipelineSummary pipeline, HttpServletRequest req) {
		pipeline.setCreateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		pipeline.setCreateBy(username);
		pipelineSummaryService.save(pipeline);
		return Result.OK("添加成功！");
	}
	
	/**
	 * 管网汇总编辑
	 */
	@AutoLog(value = "管网汇总信息-编辑")
	@Operation(summary="管网汇总信息-编辑")
	@RequestMapping(value = "/pipeline/edit", method = {RequestMethod.PUT, RequestMethod.POST})
	public Result<String> pipelineEdit(@RequestBody WaterPlantPipelineSummary pipeline, HttpServletRequest req) {
		pipeline.setUpdateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		pipeline.setUpdateBy(username);
		pipelineSummaryService.updateById(pipeline);
		return Result.OK("编辑成功!");
	}
	
	/**
	 * 管网汇总通过id删除
	 */
	@AutoLog(value = "管网汇总信息-通过id删除")
	@Operation(summary="管网汇总信息-通过id删除")
	@DeleteMapping(value = "/pipeline/delete")
	public Result<String> pipelineDelete(@RequestParam(name="id", required=true) String id) {
		pipelineSummaryService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 * 管网汇总批量删除
	 */
	@AutoLog(value = "管网汇总信息-批量删除")
	@Operation(summary="管网汇总信息-批量删除")
	@DeleteMapping(value = "/pipeline/deleteBatch")
	public Result<String> pipelineDeleteBatch(@RequestParam(name="ids", required=true) String ids) {
		List<String> idList = Arrays.asList(ids.split(","));
		pipelineSummaryService.removeByIds(idList);
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 管网汇总通过id查询
	 */
	@Operation(summary="管网汇总信息-通过id查询")
	@GetMapping(value = "/pipeline/queryById")
	public Result<WaterPlantPipelineSummary> pipelineQueryById(@RequestParam(name="id", required=true) String id) {
		WaterPlantPipelineSummary pipeline = pipelineSummaryService.getById(id);
		if(pipeline == null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(pipeline);
	}
	
	// ==================== 管理单位信息管理 ====================
	
	/**
	 * 管理单位分页列表查询
	 */
	@Operation(summary="管理单位信息-分页列表查询")
	@GetMapping(value = "/management/list")
	public Result<IPage<WaterPlantManagement>> managementPageList(WaterPlantManagement management,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WaterPlantManagement> queryWrapper = QueryGenerator.initQueryWrapper(management, req.getParameterMap());
		Page<WaterPlantManagement> page = new Page<>(pageNo, pageSize);
		IPage<WaterPlantManagement> pageList = managementService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 * 管理单位添加
	 */
	@AutoLog(value = "管理单位信息-添加")
	@Operation(summary="管理单位信息-添加")
	@PostMapping(value = "/management/add")
	public Result<String> managementAdd(@RequestBody WaterPlantManagement management, HttpServletRequest req) {
		management.setCreateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		management.setCreateBy(username);
		managementService.save(management);
		return Result.OK("添加成功！");
	}
	
	/**
	 * 管理单位编辑
	 */
	@AutoLog(value = "管理单位信息-编辑")
	@Operation(summary="管理单位信息-编辑")
	@RequestMapping(value = "/management/edit", method = {RequestMethod.PUT, RequestMethod.POST})
	public Result<String> managementEdit(@RequestBody WaterPlantManagement management, HttpServletRequest req) {
		management.setUpdateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		management.setUpdateBy(username);
		managementService.updateById(management);
		return Result.OK("编辑成功!");
	}
	
	/**
	 * 管理单位通过id删除
	 */
	@AutoLog(value = "管理单位信息-通过id删除")
	@Operation(summary="管理单位信息-通过id删除")
	@DeleteMapping(value = "/management/delete")
	public Result<String> managementDelete(@RequestParam(name="id", required=true) String id) {
		managementService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 * 管理单位批量删除
	 */
	@AutoLog(value = "管理单位信息-批量删除")
	@Operation(summary="管理单位信息-批量删除")
	@DeleteMapping(value = "/management/deleteBatch")
	public Result<String> managementDeleteBatch(@RequestParam(name="ids", required=true) String ids) {
		List<String> idList = Arrays.asList(ids.split(","));
		managementService.removeByIds(idList);
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 管理单位通过id查询
	 */
	@Operation(summary="管理单位信息-通过id查询")
	@GetMapping(value = "/management/queryById")
	public Result<WaterPlantManagement> managementQueryById(@RequestParam(name="id", required=true) String id) {
		WaterPlantManagement management = managementService.getById(id);
		if(management == null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(management);
	}
}
