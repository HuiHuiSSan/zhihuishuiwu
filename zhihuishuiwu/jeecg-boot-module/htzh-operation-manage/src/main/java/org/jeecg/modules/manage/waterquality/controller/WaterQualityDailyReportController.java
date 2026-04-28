package org.jeecg.modules.manage.waterquality.controller;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.manage.waterquality.entity.WaterQualityDailyReport;
import org.jeecg.modules.manage.waterquality.service.IWaterQualityDailyReportService;
import java.util.stream.Collectors;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

/**
 * @Description: 水质日报检测
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Tag(name="水质日报检测")
@RestController
@RequestMapping("/waterquality/dailyReport")
@Slf4j
public class WaterQualityDailyReportController extends JeecgController<WaterQualityDailyReport, IWaterQualityDailyReportService> {
	@Autowired
	private IWaterQualityDailyReportService dailyReportService;
	
	/**
	 * 分页列表查询
	 *
	 * @param dailyReport
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@Operation(summary="水质日报检测-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<WaterQualityDailyReport>> queryPageList(WaterQualityDailyReport dailyReport,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<WaterQualityDailyReport> queryWrapper = QueryGenerator.initQueryWrapper(dailyReport, req.getParameterMap());
		queryWrapper.orderByDesc("report_date");
		Page<WaterQualityDailyReport> page = new Page<WaterQualityDailyReport>(pageNo, pageSize);
		IPage<WaterQualityDailyReport> pageList = dailyReportService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param dailyReport
	 * @return
	 */
	@AutoLog(value = "水质日报检测-添加")
	@Operation(summary="水质日报检测-添加")
	@RequiresPermissions("waterquality:daily_report:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody WaterQualityDailyReport dailyReport, HttpServletRequest req) {
		// 设置创建时间和创建人
		dailyReport.setCreateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		dailyReport.setCreateBy(username);
		
		// 保存日报主记录
		dailyReportService.save(dailyReport);
		
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param dailyReport
	 * @return
	 */
	@AutoLog(value = "水质日报检测-编辑")
	@Operation(summary="水质日报检测-编辑")
	@RequiresPermissions("waterquality:daily_report:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody WaterQualityDailyReport dailyReport, HttpServletRequest req) {
		// 设置更新时间和更新人
		dailyReport.setUpdateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		dailyReport.setUpdateBy(username);
		
		// 更新日报主记录
		dailyReportService.updateById(dailyReport);
		
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "水质日报检测-通过id删除")
	@Operation(summary="水质日报检测-通过id删除")
	@RequiresPermissions("waterquality:daily_report:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		// 删除日报主记录
		dailyReportService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "水质日报检测-批量删除")
	@Operation(summary="水质日报检测-批量删除")
	@RequiresPermissions("waterquality:daily_report:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		List<String> idList = Arrays.asList(ids.split(","));
		// 删除日报主记录
		this.dailyReportService.removeByIds(idList);
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@Operation(summary="水质日报检测-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<WaterQualityDailyReport> queryById(@RequestParam(name="id",required=true) String id) {
		WaterQualityDailyReport dailyReport = dailyReportService.getById(id);
		if(dailyReport==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(dailyReport);
	}
	
	/**
	 * 获取有报告的日期和标题映射（用于日历显示）
	 *
	 * @return
	 */
	@Operation(summary="获取有报告的日期和标题映射")
	@GetMapping(value = "/getReportDates")
	public Result<Map<String, List<String>>> getReportDates() {
		QueryWrapper<WaterQualityDailyReport> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("report_date", "title");
		queryWrapper.isNotNull("report_date");
		queryWrapper.orderByAsc("report_date");
		List<WaterQualityDailyReport> reports = dailyReportService.list(queryWrapper);
		
		// 按日期分组，收集标题列表
		Map<String, List<String>> dateTitleMap = reports.stream()
			.filter(report -> report.getReportDate() != null && report.getTitle() != null)
			.collect(Collectors.groupingBy(
				report -> {
					java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
					return sdf.format(report.getReportDate());
				},
				Collectors.mapping(
					WaterQualityDailyReport::getTitle,
					Collectors.toList()
				)
			));
		
		return Result.OK(dateTitleMap);
	}
	
	/**
	 * 获取上一篇或下一篇报告（用于H5页面）
	 *
	 * @param reportDate 当前报告日期（格式：yyyy-MM-dd）
	 * @param direction 方向：1-上一篇，2-下一篇
	 * @return
	 */
	@Operation(summary="获取上一篇或下一篇报告")
	@GetMapping(value = "/getAdjacentReport")
	public Result<WaterQualityDailyReport> getAdjacentReport(
			@RequestParam(name="reportDate", required=true) String reportDate,
			@RequestParam(name="direction", required=true) Integer direction) {
		
		try {
			java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
			java.util.Date currentDate = sdf.parse(reportDate);
			
			QueryWrapper<WaterQualityDailyReport> queryWrapper = new QueryWrapper<>();
			queryWrapper.isNotNull("report_date");
			
			if (direction == 1) {
				// 上一篇：查找日期小于当前日期的最近一条
				queryWrapper.lt("report_date", currentDate);
				queryWrapper.orderByDesc("report_date");
			} else if (direction == 2) {
				// 下一篇：查找日期大于当前日期的最近一条
				queryWrapper.gt("report_date", currentDate);
				queryWrapper.orderByAsc("report_date");
			} else {
				return Result.error("方向参数错误，1-上一篇，2-下一篇");
			}
			
			queryWrapper.last("LIMIT 1");
			WaterQualityDailyReport report = dailyReportService.getOne(queryWrapper);
			
			if (report == null) {
				return Result.error("未找到相邻报告");
			}
			
			return Result.OK(report);
		} catch (Exception e) {
			log.error("获取相邻报告失败", e);
			return Result.error("获取相邻报告失败：" + e.getMessage());
		}
	}
}
