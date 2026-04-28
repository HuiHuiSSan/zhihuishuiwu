package org.jeecg.modules.leakage.dmainfo.controller;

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

import me.zhyd.oauth.utils.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.leakage.dmainfo.entity.LeakageDmaInfo;
import org.jeecg.modules.leakage.dmainfo.service.ILeakageDmaInfoService;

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
 * @Description: leakage_dma_info
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
@Tag(name="leakage_dma_info")
@RestController
@RequestMapping("/dmainfo/leakageDmaInfo")
@Slf4j
public class LeakageDmaInfoController extends JeecgController<LeakageDmaInfo, ILeakageDmaInfoService> {
	@Autowired
	private ILeakageDmaInfoService leakageDmaInfoService;

	/**
	 * 分页列表查询
	 *
	 * @param leakageDmaInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "leakage_dma_info-分页列表查询")
	@Operation(summary="leakage_dma_info-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<LeakageDmaInfo>> queryPageList(LeakageDmaInfo leakageDmaInfo,
													   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
													   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
													   HttpServletRequest req) {
		QueryWrapper<LeakageDmaInfo> queryWrapper = new QueryWrapper<>();

		if (!StringUtils.isEmpty(leakageDmaInfo.getParentDmaId())){
			queryWrapper.eq("d.parent_dma_id", leakageDmaInfo.getParentDmaId());
		}
		if (!StringUtils.isEmpty(leakageDmaInfo.getAdministrativeDivision())){
			queryWrapper.eq("d.administrative_division", leakageDmaInfo.getAdministrativeDivision());
		}
		Page<LeakageDmaInfo> page = new Page<LeakageDmaInfo>(pageNo, pageSize);
		// 使用自定义查询方法，包含父分区名称
		List<LeakageDmaInfo> list = leakageDmaInfoService.listWithParentName(queryWrapper);
		// 手动分页
		int start = (pageNo - 1) * pageSize;
		int end = Math.min(start + pageSize, list.size());
		List<LeakageDmaInfo> pageList = list.subList(start, end);
		page.setRecords(pageList);
		page.setTotal(list.size());
		return Result.OK(page);
	}
	/**
	 * 级联查询
	 *
	 * @param parentDmaId
	 * @param req
	 * @return
	 */
	@Operation(summary="leakage_dma_info-级联查询")
	@GetMapping(value = "/listGrade")
	public Result<List<LeakageDmaInfo>> listGrade() {

		List<LeakageDmaInfo> pageList = leakageDmaInfoService.listGrade();
		return Result.OK(pageList);
	}
	/**
	 * 不分页列表查询
	 *
	 * @param leakageDmaInfo
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "leakage_dma_info-分页列表查询")
	@Operation(summary="leakage_dma_info-不分页列表查询")
	@GetMapping(value = "/listNotPage")
	public Result<List<LeakageDmaInfo>> queryPageList(LeakageDmaInfo leakageDmaInfo,
													  HttpServletRequest req) {
		QueryWrapper<LeakageDmaInfo> queryWrapper = new QueryWrapper<>();

		if (!StringUtils.isEmpty(leakageDmaInfo.getParentDmaId())){
			queryWrapper.eq("d.parent_dma_id", leakageDmaInfo.getParentDmaId());
		}
		if (!StringUtils.isEmpty(leakageDmaInfo.getAdministrativeDivision())){
			queryWrapper.eq("d.administrative_division", leakageDmaInfo.getAdministrativeDivision());
		}
		if (!StringUtils.isEmpty(leakageDmaInfo.getPartitionLevel())){
			queryWrapper.eq("d.partition_level", leakageDmaInfo.getPartitionLevel());
		}
		if (!leakageDmaInfo.getPartitionLevelList().isEmpty()){
			queryWrapper.in("d.partition_level", leakageDmaInfo.getPartitionLevelList());

		}
		List<LeakageDmaInfo> pageList = leakageDmaInfoService.listWithParentName(queryWrapper);
		return Result.OK(pageList);
	}
	/**
	 * 添加
	 *
	 * @param leakageDmaInfo
	 * @return
	 */
	@AutoLog(value = "leakage_dma_info-添加")
	@Operation(summary="leakage_dma_info-添加")
	@RequiresPermissions("dmainfo:leakage_dma_info:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody LeakageDmaInfo leakageDmaInfo) {
		leakageDmaInfoService.add(leakageDmaInfo);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param leakageDmaInfo
	 * @return
	 */
	@AutoLog(value = "leakage_dma_info-编辑")
	@Operation(summary="leakage_dma_info-编辑")
	@RequiresPermissions("dmainfo:leakage_dma_info:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody LeakageDmaInfo leakageDmaInfo) {
		leakageDmaInfoService.edit(leakageDmaInfo);

		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "leakage_dma_info-通过id删除")
	@Operation(summary="leakage_dma_info-通过id删除")
	@RequiresPermissions("dmainfo:leakage_dma_info:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		leakageDmaInfoService.delete(id);
		return Result.OK("删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "leakage_dma_info-通过id查询")
	@Operation(summary="leakage_dma_info-通过id查询")
	@AutoDict()
	@GetMapping(value = "/queryById")
	public Result<LeakageDmaInfo> queryById(@RequestParam(name="id",required=true) String id) {
		LeakageDmaInfo leakageDmaInfo = leakageDmaInfoService.getById(id);
		if(leakageDmaInfo==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(leakageDmaInfo);
	}

	/**
	 * 获取DMA分区等级统计
	 * @return DMA分区等级统计结果
	 */
	@Operation(summary="DMA分区等级统计", description="统计不同等级的DMA分区数量")
	@GetMapping(value = "/dmaZoneStatistics")
	public Result<Map<String, Object>> getDmaZoneStatistics() {
		log.info("开始获取DMA分区等级统计数据");
		
		try {
			// 查询不同等级的分区数量
			List<Map<String, Object>> statisticsList = leakageDmaInfoService.getDmaZoneLevelStatistics();
			
			// 构建返回结果
			Map<String, Object> result = new HashMap<>();
			result.put("statisticsList", statisticsList);
			
			log.info("DMA分区等级统计数据获取成功，统计项数量：{}", statisticsList.size());
			
			return Result.OK(result);
			
		} catch (Exception e) {
			log.error("获取DMA分区等级统计数据失败", e);
			return Result.error("获取DMA分区等级统计数据失败：" + e.getMessage());
		}
	}


}
