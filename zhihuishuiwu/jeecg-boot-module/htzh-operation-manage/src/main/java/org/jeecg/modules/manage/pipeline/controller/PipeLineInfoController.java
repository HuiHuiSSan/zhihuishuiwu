package org.jeecg.modules.manage.pipeline.controller;

import java.util.*;
import java.math.BigDecimal;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.modules.manage.pipeline.entity.PathList;
import org.jeecg.modules.manage.pipeline.entity.PipeLineInfo;
import org.jeecg.modules.manage.pipeline.service.IPipeLineInfoService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.manage.pipelinepath.entity.PipeLinePath;
import org.jeecg.modules.manage.pipelinepath.service.IPipeLinePathService;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.util.oConvertUtils;
import org.springframework.context.ApplicationContext;

 /**
 * @Description: pipe_line_info
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
@Tag(name="pipe_line_info")
@RestController
@RequestMapping("/pipeline/pipeLineInfo")
@Slf4j
public class PipeLineInfoController extends JeecgController<PipeLineInfo, IPipeLineInfoService> {
	@Autowired
	private IPipeLineInfoService pipeLineInfoService;

	@Autowired
	private IPipeLinePathService pipeLinePathService;
	
	@Autowired
	private ApplicationContext applicationContext;
	
	/**
	 * 获取字典项服务
	 */
	@SuppressWarnings("unchecked")
	private Object getSysDictItemService() {
		return applicationContext.getBean("sysDictItemServiceImpl");
	}
	
	/**
	 * 查询字典项列表
	 */
	@SuppressWarnings("unchecked")
	private List<Map<String, Object>> queryDictItemsByDictId(String dictId) {
		try {
			Object dictItemService = getSysDictItemService();
			java.lang.reflect.Method method = dictItemService.getClass().getMethod("list", com.baomidou.mybatisplus.core.conditions.Wrapper.class);
			com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<?> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
			queryWrapper.eq("dict_id", dictId);
			queryWrapper.eq("status", 1);
			queryWrapper.orderByAsc("sort_order");
			List<?> dictItemList = (List<?>) method.invoke(dictItemService, queryWrapper);
			
			// 转换为Map列表
			List<Map<String, Object>> result = new ArrayList<>();
			for (Object item : dictItemList) {
				Map<String, Object> map = new HashMap<>();
				try {
					java.lang.reflect.Method getItemText = item.getClass().getMethod("getItemText");
					java.lang.reflect.Method getItemColor = item.getClass().getMethod("getItemColor");
					String itemText = (String) getItemText.invoke(item);
					String itemColor = (String) getItemColor.invoke(item);
					map.put("itemText", itemText);
					map.put("itemColor", itemColor);
					result.add(map);
				} catch (Exception e) {
					log.error("转换字典项失败", e);
				}
			}
			return result;
		} catch (Exception e) {
			log.error("查询字典项失败: " + dictId, e);
			return new ArrayList<>();
		}
	}
	
	/**
	 * 分页列表查询
	 *
	 * @param pipeLineInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "pipe_line_info-分页列表查询")
	@Operation(summary="pipe_line_info-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<PipeLineInfo>> queryPageList(PipeLineInfo pipeLineInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        customeRuleMap.put("pipelineType", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);
        QueryWrapper<PipeLineInfo> queryWrapper = QueryGenerator.initQueryWrapper(pipeLineInfo, req.getParameterMap(),customeRuleMap);
        // 按create_time正序排序
        queryWrapper.orderByDesc("create_time");
		Page<PipeLineInfo> page = new Page<PipeLineInfo>(pageNo, pageSize);
		IPage<PipeLineInfo> pageList = pipeLineInfoService.page(page, queryWrapper);
		List<PipeLinePath> list = pipeLinePathService.list(new LambdaQueryWrapper<PipeLinePath>().orderByAsc(PipeLinePath::getSort));
		pageList.getRecords().forEach(i->{
			List<PathList> pathListList =new ArrayList<>();
			list.forEach(j->{
				if (i.getId().equals(j.getLineInfoId())){
					PathList pathList = new PathList();
					BeanUtils.copyProperties(j,pathList);
					pathListList.add(pathList);
				}

			});
			i.setPath(pathListList);
		});
		return Result.OK(pageList);
	}
	 /**
	  * 不分页列表查询
	  *
	  * @param pipeLineInfo
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "pipe_line_info-分页列表查询")
	 @Operation(summary="pipe_line_info-不分页列表查询")
	 @GetMapping(value = "/listNotPage")
	 public Result<List<PipeLineInfo>> listNotPage(PipeLineInfo pipeLineInfo,
													  HttpServletRequest req) {
		 // 自定义查询规则
		 Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
		 // 自定义多选的查询规则为：LIKE_WITH_OR
		 customeRuleMap.put("pipelineType", QueryRuleEnum.LIKE_WITH_OR);
		 customeRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);
		 QueryWrapper<PipeLineInfo> queryWrapper = QueryGenerator.initQueryWrapper(pipeLineInfo, req.getParameterMap(),customeRuleMap);
		 // 按create_time正序排序
		 queryWrapper.orderByDesc("create_time");
		 List<PipeLineInfo> pageList = pipeLineInfoService.list( queryWrapper);
		 List<PipeLinePath> list = pipeLinePathService.list(new LambdaQueryWrapper<PipeLinePath>().orderByAsc(PipeLinePath::getSort));
		 
		 // 查询管线颜色字典，建立 itemText -> itemColor 映射
		 Map<String, String> colorTextToColorMap = new HashMap<>();
		 try {
			 String dictId = "1991429031077269506"; // 管线颜色字典ID
			 List<Map<String, Object>> dictItemList = queryDictItemsByDictId(dictId);
			 
			 for (Map<String, Object> dictItem : dictItemList) {
				 String itemText = (String) dictItem.get("itemText");
				 String itemColor = (String) dictItem.get("itemColor");
				 if (oConvertUtils.isNotEmpty(itemText) && oConvertUtils.isNotEmpty(itemColor)) {
					 colorTextToColorMap.put(itemText, itemColor);
				 }
			 }
		 } catch (Exception e) {
			 log.error("查询管线颜色字典失败", e);
		 }
		 
		 // 处理路径数据并设置颜色
		 final Map<String, String> finalColorMap = colorTextToColorMap;
		 pageList.forEach(i->{
			 List<PathList> pathListList =new ArrayList<>();
			 list.forEach(j->{
				 if (i.getId().equals(j.getLineInfoId())){
					 PathList pathList = new PathList();
					 BeanUtils.copyProperties(j,pathList);
					 pathListList.add(pathList);
				 }
			 });
			 i.setPath(pathListList);
			 
			 // 根据 pipeColor 字段（存储的是 itemText）匹配 itemColor
			 if (oConvertUtils.isNotEmpty(i.getPipeColor())) {
				 String itemColor = finalColorMap.get(i.getPipeColor());
				 if (oConvertUtils.isNotEmpty(itemColor)) {
					 i.setPipeColor(itemColor);
				 }
			 }
		 });
		 return Result.OK(pageList);
	 }

	 /**
	 *   添加
	 *
	 * @param pipeLineInfo
	 * @return
	 */
	@AutoLog(value = "pipe_line_info-添加")
	@Operation(summary="pipe_line_info-添加")
	@RequiresPermissions("pipeline:pipe_line_info:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody PipeLineInfo pipeLineInfo) {
		// 检查管线名称是否已存在
		if (pipeLineInfoService.checkPipelineNameExists(pipeLineInfo.getPipelineName(), null)) {
			return Result.error("管线名称已存在，请使用其他名称！");
		}
		pipeLineInfoService.add(pipeLineInfo);

		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param pipeLineInfo
	 * @return
	 */
	@AutoLog(value = "pipe_line_info-编辑")
	@Operation(summary="pipe_line_info-编辑")
	@RequiresPermissions("pipeline:pipe_line_info:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody PipeLineInfo pipeLineInfo) {
		// 检查管线名称是否已存在（排除当前记录）
		if (pipeLineInfoService.checkPipelineNameExists(pipeLineInfo.getPipelineName(), pipeLineInfo.getId())) {
			return Result.error("管线名称已存在，请使用其他名称！");
		}
		pipeLineInfoService.edit(pipeLineInfo);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "pipe_line_info-通过id删除")
	@Operation(summary="pipe_line_info-通过id删除")
	@RequiresPermissions("pipeline:pipe_line_info:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		pipeLineInfoService.delete(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "pipe_line_info-批量删除")
	@Operation(summary="pipe_line_info-批量删除")
	@RequiresPermissions("pipeline:pipe_line_info:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.pipeLineInfoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "pipe_line_info-通过id查询")
	@Operation(summary="pipe_line_info-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<PipeLineInfo> queryById(@RequestParam(name="id",required=true) String id) {
		PipeLineInfo pipeLineInfo = pipeLineInfoService.getById(id);
		List<PipeLinePath> list = pipeLinePathService.list(new LambdaQueryWrapper<PipeLinePath>().eq(PipeLinePath::getLineInfoId, id).orderByAsc(PipeLinePath::getSort));
		if (!list.isEmpty()){
			List<PathList> pathLists= new ArrayList<>();
			list.forEach(i->{
				PathList pathList = new PathList();
				pathList.setLat(i.getLat());
				pathList.setLng(i.getLng());
				pathList.setSort(i.getSort());
				pathLists.add(pathList);
			});
			pipeLineInfo.setPath(pathLists);

		}
		if(pipeLineInfo==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(pipeLineInfo);
	}

	/**
	 * 导入GeoJSON文件并创建管线信息
	 *
	 * @param file GeoJSON文件
	 * @param fileName 文件名（不包含扩展名）
	 * @return
	 */
	@Operation(summary="pipe_line_info-导入GeoJSON文件")
	@PostMapping(value = "/importGeoJson")
	public Result<String> importGeoJson(@RequestParam("file") MultipartFile file, 
									   @RequestParam("fileName") String fileName) {
		try {
			// 读取文件内容
			String content = new String(file.getBytes(), "UTF-8");
			JSONObject geoJson = JSON.parseObject(content);
			

			
			JSONArray features = geoJson.getJSONArray("features");
			if (features == null || features.isEmpty()) {
				return Result.error("文件中没有找到有效的Feature数据！");
			}
			
			int successCount = 0;
			int totalCount = features.size();
			
			for (int i = 0; i < features.size(); i++) {
				JSONObject feature = features.getJSONObject(i);
				JSONObject geometry = feature.getJSONObject("geometry");
				

				
				JSONArray coordinates = geometry.getJSONArray("coordinates");
				if (coordinates == null || coordinates.isEmpty()) {
					log.warn("跳过没有坐标数据的Feature: {}", i);
					continue;
				}
				
				// 处理坐标数据 - 支持多层嵌套结构
				JSONArray actualCoordinates = coordinates;
				
				// 如果第一层是数组，说明是多线段结构，取第一个线段
				if (coordinates.size() > 0 && coordinates.get(0) instanceof JSONArray) {
					JSONArray firstLineString = coordinates.getJSONArray(0);
					if (firstLineString.size() > 0 && firstLineString.get(0) instanceof JSONArray) {
						// 这是MultiLineString结构，取第一个LineString
						actualCoordinates = firstLineString;
					} else {
						// 这是LineString结构
						actualCoordinates = firstLineString;
					}
				}
				
				if (actualCoordinates.isEmpty()) {
					log.warn("跳过没有有效坐标数据的Feature: {}", i);
					continue;
				}
				
				// 创建管线信息
				PipeLineInfo pipeLineInfo = new PipeLineInfo();
				String idStr = IdUtil.getSnowflakeNextIdStr();
				pipeLineInfo.setId(idStr);
				pipeLineInfo.setPipelineName(fileName + (i + 1)); // 管线名称：文件名+序号
				pipeLineInfo.setPipelineType("1"); // 默认管线类型
				pipeLineInfo.setRegion("370113"); // 默认行政区划
//				pipeLineInfo.setLayingTime(new Date());
				
				// 提取CAD属性信息
				JSONObject properties = feature.getJSONObject("properties");
				if (properties != null) {
					// 设置管径（从线宽推算，假设线宽单位是mm）
					Double lineWidth = properties.getDoubleValue("LineWidth");
//					if (lineWidth != null && lineWidth > 0) {
//						pipeLineInfo.setDiameter(new BigDecimal(lineWidth));
//					}
					
					// 设置高程
					Double elevation = properties.getDoubleValue("Elevation");
					if (elevation != null) {
						pipeLineInfo.setStartElevation(new BigDecimal(elevation));
						pipeLineInfo.setEndElevation(new BigDecimal(elevation));
					}
					
					// 根据图层设置管线类型（可选）
					String layer = properties.getString("Layer");
					if (layer != null) {
						// 可以根据实际业务需求设置不同的管线类型
						// 这里只是示例，您可以根据实际图层名称来设置
						log.info("管线图层: {}", layer);
					}
				}

				// 设置起点和终点坐标
				if (actualCoordinates.size() > 0) {
					JSONArray startCoord = actualCoordinates.getJSONArray(0);
					JSONArray endCoord = actualCoordinates.getJSONArray(actualCoordinates.size() - 1);
					
					pipeLineInfo.setStartLng(new BigDecimal(startCoord.getString(0)));
					pipeLineInfo.setStartLat(new BigDecimal(startCoord.getString(1)));

					pipeLineInfo.setEndLng(new BigDecimal(endCoord.getString(0)));
					pipeLineInfo.setEndLat(new BigDecimal(endCoord.getString(1)));
					
					// 计算实际路径长度（所有分段距离的总和）
					double totalPathLength = calculatePathLength(actualCoordinates);
					pipeLineInfo.setLength(new BigDecimal(totalPathLength)); // 设置管线长度（米）
					
					// 同时计算直线距离作为参考
					double straightLineDistance = calculateDistance(
						startCoord.getDoubleValue(1), startCoord.getDoubleValue(0), // 起点纬度、经度
						endCoord.getDoubleValue(1), endCoord.getDoubleValue(0)      // 终点纬度、经度
					);
					log.info("管线 {} 实际路径长度: {:.2f}米, 直线距离: {:.2f}米", 
						pipeLineInfo.getId(), totalPathLength, straightLineDistance);
				}
				
				// 保存管线信息
				pipeLineInfoService.add(pipeLineInfo);
				
				// 创建路径点信息
				List<PipeLinePath> pathList = new ArrayList<>();
				for (int j = 0; j < actualCoordinates.size(); j++) {
					JSONArray coord = actualCoordinates.getJSONArray(j);
					
					PipeLinePath path = new PipeLinePath();
					path.setId(IdUtil.getSnowflakeNextIdStr()); // 设置主键ID
					path.setLineInfoId(pipeLineInfo.getId());
					path.setLng(new BigDecimal(coord.getString(0)));
					path.setLat(new BigDecimal(coord.getString(1)));
					path.setSort(String.valueOf(j + 1)); // 排序字段
					
					pathList.add(path);
				}
				
				// 批量保存路径点
				if (!pathList.isEmpty()) {
					boolean saveResult = pipeLinePathService.saveBatch(pathList);
					log.info("管线 {} 的 {} 个路径点保存{}", pipeLineInfo.getId(), pathList.size(), saveResult ? "成功" : "失败");
				}
				
				successCount++;
			}
			
			return Result.OK(String.format("成功导入 %d 条管线数据，共处理 %d 条记录", successCount, totalCount));
			
		} catch (Exception e) {
			log.error("导入GeoJSON文件失败", e);
			return Result.error("导入失败：" + e.getMessage());
		}
	}

	/**
	 * 导入GeoJSON文件并创建管线信息（支持Color字段，处理投影坐标系和MultiLineString）
	 *
	 * @param file GeoJSON文件
	 * @param fileName 文件名（不包含扩展名）
	 * @return
	 */
	@Operation(summary="pipe_line_info-导入GeoJSON文件（支持Color字段）")
	@PostMapping(value = "/importGeoJsonWithColor")
	public Result<String> importGeoJsonWithColor(@RequestParam("file") MultipartFile file, 
									   @RequestParam("fileName") String fileName) {
		try {
			// 读取文件内容
			String content = new String(file.getBytes(), "UTF-8");
			JSONObject geoJson = JSON.parseObject(content);
			
			// 检测坐标系类型
			String crsName = null;
			JSONObject crs = geoJson.getJSONObject("crs");
			if (crs != null) {
				JSONObject crsProperties = crs.getJSONObject("properties");
				if (crsProperties != null) {
					crsName = crsProperties.getString("name");
				}
			}
			boolean isWGS84 = "EPSG:4326".equals(crsName) || crsName == null; // 默认WGS84
			boolean isProjected = "EPSG:4548".equals(crsName); // 投影坐标系
			
			JSONArray features = geoJson.getJSONArray("features");
			if (features == null || features.isEmpty()) {
				return Result.error("文件中没有找到有效的Feature数据！");
			}
			
			int successCount = 0;
			int totalCount = features.size();
			
			for (int i = 0; i < features.size(); i++) {
				JSONObject feature = features.getJSONObject(i);
				JSONObject geometry = feature.getJSONObject("geometry");
				String geometryType = geometry.getString("type");
				
				JSONArray coordinates = geometry.getJSONArray("coordinates");
				if (coordinates == null || coordinates.isEmpty()) {
					log.warn("跳过没有坐标数据的Feature: {}", i);
					continue;
				}
				
				// 提取CAD属性信息（在循环外提取，因为可能被多个线段共享）
				JSONObject properties = feature.getJSONObject("properties");
				Integer color = null;
				Double elevationFromProperties = null;
				if (properties != null) {
					color = properties.getInteger("Color");
					elevationFromProperties = properties.getDoubleValue("Elevation");
				}
				
				// 处理MultiLineString：为每个线段创建一条管线
				if ("MultiLineString".equals(geometryType)) {
					for (int segmentIdx = 0; segmentIdx < coordinates.size(); segmentIdx++) {
						JSONArray lineString = coordinates.getJSONArray(segmentIdx);
						if (lineString == null || lineString.isEmpty()) {
							continue;
						}
						
						// 处理单个线段
						PipeLineInfo pipeLineInfo = processLineString(lineString, fileName, i, segmentIdx, 
								color, elevationFromProperties, properties, isWGS84, isProjected);
						
						if (pipeLineInfo != null) {
							pipeLineInfoService.add(pipeLineInfo);
							savePathPoints(pipeLineInfo.getId(), lineString, isProjected);
							successCount++;
						}
					}
				} else if ("LineString".equals(geometryType)) {
					// 处理单个LineString
					PipeLineInfo pipeLineInfo = processLineString(coordinates, fileName, i, 0, 
							color, elevationFromProperties, properties, isWGS84, isProjected);
					
					if (pipeLineInfo != null) {
						pipeLineInfoService.add(pipeLineInfo);
						savePathPoints(pipeLineInfo.getId(), coordinates, isProjected);
						successCount++;
					}
				} else {
					log.warn("不支持的几何类型: {}, Feature: {}", geometryType, i);
				}
			}
			
			return Result.OK(String.format("成功导入 %d 条管线数据，共处理 %d 条记录", successCount, totalCount));
			
		} catch (Exception e) {
			log.error("导入GeoJSON文件失败", e);
			return Result.error("导入失败：" + e.getMessage());
		}
	}
	
	/**
	 * 处理LineString坐标数据，创建管线信息
	 */
	private PipeLineInfo processLineString(JSONArray coordinates, String fileName, int featureIndex, 
			int segmentIndex, Integer color, Double elevationFromProperties, JSONObject properties, 
			boolean isWGS84, boolean isProjected) {
		if (coordinates == null || coordinates.isEmpty()) {
			return null;
		}
		
		// 创建管线信息
		PipeLineInfo pipeLineInfo = new PipeLineInfo();
		String idStr = IdUtil.getSnowflakeNextIdStr();
		pipeLineInfo.setId(idStr);
		
		// 生成管线名称：如果是MultiLineString，添加线段序号
		if (segmentIndex > 0) {
			pipeLineInfo.setPipelineName(fileName + (featureIndex + 1) + "-" + (segmentIndex + 1));
		} else {
			pipeLineInfo.setPipelineName(fileName + (featureIndex + 1));
		}
		
		pipeLineInfo.setPipelineType("1"); // 默认管线类型
		pipeLineInfo.setRegion("370113"); // 默认行政区划
		
		// 设置Color字段
		if (color != null) {
			pipeLineInfo.setPipeColor(String.valueOf(color));
		}
		
		// 处理坐标数据
		JSONArray startCoord = coordinates.getJSONArray(0);
		JSONArray endCoord = coordinates.getJSONArray(coordinates.size() - 1);
		
		// 提取坐标值（支持 [x, y, z, null] 格式）
		double startX = startCoord.getDoubleValue(0);
		double startY = startCoord.getDoubleValue(1);
		double endX = endCoord.getDoubleValue(0);
		double endY = endCoord.getDoubleValue(1);
		
		// 如果是投影坐标，转换为经纬度
		double startLng, startLat, endLng, endLat;
			// 已经是经纬度坐标，直接使用
			startLng = startX;
			startLat = startY;
			endLng = endX;
			endLat = endY;
		pipeLineInfo.setStartLng(new BigDecimal(startLng));
		pipeLineInfo.setStartLat(new BigDecimal(startLat));
		pipeLineInfo.setEndLng(new BigDecimal(endLng));
		pipeLineInfo.setEndLat(new BigDecimal(endLat));
		
		// 提取高程：优先使用坐标中的第三个值，其次使用properties中的Elevation
		Double startElevation = null;
		Double endElevation = null;
		
		if (startCoord.size() > 2 && startCoord.get(2) != null) {
			Object zValue = startCoord.get(2);
			if (zValue instanceof Number) {
				startElevation = ((Number) zValue).doubleValue();
			}
		}
		if (endCoord.size() > 2 && endCoord.get(2) != null) {
			Object zValue = endCoord.get(2);
			if (zValue instanceof Number) {
				endElevation = ((Number) zValue).doubleValue();
			}
		}
		
		// 如果坐标中没有高程，使用properties中的Elevation
		if (startElevation == null && elevationFromProperties != null) {
			startElevation = elevationFromProperties;
		}
		if (endElevation == null && elevationFromProperties != null) {
			endElevation = elevationFromProperties;
		}
		
		if (startElevation != null) {
			pipeLineInfo.setStartElevation(new BigDecimal(startElevation));
		}
		if (endElevation != null) {
			pipeLineInfo.setEndElevation(new BigDecimal(endElevation));
		}
		
		// 计算路径长度：WGS84使用Haversine公式，投影坐标系使用欧几里得距离
		// 注意：如果已转换为经纬度，使用Haversine公式；否则使用欧几里得距离
		double totalPathLength;
			// 经纬度坐标：直接使用Haversine公式
			totalPathLength = calculatePathLength(coordinates);
		pipeLineInfo.setLength(new BigDecimal(totalPathLength));
		
		log.info("管线 {} 路径长度: {:.2f}米", pipeLineInfo.getId(), totalPathLength);
		
		return pipeLineInfo;
	}
	
	/**
	 * 保存路径点信息
	 */
	private void savePathPoints(String lineInfoId, JSONArray coordinates, boolean isProjected) {
		List<PipeLinePath> pathList = new ArrayList<>();
		for (int j = 0; j < coordinates.size(); j++) {
			JSONArray coord = coordinates.getJSONArray(j);
			double x = coord.getDoubleValue(0);
			double y = coord.getDoubleValue(1);
			

			
			PipeLinePath path = new PipeLinePath();
			path.setId(IdUtil.getSnowflakeNextIdStr());
			path.setLineInfoId(lineInfoId);
			path.setLng(new BigDecimal(x));
			path.setLat(new BigDecimal(y));
			path.setSort(String.valueOf(j + 1));
			
			pathList.add(path);
		}
		
		if (!pathList.isEmpty()) {
			boolean saveResult = pipeLinePathService.saveBatch(pathList);
			log.info("管线 {} 的 {} 个路径点保存{}", lineInfoId, pathList.size(), saveResult ? "成功" : "失败");
		}
	}
	
	/**
	 * 计算投影坐标系下的路径长度（欧几里得距离）
	 * @param coordinates 坐标数组
	 * @return 总长度（米）
	 */
	private static double calculateEuclideanPathLength(JSONArray coordinates) {
		double totalLength = 0.0;
		
		for (int i = 0; i < coordinates.size() - 1; i++) {
			JSONArray current = coordinates.getJSONArray(i);
			JSONArray next = coordinates.getJSONArray(i + 1);
			
			double x1 = current.getDoubleValue(0);
			double y1 = current.getDoubleValue(1);
			double x2 = next.getDoubleValue(0);
			double y2 = next.getDoubleValue(1);
			
			// 欧几里得距离
			double segmentLength = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
			totalLength += segmentLength;
		}
		
		return totalLength;
	}
	


    /**
     * 导出excel
    *
    * @param request
    * @param pipeLineInfo
    */
    @RequiresPermissions("pipeline:pipe_line_info:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PipeLineInfo pipeLineInfo) {
        return super.exportXls(request, pipeLineInfo, PipeLineInfo.class, "pipe_line_info");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("pipeline:pipe_line_info:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, PipeLineInfo.class);
    }

    /**
     * 使用Haversine公式计算两点间的距离（单位：米）
     * @param lat1 第一个点的纬度
     * @param lng1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lng2 第二个点的经度
     * @return 距离（米）
     */
    private static double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        final int R = 6371000; // 地球半径（米）
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lngDistance = Math.toRadians(lng2 - lng1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lngDistance / 2) * Math.sin(lngDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }

    /**
     * 计算多点路径的总长度（单位：米）
     * @param coordinates 坐标数组
     * @return 总长度（米）
     */
    private static double calculatePathLength(JSONArray coordinates) {
        double totalLength = 0.0;
        
        for (int i = 0; i < coordinates.size() - 1; i++) {
            JSONArray current = coordinates.getJSONArray(i);
            JSONArray next = coordinates.getJSONArray(i + 1);
            
            double segmentLength = calculateDistance(
                current.getDoubleValue(1), current.getDoubleValue(0), // 当前点纬度、经度
                next.getDoubleValue(1), next.getDoubleValue(0)        // 下一点纬度、经度
            );
            
            totalLength += segmentLength;
        }
        
        return totalLength;
    }

    /**
     * 统计不同管径的管网长度
     * 按字典值直接分组统计各管径的总长度
     * 管径字典：DN-20, DN-40, DN-60, DN-80, DN-100, DN-120
     *
     * @return 各管径的管网总长度（单位：米）
     */
    @Operation(summary = "运管驾驶舱-一张图/工程&管网-管网长度统计")
    @GetMapping(value = "/statisticsByDiameter")
    public Result<List<Map<String, Object>>> statisticsByDiameter() {
        try {
            // 查询所有管线数据
            List<PipeLineInfo> allPipelines = pipeLineInfoService.list();
            
            // 初始化各管径的长度累加器（使用LinkedHashMap保证顺序）
            Map<String, BigDecimal> diameterLengthMap = new LinkedHashMap<>();
            diameterLengthMap.put("DN-20", BigDecimal.ZERO);
            diameterLengthMap.put("DN-40", BigDecimal.ZERO);
            diameterLengthMap.put("DN-60", BigDecimal.ZERO);
            diameterLengthMap.put("DN-80", BigDecimal.ZERO);
            diameterLengthMap.put("DN-100", BigDecimal.ZERO);
            diameterLengthMap.put("DN-120", BigDecimal.ZERO);
            
            // 统计各管径的管网总长度
            for (PipeLineInfo pipeline : allPipelines) {
                String diameter = pipeline.getDiameter();
                BigDecimal length = pipeline.getLength();
                
                // 如果管径或长度为空，跳过
                if (diameter == null || diameter.isEmpty() || length == null) {
                    continue;
                }
                
                // 如果该管径在字典中，累加长度
                if (diameterLengthMap.containsKey(diameter)) {
                    BigDecimal currentLength = diameterLengthMap.get(diameter);
                    diameterLengthMap.put(diameter, currentLength.add(length));
                }
            }
            
            // 转换为List<Map>格式返回
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (Map.Entry<String, BigDecimal> entry : diameterLengthMap.entrySet()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("diameterRange", entry.getKey());
                item.put("diameter", entry.getKey());
                
                // 长度转换为千米，保留2位小数
                double lengthValue = entry.getValue().doubleValue() / 1000.0;
                item.put("totalLength", Math.round(lengthValue * 100.0) / 100.0);
                item.put("unit", "KM");
                
                resultList.add(item);
            }
            
            return Result.OK("统计成功", resultList);
            
        } catch (Exception e) {
            log.error("统计管径长度失败", e);
            return Result.error("统计失败：" + e.getMessage());
        }
    }

    /**
     * 统计近五年管网铺设长度
     * 统计铺设年份为近5年的管线总长度，按年份分组
     *
     * @return 近五年各年份的管网铺设总长度（单位：米）
     */
    @Operation(summary = "运管驾驶舱-工程&管网-近五年管网铺设统计")
    @GetMapping(value = "/statisticsByRecentFiveYears")
    public Result<List<Map<String, Object>>> statisticsByRecentFiveYears() {
        try {
            // 获取当前年份
            Calendar calendar = Calendar.getInstance();
            int currentYear = calendar.get(Calendar.YEAR);
            
            // 计算近五年的年份范围
            int startYear = currentYear - 4; // 近5年：当前年份往前推4年
            
            // 初始化近五年的长度累加器（使用LinkedHashMap保证顺序）
            Map<Integer, BigDecimal> yearLengthMap = new LinkedHashMap<>();
            for (int year = startYear; year <= currentYear; year++) {
                yearLengthMap.put(year, BigDecimal.ZERO);
            }
            
            // 查询所有管线数据
            List<PipeLineInfo> allPipelines = pipeLineInfoService.list();
            
            // 统计各年份的管线总长度
            for (PipeLineInfo pipeline : allPipelines) {
                Date layingTime = pipeline.getLayingTime();
                BigDecimal length = pipeline.getLength();
                
                // 如果铺设时间或长度为空，跳过
                if (layingTime == null || length == null) {
                    continue;
                }
                
                // 获取铺设年份
                calendar.setTime(layingTime);
                int layingYear = calendar.get(Calendar.YEAR);
                
                // 如果在近五年范围内，则累加长度
                if (layingYear >= startYear && layingYear <= currentYear) {
                    BigDecimal currentLength = yearLengthMap.get(layingYear);
                    yearLengthMap.put(layingYear, currentLength.add(length));
                }
            }
            
            // 转换为List<Map>格式返回
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (Map.Entry<Integer, BigDecimal> entry : yearLengthMap.entrySet()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("year", entry.getKey());
                item.put("yearDesc", entry.getKey() + "年");
                
                // 长度转换为千米，保留2位小数
                double lengthValue = entry.getValue().doubleValue() / 1000.0;
                item.put("totalLength", Math.round(lengthValue * 100.0) / 100.0);
                item.put("unit", "KM");
                
                resultList.add(item);
            }
            
            return Result.OK("统计成功", resultList);
            
        } catch (Exception e) {
            log.error("统计近五年管网铺设长度失败", e);
            return Result.error("统计失败：" + e.getMessage());
        }
    }

}
