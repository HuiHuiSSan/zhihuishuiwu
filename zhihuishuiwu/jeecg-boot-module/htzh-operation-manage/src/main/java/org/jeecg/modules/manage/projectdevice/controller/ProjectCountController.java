package org.jeecg.modules.manage.projectdevice.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import org.htzh.common.jetlinks.common.entity.*;
import org.htzh.common.jetlinks.common.enums.Aggregation;
import org.htzh.common.jetlinks.iot.controll.DeviceController;
import org.htzh.common.jetlinks.iot.service.DeviceService;
import org.htzh.module.management.devices.entity.ManageDevice;
import org.htzh.module.management.devices.service.IManageDeviceService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.manage.project.entity.ProjectEngineeringType;
import org.jeecg.modules.manage.project.service.IProjectEngineeringTypeService;
import org.jeecg.modules.manage.projectdevice.entity.ProjectDevice;
import org.jeecg.modules.manage.projectdevice.entity.ProjectHistoryQueryParam;
import org.jeecg.modules.manage.projectdevice.service.IProjectDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: chenqp
 * @Description  gis地图工程信息查询
 * @Date: Created in 10:59 2025/8/13
 * @Modifeied By:
 */

@RestController
@RequestMapping("/projectCount")
public class ProjectCountController {

    private static final List<RegionInfo> REGION_LIST = Arrays.asList(
            new RegionInfo("370113001", "文昌街道"),
            new RegionInfo("370113002", "崮云湖街道"),
            new RegionInfo("370113003", "平安街道"),
            new RegionInfo("370113004", "五峰山街道"),
            new RegionInfo("370113005", "归德街道"),
            new RegionInfo("370113006", "张夏街道"),
            new RegionInfo("370113007", "万德街道"),
            new RegionInfo("370113008", "孝里街道"),
            new RegionInfo("370113101", "马山镇"),
            new RegionInfo("370113102", "双泉镇")
    );

    private static final Map<String, RegionInfo> REGION_BY_CODE = REGION_LIST.stream()
            .collect(Collectors.toMap(RegionInfo::getCode, regionInfo -> regionInfo));

    private static final Map<String, RegionInfo> REGION_BY_NAME = REGION_LIST.stream()
            .collect(Collectors.toMap(RegionInfo::getName, regionInfo -> regionInfo));

    @Autowired
    private DeviceController deviceController;
    
    @Autowired
    private IManageDeviceService manageDeviceService;
    
    @Autowired
    private IProjectEngineeringTypeService projectEngineeringTypeService;
    
    @Autowired
    private IProjectDeviceService projectDeviceService;
    
    @Autowired
    private DeviceService deviceService;

    /**
     * 获取所有水厂工程列表
     * @return 所有水厂工程列表（五峰山水厂、西李水厂、赵庄水厂优先显示）
     */
    @Operation(summary = "获取所有水厂工程列表")
    @GetMapping(value = "/getAllWaterPlants")
    public Result<List<Map<String, Object>>> getAllWaterPlants() {
        try {
            // 定义优先显示的水厂名称
            List<String> priorityPlants = Arrays.asList("五峰山水厂", "西李水厂", "赵庄水厂");
            
            // 查询所有水厂工程
            List<ProjectDevice> projectList = projectDeviceService.list(
                    new QueryWrapper<ProjectDevice>().eq("project_type_id", "1973504567890123456"));
            
            if (projectList == null || projectList.isEmpty()) {
                return Result.OK("暂无水厂工程数据", new ArrayList<>());
            }
            
            // 构建返回列表
            List<Map<String, Object>> result = projectList.stream().map(project -> {
                Map<String, Object> projectMap = new HashMap<>();
                projectMap.put("id", project.getId());
                projectMap.put("name", project.getName());
                projectMap.put("projectTypeId", project.getProjectTypeId());
                projectMap.put("region", project.getRegion());
                projectMap.put("lng", project.getLng());
                projectMap.put("lat", project.getLat());
                projectMap.put("isImportant", project.getIsImportant());
                return projectMap;
            }).collect(Collectors.toList());
            
            // 排序：优先显示的水厂排在前面，其他按原顺序
            result.sort((a, b) -> {
                String nameA = (String) a.get("name");
                String nameB = (String) b.get("name");
                int indexA = priorityPlants.indexOf(nameA);
                int indexB = priorityPlants.indexOf(nameB);
                
                // 如果都在优先列表中，按优先列表的顺序排序
                if (indexA >= 0 && indexB >= 0) {
                    return Integer.compare(indexA, indexB);
                }
                // 如果只有A在优先列表中，A排在前面
                if (indexA >= 0) {
                    return -1;
                }
                // 如果只有B在优先列表中，B排在前面
                if (indexB >= 0) {
                    return 1;
                }
                // 如果都不在优先列表中，保持原顺序
                return 0;
            });
            
            return Result.OK("获取水厂工程列表成功", result);
            
        } catch (Exception e) {
            return Result.error("获取水厂工程列表异常：" + e.getMessage());
        }
    }

  /**
 * 查询所有工程信息，按工程类型分层级返回
 * @param projectName 工程名称（模糊查询，可选）
 * @return
 */
@Operation(summary = "查询所有工程信息（按工程类型分层）")
@GetMapping(value = "/getAllProjects")
public Result<List<Map<String, Object>>> getAllProjects(@RequestParam(required = false) String projectName) {
    try {
        // 查询所有工程信息
        QueryWrapper<ProjectDevice> queryWrapper = new QueryWrapper<ProjectDevice>()
                .ne("project_type_id","1981278387657969665");
        
        // 如果传入了工程名称，添加模糊查询条件
        if (projectName != null && !projectName.trim().isEmpty()) {
            queryWrapper.like("name", projectName.trim());
        }
        
        List<ProjectDevice> projectList = projectDeviceService.list(queryWrapper);
        
        // 查询所有工程类型信息，转换为Map便于快速查找
        List<ProjectEngineeringType> projectTypeList = projectEngineeringTypeService.list(new QueryWrapper<ProjectEngineeringType>().ne("id","1981278387657969665"));
        Map<String, ProjectEngineeringType> projectTypeMap = projectTypeList.stream()
                .collect(Collectors.toMap(ProjectEngineeringType::getId, projectType -> projectType, (k1, k2) -> k1));
        
        // 按工程类型ID分组工程
        Map<String, List<ProjectDevice>> projectsByProjectType = projectList.stream()
                .collect(Collectors.groupingBy(project -> 
                    project.getProjectTypeId() != null ? project.getProjectTypeId() : "未分类"));
        
        // 组装分层级返回数据
        List<Map<String, Object>> resultList = new ArrayList<>();
        
        for (Map.Entry<String, List<ProjectDevice>> entry : projectsByProjectType.entrySet()) {
            String projectTypeId = entry.getKey();
            List<ProjectDevice> projects = entry.getValue();
            
            // 获取工程类型信息
            ProjectEngineeringType projectType = projectTypeMap.get(projectTypeId);
            String projectTypeName = projectType != null ? projectType.getName() : "未知工程类型";
            
            // 构建工程类型层级对象
            Map<String, Object> projectTypeNode = new HashMap<>();
            projectTypeNode.put("projectTypeId", projectTypeId);
            projectTypeNode.put("projectTypeName", projectTypeName);
            projectTypeNode.put("projectCount", projects.size()); // 工程数量
            
            // 构建工程列表
            List<Map<String, Object>> projectListForType = projects.stream().map(project -> {
                Map<String, Object> projectMap = new HashMap<>();
                projectMap.put("id", project.getId());
                projectMap.put("projectTypeId", project.getProjectTypeId());
                projectMap.put("name", project.getName());
                projectMap.put("lng", project.getLng());
                projectMap.put("lat", project.getLat());
                projectMap.put("region", project.getRegion());
                projectMap.put("isImportant", project.getIsImportant());
                projectMap.put("createBy", project.getCreateBy());
                projectMap.put("createTime", project.getCreateTime());
                projectMap.put("updateBy", project.getUpdateBy());
                projectMap.put("updateTime", project.getUpdateTime());
                projectMap.put("otherJson", project.getOtherJson());
                return projectMap;
            }).collect(Collectors.toList());
            
            // 将工程列表添加到工程类型节点下
            projectTypeNode.put("projects", projectListForType);
            
            resultList.add(projectTypeNode);
        }
        
        return Result.OK(resultList);
    } catch (Exception e) {
        return Result.error("查询工程信息失败：" + e.getMessage());
    }
}

    /**
     * 根据工程ID查询工程表信息
     * @param id 工程ID
     * @return 工程详细信息
     */
    @Operation(summary = "根据工程ID查询工程信息")
    @GetMapping(value = "/getProjectById")
    public Result<Map<String, Object>> getProjectById(@RequestParam String id) {
        try {
            if (id == null || id.trim().isEmpty()) {
                return Result.error("工程ID不能为空");
            }

            // 查询工程信息
            ProjectDevice project = projectDeviceService.getById(id);
            if (project == null) {
                return Result.error("未找到指定的工程信息");
            }

            // 查询工程类型信息
            ProjectEngineeringType projectType = projectEngineeringTypeService.getById(project.getProjectTypeId());
            
            // 构建设备详细信息
            Map<String, Object> result = new HashMap<>();
            result.put("id", project.getId());
            result.put("projectTypeId", project.getProjectTypeId());
            result.put("projectTypeName", projectType != null ? projectType.getName() : "未知工程类型");
            result.put("name", project.getName());
            result.put("lng", project.getLng());
            result.put("lat", project.getLat());
            result.put("region", project.getRegion());
            result.put("isImportant", project.getIsImportant());
            result.put("createBy", project.getCreateBy());
            result.put("createTime", project.getCreateTime());
            result.put("updateBy", project.getUpdateBy());
            result.put("updateTime", project.getUpdateTime());
            result.put("otherJson", project.getOtherJson());
            result.put("images",project.getImages());



            return Result.OK("获取工程信息成功", result);

        } catch (Exception e) {
            return Result.error("获取工程信息异常：" + e.getMessage());
        }
    }
    /**
     * 根据工程ID获取关联设备的历史数据
     * @param param 查询参数（包含projectId、分页、时间范围等）
     * @return 设备历史数据（包含分页信息）
     */
    @Operation(summary = "根据工程ID获取关联设备历史数据")
    @PostMapping(value = "/getDeviceHistoryByProjectId")
    public Result<Map<String, Object>> getDeviceHistoryByProjectId(
            @RequestBody ProjectHistoryQueryParam param) {
        try {
            Integer pageIndexStart = param.getPageIndex();
            param.setPageIndex(pageIndexStart-1);
            // 从body中获取projectId
            String projectId = param != null ? param.getProjectId() : null;
            
            if (projectId == null || projectId.trim().isEmpty()) {
                return Result.error("工程ID不能为空");
            }

            // 1. 根据工程ID查询工程信息
            ProjectDevice project = projectDeviceService.getById(projectId);
            if (project == null) {
                return Result.error("未找到指定的工程信息");
            }

            // 2. 根据工程ID从设备表查询关联的所有设备
            QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("project_id", projectId);
            List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);
            
            if (deviceList == null || deviceList.isEmpty()) {
                return Result.error("该工程未关联设备");
            }

            // 3. 为每个设备获取历史数据
            List<Map<String, Object>> deviceHistoryList = new ArrayList<>();
            
            // 分页信息（从第一个设备的查询结果中获取）
            Integer pageIndex = 1;
            Integer pageSize = 10;
            Integer total = 0;
            String deviceIds = deviceList.stream()
                    .map(ManageDevice::getDeviceId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(","));
            CommonRequestParam commonRequestParam = new CommonRequestParam();
            Term term = new Term(Term.Type.or, deviceIds, "in", "id");
            commonRequestParam.setTerms(Collections.singletonList(term));
            Result<JSONArray> deviceInfoList = deviceController.getAll(commonRequestParam);
            Map<String, String> deviceMap  =new HashMap<>();
            if (deviceInfoList.isSuccess() && deviceInfoList.getResult() != null) {
                deviceMap = deviceInfoList.getResult()
                        .stream()
                        .filter(Objects::nonNull)
                        .map(obj -> (LinkedHashMap<String, Object>) obj)  // 改为LinkedHashMap
                        .collect(Collectors.toMap(
                                device -> (String) device.get("id"),  // 直接使用get方法
                                device -> {
                                    LinkedHashMap<String, Object> state = (LinkedHashMap<String, Object>) device.get("state");
                                    return state != null ? (String) state.get("text") : "";
                                }
                        ));
            }
            for (ManageDevice device : deviceList) {
                String deviceId = device.getDeviceId();

                // 获取设备的所有属性值
                Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);

                if (!propertiesResult.isSuccess()) {
                    continue; // 如果获取属性失败，跳过该设备
                }

                JSONArray propertiesArray = propertiesResult.getResult();

                // 从属性数组中提取属性名称列表
                List<String> propertyNames = new ArrayList<>();
                if (propertiesArray != null && !propertiesArray.isEmpty()) {
                    for (int i = 0; i < propertiesArray.size(); i++) {
                        JSONObject property = propertiesArray.getJSONObject(i);
                        if (property != null && property.containsKey("property")) {
                            String propertyName = property.getString("property");
                            if (propertyName != null && !propertyName.trim().isEmpty()) {
                                propertyNames.add(propertyName);
                            }
                        }
                    }
                }

                // 获取历史数据并按时间分组
                Map<Long, Map<String, Object>> timeGroupedData = new LinkedHashMap<>();

                // 为每个属性获取历史数据
                for (String propertyName : propertyNames) {
                    try {
                        Result<JSONObject> historyResult = deviceController.getPropertyHisById(
                                deviceId, propertyName, param);

                        if (historyResult.isSuccess()) {
                            JSONObject historyData = historyResult.getResult();
                            if (historyData != null && historyData.containsKey("data")) {
                                // 获取分页信息（只取第一个设备的分页信息）
                                if (deviceHistoryList.isEmpty() && pageIndex == 1 && total == 0) {
                                    pageIndex = historyData.getInteger("pageIndex");
                                    pageSize = historyData.getInteger("pageSize");
                                    total = historyData.getInteger("total");
                                }
                                if (total ==0){
                                    total+=historyData.getInteger("total");
                                }
                                
                                JSONArray dataArray = historyData.getJSONArray("data");

                                // 遍历历史数据数组，按时间分组
                                for (int i = 0; i < dataArray.size(); i++) {
                                    JSONObject historyItem = dataArray.getJSONObject(i);
                                    if (historyItem != null) {
                                        Long timestamp = historyItem.getLong("timestamp");

                                        // 获取或创建该时间点的数据记录
                                        Map<String, Object> timeRecord = timeGroupedData.computeIfAbsent(timestamp, k -> {
                                            Map<String, Object> record = new HashMap<>();
                                            record.put("timestamp", timestamp);
                                            record.put("timeStr", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(timestamp)));
                                            record.put("properties", new LinkedHashMap<String, Object>());
                                            return record;
                                        });

                                        // 添加属性数据
                                        @SuppressWarnings("unchecked")
                                        Map<String, Object> properties = (Map<String, Object>) timeRecord.get("properties");
                                        Map<String, Object> propertyData = new HashMap<>();
                                        String propertyNameString ="";
                                        if (historyItem.containsKey("unit")){
                                            propertyNameString =historyItem.getString("propertyName")+"("+historyItem.getString("unit")+")";
                                        }else {
                                            propertyNameString =historyItem.getString("propertyName");
                                        }
                                        propertyData.put("propertyName", propertyNameString);
                                        String valueString ="";
                                        if (historyItem.containsKey("numberValue")){
                                            valueString= historyItem.getString("numberValue");
                                        }else {
                                            valueString= historyItem.getString("formatValue");

                                        }
                                        String propertyCode = historyItem.getString("property");
                                        String originalPropertyName = historyItem.getString("propertyName");
                                        // 特殊处理运行状态和故障状态（同时判断属性代码和属性名称）
                                        if ("variable12".equals(propertyCode) && "运行状态".equals(originalPropertyName)) {
                                            // 运行状态：1为正常，其他为异常
                                            if ("1".equals(valueString)) {
                                                valueString = "正常";
                                            } else {
                                                valueString = "异常";
                                            }
                                        } else if ("variable13".equals(propertyCode) && "故障状态".equals(originalPropertyName)) {
                                            // 故障状态：0为正常，其他为故障
                                            if ("0".equals(valueString)) {
                                                valueString = "正常";
                                            } else {
                                                valueString = "故障";
                                            }
                                        }
                                        propertyData.put("formatValue",valueString );
                                        propertyData.put("propertyCode", propertyCode);

                                        properties.put(propertyName, propertyData);
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        // 异常处理，不影响其他属性
                    }
                }

                // 对每个时间点的属性进行排序：包含关键字的属性排在前面
                // 注意：使用contains方法进行部分匹配，例如"进出口压力"会匹配到"压力"关键字
                String[] priorityKeywords = {"流量", "压力", "水质", "余氯", "液位", "浊度"};
                for (Map<String, Object> timeRecord : timeGroupedData.values()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> properties = (Map<String, Object>) timeRecord.get("properties");
                    if (properties != null && !properties.isEmpty()) {
                        // 将properties转换为List并按优先级排序
                        List<Map.Entry<String, Object>> sortedEntries = new ArrayList<>(properties.entrySet());
                        sortedEntries.sort((entry1, entry2) -> {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> data1 = (Map<String, Object>) entry1.getValue();
                            @SuppressWarnings("unchecked")
                            Map<String, Object> data2 = (Map<String, Object>) entry2.getValue();
                            
                            String name1 = (String) data1.get("propertyName");
                            String name2 = (String) data2.get("propertyName");
                            
                            if (name1 == null) name1 = "";
                            if (name2 == null) name2 = "";
                            
                            // 检查是否包含关键字（使用contains进行部分匹配，支持如"进出口压力"匹配"压力"）
                            boolean containsKeyword1 = checkContainsKeyword(name1, priorityKeywords);
                            boolean containsKeyword2 = checkContainsKeyword(name2, priorityKeywords);
                            
                            // 如果都包含关键字或都不包含，保持原有顺序
                            if (containsKeyword1 && !containsKeyword2) {
                                return -1; // entry1排在前面
                            } else if (!containsKeyword1 && containsKeyword2) {
                                return 1;  // entry2排在前面
                            } else {
                                return 0; // 保持原有顺序
                            }
                        });
                        
                        // 重新构建有序的LinkedHashMap
                        Map<String, Object> sortedProperties = new LinkedHashMap<>();
                        for (Map.Entry<String, Object> entry : sortedEntries) {
                            sortedProperties.put(entry.getKey(), entry.getValue());
                        }
                        
                        timeRecord.put("properties", sortedProperties);
                    }
                }
                
                // 转换为列表并按时间排序
                List<Map<String, Object>> timeDataList = new ArrayList<>(timeGroupedData.values());
                timeDataList.sort((a, b) -> {
                    Long timestampA = (Long) a.get("timestamp");
                    Long timestampB = (Long) b.get("timestamp");
                    return timestampB.compareTo(timestampA); // 降序排列
                });


                // 构建该设备的历史数据对象
                Map<String, Object> deviceHistory = new HashMap<>();
                deviceHistory.put("deviceId", deviceId);
                deviceHistory.put("deviceName", device.getDeviceName());
                String stateText = deviceMap.get(deviceId);

                if (stateText != null) {
                    deviceHistory.put("onlineStatus",stateText);

                } else {
                    deviceHistory.put("onlineStatus","离线");

                }
                deviceHistory.put("data", timeDataList);
                
                deviceHistoryList.add(deviceHistory);
            }

            // 4. 添加工程信息和分页信息到结果中
            Map<String, Object> result = new HashMap<>();
            result.put("projectId", projectId);
            result.put("projectName", project.getName());
            result.put("deviceCount", deviceList.size());
            result.put("pageIndex", pageIndexStart);
            result.put("pageSize", pageSize);
            result.put("total", total);
            result.put("devices", deviceHistoryList);

            return Result.OK("获取设备历史数据成功", result);

        } catch (Exception e) {
            return Result.error("获取设备历史数据异常：" + e.getMessage());
        }
    }
    
    /**
     * 根据工程ID获取设备瞬时流量聚合值
     * @param projectId 工程ID
     * @return 设备瞬时流量聚合数据（当天平均值）
     */
    @Operation(summary = "根据工程ID获取设备瞬时流量历史数据")
    @GetMapping(value = "/getDeviceFlowAggByProjectId")
    public Result<Map<String, Object>> getDeviceFlowAggByProjectId(@RequestParam String projectId) {
        try {
            // 获取当天的日期范围
            LocalDate today = LocalDate.now();
            String projectName = "未知工程";
            List<String> deviceNames = new ArrayList<>();
            List<Map<String, Object>> timeSeriesData = new ArrayList<>();
            
            if (projectId == null || projectId.trim().isEmpty()) {
                // 返回默认值
                Map<String, Object> result = new HashMap<>();
                result.put("projectId", projectId);
                result.put("projectName", projectName);
                result.put("queryDate", today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                result.put("deviceCount", 0);
                result.put("deviceNames", deviceNames);
                result.put("timeSeriesData", timeSeriesData);
                return Result.OK("获取设备瞬时流量历史数据成功", result);
            }

            // 1. 根据工程ID查询工程信息
            ProjectDevice project = projectDeviceService.getById(projectId);
            if (project != null) {
                projectName = project.getName();
            }

            // 2. 根据工程ID从设备表查询关联的所有设备
            QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("project_id", projectId);
            List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);
            
            if (deviceList == null || deviceList.isEmpty()) {
                // 返回默认值
                Map<String, Object> result = new HashMap<>();
                result.put("projectId", projectId);
                result.put("projectName", projectName);
                result.put("queryDate", today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                result.put("deviceCount", 0);
                result.put("deviceNames", deviceNames);
                result.put("timeSeriesData", timeSeriesData);
                return Result.OK("获取设备瞬时流量历史数据成功", result);
            }

            // 3. 获取当天的日期范围
            long todayStartTimestamp = today.atStartOfDay().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000;
            long todayEndTimestamp = today.plusDays(1).atStartOfDay().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000;

            // 4. 准备时间范围查询参数
            ProjectHistoryQueryParam param = new ProjectHistoryQueryParam();
            param.setPageIndex(0);
            param.setPageSize(10000); // 设置足够大的页面大小以获取所有数据
            
            // 设置时间范围条件
            List<Term> timeTerms = new ArrayList<>();
            Term startTimeTerm = new Term(Term.Type.and, todayStartTimestamp, "gte", "timestamp");
            Term endTimeTerm = new Term(Term.Type.and, todayEndTimestamp, "lte", "timestamp");
            timeTerms.add(startTimeTerm);
            timeTerms.add(endTimeTerm);
            param.setTerms(timeTerms);
            
            // 按时间分组存储所有设备的数据
            Map<Long, Map<String, Object>> timeGroupedData = new LinkedHashMap<>();
            
            // 遍历所有设备
            for (ManageDevice device : deviceList) {
                String deviceId = device.getDeviceId();
                deviceNames.add(device.getDeviceName());
                
                // 先获取设备的所有属性
                Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);
                
                if (!propertiesResult.isSuccess() || propertiesResult.getResult() == null) {
                    continue; // 跳过无法获取属性的设备
                }
                
                JSONArray propertiesArray = propertiesResult.getResult();
                
                // 从属性数组中筛选出瞬时流量属性，优先选择"出口瞬时流量"
                List<String> flowProperties = new ArrayList<>();
                String preferredProperty = null; // 优先选择的属性代码（出口瞬时流量）
                String firstProperty = null; // 第一个找到的瞬时流量属性代码
                
                if (propertiesArray != null && !propertiesArray.isEmpty()) {
                    for (int i = 0; i < propertiesArray.size(); i++) {
                        com.alibaba.fastjson.JSONObject property = propertiesArray.getJSONObject(i);
                        if (property != null && property.containsKey("propertyName") && property.containsKey("property")) {
                            String propertyName = property.getString("propertyName");
                            String propertyCode = property.getString("property");
                            
                            // 检查属性名称中是否包含"瞬时流量"
                            if (propertyName != null && propertyName.contains("瞬时流量")) {
                                if (firstProperty == null) {
                                    firstProperty = propertyCode; // 记录第一个找到的
                                }
                                // 优先选择"出口瞬时流量"
                                if (propertyName.contains("出口瞬时流量")) {
                                    preferredProperty = propertyCode;
                                }
                                flowProperties.add(propertyCode);
                            }
                        }
                    }
                }
                
                // 如果没有找到流量属性，跳过该设备
                if (flowProperties.isEmpty()) {
                    continue;
                }
                
                // 如果有优先属性，只使用优先属性；否则使用第一个找到的属性
                if (preferredProperty != null) {
                    flowProperties.clear();
                    flowProperties.add(preferredProperty);
                } else if (firstProperty != null && flowProperties.size() > 1) {
                    flowProperties.clear();
                    flowProperties.add(firstProperty);
                }
                
                // 为每个流量属性获取历史数据
                for (String flowProperty : flowProperties) {
                    try {
                        Result<JSONObject> historyResult = deviceController.getPropertyHisById(deviceId, flowProperty, param);
                        
                        if (historyResult.isSuccess()) {
                            JSONObject historyData = historyResult.getResult();
                            if (historyData != null && historyData.containsKey("data")) {
                                JSONArray dataArray = historyData.getJSONArray("data");
                                
                                // 遍历历史数据数组，按时间分组
                                for (int i = 0; i < dataArray.size(); i++) {
                                    JSONObject historyItem = dataArray.getJSONObject(i);
                                    if (historyItem != null) {
                                        Long timestamp = historyItem.getLong("timestamp");
                                        
                                        // 获取或创建该时间点的数据记录
                                        Map<String, Object> timeRecord = timeGroupedData.computeIfAbsent(timestamp, k -> {
                                            Map<String, Object> record = new HashMap<>();
                                            record.put("timestamp", timestamp);
                                            record.put("timeStr", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(timestamp)));
                                            record.put("totalFlow", 0.0);
                                            return record;
                                        });
                                        
                                        // 获取属性值
                                        Object value = historyItem.get("numberValue");
                                        if (value == null) {
                                            value = historyItem.get("formatValue");
                                        }
                                        
                                        // 累加到总流量（所有设备的流量累加）
                                        if (value != null) {
                                            try {
                                                double doubleValue = Double.parseDouble(value.toString());
                                                double currentTotal = (Double) timeRecord.get("totalFlow");
                                                timeRecord.put("totalFlow", currentTotal + doubleValue);
                                            } catch (NumberFormatException e) {
                                                // 如果转换失败，忽略该值
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("获取设备 " + deviceId + " 属性 " + flowProperty + " 历史数据失败: " + e.getMessage());
                    }
                }
            }
            
            // 5. 将按时间分组的数据转换为列表，并按时间正序排序
            timeSeriesData = new ArrayList<>(timeGroupedData.values());
            timeSeriesData.sort((a, b) -> {
                Long timestampA = (Long) a.get("timestamp");
                Long timestampB = (Long) b.get("timestamp");
                return timestampA.compareTo(timestampB);
            });

            // 6. 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("projectId", projectId);
            result.put("projectName", projectName);
            result.put("queryDate", today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            result.put("deviceCount", deviceList != null ? deviceList.size() : 0);
            result.put("deviceNames", deviceNames);
            result.put("timeSeriesData", timeSeriesData);

            return Result.OK("获取设备瞬时流量历史数据成功", result);

        } catch (Exception e) {
            e.printStackTrace();
            // 异常时也返回默认值
            LocalDate today = LocalDate.now();
            Map<String, Object> result = new HashMap<>();
            result.put("projectId", projectId);
            result.put("projectName", "未知工程");
            result.put("queryDate", today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            result.put("deviceCount", 0);
            result.put("deviceNames", new ArrayList<>());
            result.put("timeSeriesData", new ArrayList<>());
            return Result.OK("获取设备瞬时流量历史数据成功", result);
        }
    }
    /**
     * 生成默认的时间序列数据（24小时，每小时一条）
     * @param flowProperties 流量属性列表，如果为空则使用默认的liu_liang1_2和liu_liang2_2
     * @return 默认的时间序列数据列表
     */
    private List<Map<String, Object>> generateDefaultTimeSeriesData(List<String> flowProperties) {
        List<Map<String, Object>> timeSeriesData = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        // 如果没有流量属性，使用默认的两个属性
        if (flowProperties == null || flowProperties.isEmpty()) {
            flowProperties = Arrays.asList("liu_liang1_2", "liu_liang2_2");
        }
        
        // 生成24小时的数据，从今天的00:00开始，往前推24小时
        // 格式：今天的00:00, 昨天的23:00, 22:00, ..., 01:00
        for (int i = 0; i < 24; i++) {
            Map<String, Object> timeData = new HashMap<>();
            java.time.LocalDateTime dateTime;
            
            if (i == 0) {
                // 第一条是今天的00:00
                dateTime = today.atTime(0, 0);
            } else {
                // 其他的是昨天的23:00往前推
                dateTime = today.minusDays(1).atTime(24 - i, 0);
            }
            
            String timestamp = dateTime.format(formatter);
            timeData.put("timestamp", timestamp);
            timeData.put("totalFlow", 0.0);
            
            // 为每个流量属性设置值
            // 根据用户提供的数据格式：
            // - 今天的00:00 -> null
            // - 昨天的09:00及之前 -> 0.0
            // - 昨天的09:00之后 -> null
            for (String flowProperty : flowProperties) {
                boolean isToday = dateTime.toLocalDate().equals(today);
                int hour = dateTime.getHour();
                
                if (isToday || hour >= 9) {
                    // 今天的时间或昨天09:00之后，设置为null
                    timeData.put(flowProperty, null);
                } else {
                    // 昨天09:00之前，设置为0.0
                    timeData.put(flowProperty, 0.0);
                }
            }
            
            timeSeriesData.add(timeData);
        }
        
        return timeSeriesData;
    }

    /**
     * 根据工程ID获取设备累计流量历史数据
     * @param projectId 工程ID
     * @return 设备累计流量历史数据（按时间正序）
     */
    @Operation(summary = "根据工程ID获取设备累计流量历史数据")
    @GetMapping(value = "/getDeviceFlowCountAggByProjectId")
    public Result<Map<String, Object>> getDeviceFlowCountAggByProjectId(@RequestParam String projectId) {
        try {
            if (projectId == null || projectId.trim().isEmpty()) {
                return Result.error("工程ID不能为空");
            }

            // 1. 根据工程ID查询工程信息
            ProjectDevice project = projectDeviceService.getById(projectId);
            if (project == null) {
                return Result.error("未找到指定的工程信息");
            }

            // 2. 根据工程ID从设备表查询关联的所有设备
            QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("project_id", projectId);
            List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);

            // 3. 获取当天的日期范围
            LocalDate today = LocalDate.now();
            long todayStartTimestamp = today.atStartOfDay().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000;
            long todayEndTimestamp = today.plusDays(1).atStartOfDay().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000;

            // 如果工程未关联设备，返回空数据
            if (deviceList == null || deviceList.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("projectId", projectId);
                result.put("projectName", project.getName());
                result.put("queryDate", today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                result.put("deviceCount", 0);
                result.put("deviceNames", new ArrayList<>());
                result.put("timeSeriesData", new ArrayList<>());
                return Result.OK("获取设备累计流量历史数据成功", result);
            }

            // 4. 准备时间范围查询参数
            ProjectHistoryQueryParam param = new ProjectHistoryQueryParam();
            param.setPageIndex(0);
            param.setPageSize(10000); // 设置足够大的页面大小以获取所有数据
            
            // 设置时间范围条件
            List<Term> timeTerms = new ArrayList<>();
            Term startTimeTerm = new Term(Term.Type.and, todayStartTimestamp, "gte", "timestamp");
            Term endTimeTerm = new Term(Term.Type.and, todayEndTimestamp, "lte", "timestamp");
            timeTerms.add(startTimeTerm);
            timeTerms.add(endTimeTerm);
            param.setTerms(timeTerms);
            
            // 按时间分组存储所有设备的数据
            Map<Long, Map<String, Object>> timeGroupedData = new LinkedHashMap<>();
            List<String> deviceNames = new ArrayList<>();
            
            // 遍历所有设备
            for (ManageDevice device : deviceList) {
                String deviceId = device.getDeviceId();
                deviceNames.add(device.getDeviceName());
                
                // 先获取设备的所有属性
                Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);

                if (!propertiesResult.isSuccess() || propertiesResult.getResult() == null) {
                    continue; // 跳过无法获取属性的设备
                }

                JSONArray propertiesArray = propertiesResult.getResult();

                // 从属性数组中筛选出累计流量属性，优先选择"出口累计流量"
                List<String> flowProperties = new ArrayList<>();
                String preferredProperty = null; // 优先选择的属性代码（出口累计流量）
                String firstProperty = null; // 第一个找到的累计流量属性代码
                
                if (propertiesArray != null && !propertiesArray.isEmpty()) {
                    for (int i = 0; i < propertiesArray.size(); i++) {
                        com.alibaba.fastjson.JSONObject property = propertiesArray.getJSONObject(i);
                        if (property != null && property.containsKey("propertyName") && property.containsKey("property")) {
                            String propertyName = property.getString("propertyName");
                            String propertyCode = property.getString("property");
                            
                            // 检查属性名称中是否包含"累计流量"
                            if (propertyName != null && propertyName.contains("累计流量")) {
                                if (firstProperty == null) {
                                    firstProperty = propertyCode; // 记录第一个找到的
                                }
                                // 优先选择"出口累计流量"
                                if (propertyName.contains("出口累计流量")) {
                                    preferredProperty = propertyCode;
                                }
                                flowProperties.add(propertyCode);
                            }
                        }
                    }
                }

                // 如果没有找到流量属性，跳过该设备
                if (flowProperties.isEmpty()) {
                    continue;
                }
                
                // 如果有优先属性，只使用优先属性；否则使用第一个找到的属性
                if (preferredProperty != null) {
                    flowProperties.clear();
                    flowProperties.add(preferredProperty);
                } else if (firstProperty != null && flowProperties.size() > 1) {
                    flowProperties.clear();
                    flowProperties.add(firstProperty);
                }

                // 为每个流量属性获取历史数据
                for (String flowProperty : flowProperties) {
                    try {
                        Result<JSONObject> historyResult = deviceController.getPropertyHisById(deviceId, flowProperty, param);
                        
                        if (historyResult.isSuccess()) {
                            JSONObject historyData = historyResult.getResult();
                            if (historyData != null && historyData.containsKey("data")) {
                                JSONArray dataArray = historyData.getJSONArray("data");
                                
                                // 遍历历史数据数组，按时间分组
                                for (int i = 0; i < dataArray.size(); i++) {
                                    JSONObject historyItem = dataArray.getJSONObject(i);
                                    if (historyItem != null) {
                                        Long timestamp = historyItem.getLong("timestamp");
                                        
                                        // 获取或创建该时间点的数据记录
                                        Map<String, Object> timeRecord = timeGroupedData.computeIfAbsent(timestamp, k -> {
                                            Map<String, Object> record = new HashMap<>();
                                            record.put("timestamp", timestamp);
                                            record.put("timeStr", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(timestamp)));
                                            record.put("totalFlow", 0.0);
                                            return record;
                                        });
                                        
                                        // 获取属性值
                                        Object value = historyItem.get("numberValue");
                                        if (value == null) {
                                            value = historyItem.get("formatValue");
                                        }
                                        
                                        // 累加到总流量（所有设备的流量累加）
                                        if (value != null) {
                                            try {
                                                double doubleValue = Double.parseDouble(value.toString());
                                                double currentTotal = (Double) timeRecord.get("totalFlow");
                                                timeRecord.put("totalFlow", currentTotal + doubleValue);
                                            } catch (NumberFormatException e) {
                                                // 如果转换失败，忽略该值
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("获取设备 " + deviceId + " 属性 " + flowProperty + " 历史数据失败: " + e.getMessage());
                    }
                }
            }
            
            // 5. 将按时间分组的数据转换为列表，并按时间正序排序
            List<Map<String, Object>> timeSeriesData = new ArrayList<>(timeGroupedData.values());
            timeSeriesData.sort((a, b) -> {
                Long timestampA = (Long) a.get("timestamp");
                Long timestampB = (Long) b.get("timestamp");
                return timestampA.compareTo(timestampB);
            });

            // 6. 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("projectId", projectId);
            result.put("projectName", project.getName());
            result.put("queryDate", today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            result.put("deviceCount", deviceList.size());
            result.put("deviceNames", deviceNames);
            result.put("timeSeriesData", timeSeriesData);

            return Result.OK("获取设备累计流量历史数据成功", result);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取设备累计流量历史数据异常：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有工程的设备累计流量总和并排序
     * @return 所有工程的累计流量数据（按流量总和降序排序）
     */
    @Operation(summary = "获取所有工程的设备累计流量总和并排序")
    @GetMapping(value = "/getAllProjectsFlowSum")
    public Result<List<Map<String, Object>>> getAllProjectsFlowSum() {
        try {
            // 1. 查询所有水厂工程
            List<ProjectDevice> projectList = projectDeviceService.list(
                    new QueryWrapper<ProjectDevice>().eq("project_type_id", "1973504567890123456"));
            
            if (projectList == null || projectList.isEmpty()) {
                return Result.OK("暂无工程数据", new ArrayList<>());
            }

            // 2. 获取当天的日期范围
            LocalDate today = LocalDate.now();
            String todayStart = today.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String todayEnd = today.plusDays(1).atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 3. 为每个工程获取累计流量数据
            List<Map<String, Object>> projectFlowList = new ArrayList<>();
            
            for (ProjectDevice project : projectList) {
                try {
                    // 根据工程ID查询关联的所有设备
                    QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("project_id", project.getId());
                    List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);
                    
                    if (deviceList == null || deviceList.isEmpty()) {
                        // 如果工程没有关联设备，添加流量为0的记录
                        Map<String, Object> projectFlow = new HashMap<>();
                        projectFlow.put("projectId", project.getId());
                        projectFlow.put("projectName", project.getName());
                        projectFlow.put("deviceId", null);
                        projectFlow.put("deviceName", null);
                        projectFlow.put("totalFlow", 0.0);
                        projectFlow.put("error", "该工程未关联设备");
                        projectFlowList.add(projectFlow);
                        continue;
                    }
                    
                    // 累加所有设备的流量
                    double totalFlow = 0.0;
                    List<String> deviceNames = new ArrayList<>();
                    
                    // 遍历所有设备
                    for (ManageDevice device : deviceList) {
                        String deviceId = device.getDeviceId();
                        deviceNames.add(device.getDeviceName());
                        
                        // 获取设备的所有属性
                        Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);
                        
                        if (!propertiesResult.isSuccess() || propertiesResult.getResult() == null) {
                            continue; // 跳过无法获取属性的设备
                        }
                        
                        JSONArray propertiesArray = propertiesResult.getResult();
                        
                        // 从属性数组中筛选出累计流量属性，优先选择"出口累计流量"
                        List<String> flowProperties = new ArrayList<>();
                        String preferredProperty = null; // 优先选择的属性代码（出口累计流量）
                        String firstProperty = null; // 第一个找到的累计流量属性代码
                        
                        if (propertiesArray != null && !propertiesArray.isEmpty()) {
                            for (int i = 0; i < propertiesArray.size(); i++) {
                                com.alibaba.fastjson.JSONObject property = propertiesArray.getJSONObject(i);
                                if (property != null && property.containsKey("propertyName") && property.containsKey("property")) {
                                    String propertyName = property.getString("propertyName");
                                    String propertyCode = property.getString("property");
                                    
                                    // 检查属性名称中是否包含"累计流量"
                                    if (propertyName != null && propertyName.contains("累计流量")) {
                                        if (firstProperty == null) {
                                            firstProperty = propertyCode; // 记录第一个找到的
                                        }
                                        // 优先选择"出口累计流量"
                                        if (propertyName.contains("出口累计流量")) {
                                            preferredProperty = propertyCode;
                                        }
                                        flowProperties.add(propertyCode);
                                    }
                                }
                            }
                        }
                        
                        // 如果没有找到流量属性，跳过该设备
                        if (flowProperties.isEmpty()) {
                            continue;
                        }
                        
                        // 如果有优先属性，只使用优先属性；否则使用第一个找到的属性
                        if (preferredProperty != null) {
                            flowProperties.clear();
                            flowProperties.add(preferredProperty);
                        } else if (firstProperty != null && flowProperties.size() > 1) {
                            flowProperties.clear();
                            flowProperties.add(firstProperty);
                        }
                        
                        // 改用历史数据查询方式，查询当天数据后取最大值（累计流量的最新值）
                        // 准备时间范围查询参数
                        ProjectHistoryQueryParam param = new ProjectHistoryQueryParam();
                        param.setPageIndex(0);
                        param.setPageSize(10000); // 设置足够大的页面大小以获取所有数据
                        
                        // 设置时间范围条件（当天）
                        long todayStartTimestamp = today.atStartOfDay().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000;
                        long todayEndTimestamp = today.plusDays(1).atStartOfDay().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000;
                        List<Term> timeTerms = new ArrayList<>();
                        Term startTimeTerm = new Term(Term.Type.and, todayStartTimestamp, "gte", "timestamp");
                        Term endTimeTerm = new Term(Term.Type.and, todayEndTimestamp, "lte", "timestamp");
                        timeTerms.add(startTimeTerm);
                        timeTerms.add(endTimeTerm);
                        param.setTerms(timeTerms);

                        // 为每个流量属性获取历史数据，取最大值
                        double deviceMaxFlow = 0.0;
                        for (String flowProperty : flowProperties) {
                            try {
                                Result<JSONObject> historyResult = deviceController.getPropertyHisById(deviceId, flowProperty, param);
                                
                                if (historyResult.isSuccess()) {
                                    JSONObject historyData = historyResult.getResult();
                                    if (historyData != null && historyData.containsKey("data")) {
                                        JSONArray dataArray = historyData.getJSONArray("data");
                                        
                                        // 遍历历史数据，找到最大值（累计流量的最新值）
                                        double maxValue = 0.0;
                                        for (int i = 0; i < dataArray.size(); i++) {
                                            JSONObject historyItem = dataArray.getJSONObject(i);
                                            if (historyItem != null) {
                                                // 获取属性值
                                                Object value = historyItem.get("numberValue");
                                                if (value == null) {
                                                    value = historyItem.get("formatValue");
                                                }
                                                
                                                if (value != null) {
                                                    try {
                                                        double doubleValue = Double.parseDouble(value.toString());
                                                        if (doubleValue > maxValue) {
                                                            maxValue = doubleValue;
                                                        }
                                                    } catch (NumberFormatException e) {
                                                        // 如果转换失败，忽略该值
                                                    }
                                                }
                                            }
                                        }
                                        deviceMaxFlow += maxValue;
                                    }
                                }
                            } catch (Exception e) {
                                System.err.println("获取设备 " + deviceId + " 属性 " + flowProperty + " 历史数据失败: " + e.getMessage());
                            }
                        }
                        
                        // 累加该设备的累计流量值
                        totalFlow += deviceMaxFlow;
                    }
                    
                    // 构建工程流量数据
                    Map<String, Object> projectFlow = new HashMap<>();
                    projectFlow.put("projectId", project.getId());
                    projectFlow.put("projectName", project.getName());
                    projectFlow.put("projectTypeId", project.getProjectTypeId());
                    projectFlow.put("region", project.getRegion());
                    projectFlow.put("deviceCount", deviceList.size());
                    projectFlow.put("deviceNames", deviceNames);
                    projectFlow.put("totalFlow", totalFlow);
                    
                    projectFlowList.add(projectFlow);
                    
                } catch (Exception e) {
                    // 单个工程失败不影响其他工程
                    Map<String, Object> projectFlow = new HashMap<>();
                    projectFlow.put("projectId", project.getId());
                    projectFlow.put("projectName", project.getName());
                    projectFlow.put("totalFlow", 0.0);
                    projectFlow.put("error", "获取数据失败: " + e.getMessage());
                    projectFlowList.add(projectFlow);
                }
            }
            
            // 4. 排序：按累计流量总和降序排序（数据多的排在前面）
            projectFlowList.sort((a, b) -> {
                Double flowA = (Double) a.get("totalFlow");
                Double flowB = (Double) b.get("totalFlow");
                // 如果流量相同，按工程名称排序（保证排序稳定性）
                if (flowA != null && flowB != null && flowA.equals(flowB)) {
                    String nameA = (String) a.get("projectName");
                    String nameB = (String) b.get("projectName");
                    if (nameA != null && nameB != null) {
                        return nameA.compareTo(nameB);
                    }
                }
                // 按累计流量降序排序
                if (flowA == null) flowA = 0.0;
                if (flowB == null) flowB = 0.0;
                return flowB.compareTo(flowA); // 降序排列
            });

            return Result.OK("获取所有工程累计流量数据成功", projectFlowList);

        } catch (Exception e) {
            return Result.error("获取所有工程累计流量数据异常：" + e.getMessage());
        }
    }
    
    /**
     * 获取全区全年累计流量并按行政区分类统计
     * @return 按行政区分类的累计流量统计数据（降序排序）
     */
    @Operation(summary = "获取全区全年累计流量按行政区统计")
    @GetMapping(value = "/getRegionFlowSum")
    public Result<List<Map<String, Object>>> getRegionFlowSum() {
        try {
            // 1. 查询所有水厂工程
            List<ProjectDevice> projectList = projectDeviceService.list(
                    new QueryWrapper<ProjectDevice>().eq("project_type_id", "1973504567890123456"));
            
            if (projectList == null || projectList.isEmpty()) {
                return Result.OK("暂无工程数据", new ArrayList<>());
            }

            // 2. 获取全年的日期范围
            LocalDate today = LocalDate.now();
            LocalDate yearStart = LocalDate.of(today.getYear(), 1, 1);
            LocalDate yearEnd = today.plusDays(1);
            String yearStartStr = yearStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String yearEndStr = yearEnd.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 3. 按行政区分组存储流量数据
            Map<String, List<Map<String, Object>>> regionProjectMap = REGION_LIST.stream()
                    .collect(Collectors.toMap(RegionInfo::getName, regionInfo -> new ArrayList<>(), (a, b) -> a, LinkedHashMap::new));
            Map<String, Double> regionFlowMap = REGION_LIST.stream()
                    .collect(Collectors.toMap(RegionInfo::getName, regionInfo -> 0.0, (a, b) -> a, LinkedHashMap::new));
            regionProjectMap.putIfAbsent("未分类", new ArrayList<>());
            regionFlowMap.putIfAbsent("未分类", 0.0);
            
            for (ProjectDevice project : projectList) {
                String region = resolveRegionName(project.getRegion());
                if (region == null || region.trim().isEmpty()) {
                    region = "未分类";
                }

                List<Map<String, Object>> regionProjects = regionProjectMap.computeIfAbsent(region, k -> new ArrayList<>());
                regionFlowMap.putIfAbsent(region, 0.0);

                Map<String, Object> projectFlowData = new HashMap<>();
                projectFlowData.put("projectId", project.getId());
                projectFlowData.put("projectName", project.getName());
                projectFlowData.put("totalFlow", 0.0);

                try {
                    // 根据工程ID查询关联的所有设备
                    QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("project_id", project.getId());
                    List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);

                    if (deviceList == null || deviceList.isEmpty()) {
                        projectFlowData.put("deviceId", null);
                        projectFlowData.put("deviceName", null);
                        projectFlowData.put("deviceCount", 0);
                        projectFlowData.put("remark", "工程未关联设备");
                        regionProjects.add(projectFlowData);
                        continue;
                    }

                    // 累加所有设备的流量
                    double totalFlow = 0.0;
                    List<String> deviceNames = new ArrayList<>();
                    
                    // 遍历所有设备
                    for (ManageDevice device : deviceList) {
                        String deviceId = device.getDeviceId();
                        deviceNames.add(device.getDeviceName());

                        // 获取设备的所有属性
                        Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);

                        if (!propertiesResult.isSuccess() || propertiesResult.getResult() == null) {
                            continue; // 跳过无法获取属性的设备
                        }

                        JSONArray propertiesArray = propertiesResult.getResult();

                        // 从属性数组中筛选出累计流量属性，优先选择"出口累计流量"
                        List<String> flowProperties = new ArrayList<>();
                        String preferredProperty = null; // 优先选择的属性代码（出口累计流量）
                        String firstProperty = null; // 第一个找到的累计流量属性代码
                        
                        if (propertiesArray != null && !propertiesArray.isEmpty()) {
                            for (int i = 0; i < propertiesArray.size(); i++) {
                                com.alibaba.fastjson.JSONObject property = propertiesArray.getJSONObject(i);
                                if (property != null && property.containsKey("propertyName") && property.containsKey("property")) {
                                    String propertyName = property.getString("propertyName");
                                    String propertyCode = property.getString("property");
                                    
                                    // 检查属性名称中是否包含"累计流量"
                                    if (propertyName != null && propertyName.contains("累计流量") && propertyCode != null && !propertyCode.trim().isEmpty()) {
                                        if (firstProperty == null) {
                                            firstProperty = propertyCode; // 记录第一个找到的
                                        }
                                        // 优先选择"出口累计流量"
                                        if (propertyName.contains("出口累计流量")) {
                                            preferredProperty = propertyCode;
                                        }
                                        flowProperties.add(propertyCode);
                                    }
                                }
                            }
                        }

                        // 如果没有找到流量属性，跳过该设备
                        if (flowProperties.isEmpty()) {
                            continue;
                        }
                        
                        // 如果有优先属性，只使用优先属性；否则使用第一个找到的属性
                        if (preferredProperty != null) {
                            flowProperties.clear();
                            flowProperties.add(preferredProperty);
                        } else if (firstProperty != null && flowProperties.size() > 1) {
                            flowProperties.clear();
                            flowProperties.add(firstProperty);
                        }

                        // 改用历史数据查询方式，查询全年数据后取最大值（累计流量的最新值）
                        // 准备时间范围查询参数
                        ProjectHistoryQueryParam param = new ProjectHistoryQueryParam();
                        param.setPageIndex(0);
                        param.setPageSize(10000); // 设置足够大的页面大小以获取所有数据
                        
                        // 设置时间范围条件（全年）
                        long yearStartTimestamp = yearStart.atStartOfDay().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000;
                        long yearEndTimestamp = yearEnd.atStartOfDay().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000;
                        List<Term> timeTerms = new ArrayList<>();
                        Term startTimeTerm = new Term(Term.Type.and, yearStartTimestamp, "gte", "timestamp");
                        Term endTimeTerm = new Term(Term.Type.and, yearEndTimestamp, "lte", "timestamp");
                        timeTerms.add(startTimeTerm);
                        timeTerms.add(endTimeTerm);
                        param.setTerms(timeTerms);

                        // 为每个流量属性获取历史数据，取最大值
                        double deviceMaxFlow = 0.0;
                        for (String flowProperty : flowProperties) {
                            try {
                                Result<JSONObject> historyResult = deviceController.getPropertyHisById(deviceId, flowProperty, param);
                                
                                if (historyResult.isSuccess()) {
                                    JSONObject historyData = historyResult.getResult();
                                    if (historyData != null && historyData.containsKey("data")) {
                                        JSONArray dataArray = historyData.getJSONArray("data");
                                        
                                        // 遍历历史数据，找到最大值（累计流量的最新值）
                                        double maxValue = 0.0;
                                        for (int i = 0; i < dataArray.size(); i++) {
                                            JSONObject historyItem = dataArray.getJSONObject(i);
                                            if (historyItem != null) {
                                                // 获取属性值
                                                Object value = historyItem.get("numberValue");
                                                if (value == null) {
                                                    value = historyItem.get("formatValue");
                                                }
                                                
                                                if (value != null) {
                                                    try {
                                                        double doubleValue = Double.parseDouble(value.toString());
                                                        if (doubleValue > maxValue) {
                                                            maxValue = doubleValue;
                                                        }
                                                    } catch (NumberFormatException e) {
                                                        // 如果转换失败，忽略该值
                                                    }
                                                }
                                            }
                                        }
                                        deviceMaxFlow += maxValue;
                                    }
                                }
                            } catch (Exception e) {
                                System.err.println("获取设备 " + deviceId + " 属性 " + flowProperty + " 历史数据失败: " + e.getMessage());
                            }
                        }
                        
                        // 累加该设备的累计流量值
                        totalFlow += deviceMaxFlow;
                    }

                    projectFlowData.put("deviceCount", deviceList.size());
                    projectFlowData.put("deviceNames", deviceNames);
                    projectFlowData.put("totalFlow", totalFlow);
                    regionFlowMap.put(region, regionFlowMap.getOrDefault(region, 0.0) + totalFlow);
                    regionProjects.add(projectFlowData);

                } catch (Exception e) {
                    projectFlowData.put("error", "获取数据失败: " + e.getMessage());
                    regionProjects.add(projectFlowData);
                }
            }

            // 4. 构建按行政区统计的结果（排除"未分类"）
            List<Map<String, Object>> regionStatsList = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, Object>>> entry : regionProjectMap.entrySet()) {
                String region = entry.getKey();
                // 跳过"未分类"，不显示在结果中
                if ("未分类".equals(region)) {
                    continue;
                }
                
                List<Map<String, Object>> projects = entry.getValue();
                Double totalFlow = regionFlowMap.getOrDefault(region, 0.0);

                Map<String, Object> regionStats = new HashMap<>();
                regionStats.put("region", region);
                regionStats.put("totalFlow", totalFlow);
                regionStats.put("projectCount", projects != null ? projects.size() : 0);
                regionStats.put("projects", projects != null ? projects : Collections.emptyList());
                RegionInfo regionInfo = REGION_BY_NAME.get(region);
                regionStats.put("regionCode", regionInfo != null ? regionInfo.getCode() : null);

                regionStatsList.add(regionStats);
            }
            
            // 5. 按累计流量总和降序排序
            regionStatsList.sort((a, b) -> {
                Double flowA = (Double) a.get("totalFlow");
                Double flowB = (Double) b.get("totalFlow");
                return flowB.compareTo(flowA); // 降序排列
            });

            return Result.OK("获取全区全年累计流量数据成功", regionStatsList);

        } catch (Exception e) {
            return Result.error("获取全区全年累计流量数据异常：" + e.getMessage());
        }
    }

    private String resolveRegionName(String regionValue) {
        if (regionValue == null || regionValue.trim().isEmpty()) {
            return null;
        }
        RegionInfo byCode = REGION_BY_CODE.get(regionValue);
        if (byCode != null) {
            return byCode.getName();
        }
        RegionInfo byName = REGION_BY_NAME.get(regionValue);
        if (byName != null) {
            return byName.getName();
        }
        return regionValue;
    }

    /**
     * 检查属性名称是否包含优先级关键字
     * 使用contains方法进行部分匹配，支持如"进出口压力"匹配"压力"关键字
     * @param propertyName 属性名称
     * @param keywords 关键字数组
     * @return 如果包含任一关键字返回true，否则返回false
     */
    private boolean checkContainsKeyword(String propertyName, String[] keywords) {
        if (propertyName == null || propertyName.isEmpty()) {
            return false;
        }
        for (String keyword : keywords) {
            if (propertyName.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static class RegionInfo {
        private final String code;
        private final String name;

        RegionInfo(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * 根据工程类型获取最新累计流量（一次性查询所有工程）
     * @param projectTypeId 工程类型ID
     * @return 所有工程的最新累计流量数据列表
     */
    @Operation(summary = "根据工程类型获取最新累计流量")
    @GetMapping(value = "/getLatestFlowCountByProjectType")
    public Result<List<Map<String, Object>>> getLatestFlowCountByProjectType(@RequestParam String projectTypeId) {
        try {
            if (projectTypeId == null || projectTypeId.trim().isEmpty()) {
                return Result.error("工程类型ID不能为空");
            }
            
            // 查询该类型的所有工程
            List<ProjectDevice> projects = projectDeviceService.list(
                    new QueryWrapper<ProjectDevice>().eq("project_type_id", projectTypeId));
            
            if (projects == null || projects.isEmpty()) {
                return Result.OK("暂无该类型的工程数据", new ArrayList<>());
            }
            
            List<Map<String, Object>> resultList = new ArrayList<>();
            
            // 遍历所有工程，获取每个工程的最新累计流量（累加所有设备的值）
            for (ProjectDevice project : projects) {
                try {
                    // 查询关联的所有设备
                    QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("project_id", project.getId());
                    List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);
                    
                    if (deviceList == null || deviceList.isEmpty()) {
                        continue; // 跳过未关联设备的工程
                    }
                    
                    String monitorName = "累计流量";
                    double totalFlowCount = 0.0;
                    boolean hasValue = false;
                    
                    // 遍历所有设备，累加累计流量值
                    for (ManageDevice device : deviceList) {
                        String deviceId = device.getDeviceId();
                        Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);
                        
                        if (!propertiesResult.isSuccess() || propertiesResult.getResult() == null) {
                            continue; // 跳过无法获取属性的设备
                        }
                        
                        JSONArray propertiesArray = propertiesResult.getResult();
                        // 查找累计流量属性，优先选择"出口累计流量"
                        Object flowCountValue = null;
                        String firstPropertyCode = null; // 第一个找到的累计流量属性代码
                        Object firstFlowCountValue = null; // 第一个找到的累计流量值
                        
                        for (int i = 0; i < propertiesArray.size(); i++) {
                            JSONObject property = propertiesArray.getJSONObject(i);
                            if (property != null && property.containsKey("propertyName")) {
                                String propertyName = property.getString("propertyName");
                                String propertyCode = property.getString("property");
                                // 获取属性描述、标签或名称（可能包含中文）
                                String description = property.getString("description");
                                String label = property.getString("label");
                                String name = property.getString("name");
                                
                                // 检查属性名、描述、标签或名称中是否包含"累计流量"
                                boolean isFlowCount = false;
                                if (propertyName != null) {
                                    isFlowCount = propertyName.endsWith("_2") || 
                                                 propertyName.contains("lei_ji") || 
                                                 propertyName.contains("累计") ||
                                                 propertyName.contains("累计流量");
                                }
                                if (!isFlowCount && description != null) {
                                    isFlowCount = description.contains("累计流量");
                                }
                                if (!isFlowCount && label != null) {
                                    isFlowCount = label.contains("累计流量");
                                }
                                if (!isFlowCount && name != null) {
                                    isFlowCount = name.contains("累计流量");
                                }
                                
                                if (isFlowCount) {
                                    // 记录第一个找到的累计流量属性
                                    if (firstPropertyCode == null) {
                                        firstPropertyCode = propertyCode;
                                        // 直接从属性中获取当前值
                                        firstFlowCountValue = property.get("value");
                                        if (firstFlowCountValue == null) {
                                            // 尝试其他可能的字段名
                                            firstFlowCountValue = property.get("numberValue");
                                            if (firstFlowCountValue == null) {
                                                firstFlowCountValue = property.get("formatValue");
                                            }
                                        }
                                    }
                                    
                                    // 优先选择"出口累计流量"
                                    if (propertyName != null && propertyName.contains("出口累计流量")) {
                                        // 直接从属性中获取当前值
                                        flowCountValue = property.get("value");
                                        if (flowCountValue == null) {
                                            // 尝试其他可能的字段名
                                            flowCountValue = property.get("numberValue");
                                            if (flowCountValue == null) {
                                                flowCountValue = property.get("formatValue");
                                            }
                                        }
                                        break; // 找到优先属性，直接跳出循环
                                    }
                                }
                            }
                        }
                        
                        // 如果没有找到优先属性，使用第一个找到的累计流量属性
                        if (flowCountValue == null && firstFlowCountValue != null) {
                            flowCountValue = firstFlowCountValue;
                        }
                        
                        // 累加该设备的累计流量值
                        if (flowCountValue != null) {
                            try {
                                double value = Double.parseDouble(flowCountValue.toString());
                                totalFlowCount += value;
                                hasValue = true;
                            } catch (NumberFormatException e) {
                                // 如果转换失败，忽略该值
                            }
                        }
                    }
                    
                    // 如果找到了累计流量值，添加到结果列表
                    if (hasValue) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("projectId", project.getId());
                        item.put("projectName", project.getName());
                        item.put("monitorName", monitorName);
                        item.put("monitorValue", totalFlowCount);
                        resultList.add(item);
                    }
                } catch (Exception e) {
                    // 单个工程处理失败，继续处理下一个
                    System.err.println("处理工程 " + project.getId() + " 失败: " + e.getMessage());
                    continue;
                }
            }
            
            return Result.OK("获取成功", resultList);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取最新累计流量失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有水厂的浊度、余氯、PH、水压最新数据
     * 用于运管驾驶舱-一张图-出厂水质和监管驾驶舱-出厂水质
     * @return 所有水厂的水质数据列表（包含浊度、余氯、PH、水压）
     */
    @Operation(summary = "获取所有水厂的浊度、余氯、PH最新数据")
    @GetMapping(value = "/getLatestWaterQualityByWaterPlants")
    public Result<List<Map<String, Object>>> getLatestWaterQualityByWaterPlants() {
        try {
            // 水厂的工程类型ID
            String waterPlantTypeId = "1973504567890123456";
            
            // 查询所有水厂工程
            List<ProjectDevice> projects = projectDeviceService.list(
                    new QueryWrapper<ProjectDevice>().eq("project_type_id", waterPlantTypeId));
            
            if (projects == null || projects.isEmpty()) {
                return Result.OK("暂无水厂工程数据", new ArrayList<>());
            }
            
            List<Map<String, Object>> resultList = new ArrayList<>();
            
            // 遍历所有水厂，获取每个水厂的水质数据
            for (ProjectDevice project : projects) {
                try {
                    // 查询关联的所有设备
                    QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("project_id", project.getId());
                    List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);
                    
                    if (deviceList == null || deviceList.isEmpty()) {
                        continue; // 跳过未关联设备的工程
                    }
                    
                    // 用于累加和计数的变量
                    double turbiditySum = 0.0;
                    double residualChlorineSum = 0.0;
                    double phSum = 0.0;
                    double pressureSum = 0.0;
                    int turbidityCount = 0;
                    int residualChlorineCount = 0;
                    int phCount = 0;
                    int pressureCount = 0;
                    
                    // 遍历所有设备，累加各指标的值
                    for (ManageDevice device : deviceList) {
                        String deviceId = device.getDeviceId();
                        Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);
                        
                        if (!propertiesResult.isSuccess() || propertiesResult.getResult() == null) {
                            continue; // 跳过无法获取属性的设备
                        }
                        
                        JSONArray propertiesArray = propertiesResult.getResult();
                        
                        // 查找浊度、余氯、PH、水压属性
                        Object turbidityValue = null;      // 浊度
                        Object residualChlorineValue = null; // 余氯
                        Object phValue = null;             // PH
                        Object pressureValue = null;       // 水压
                        
                        for (int i = 0; i < propertiesArray.size(); i++) {
                            JSONObject property = propertiesArray.getJSONObject(i);
                            if (property != null && property.containsKey("propertyName")) {
                                String propertyName = property.getString("propertyName");
                                // 获取属性描述、标签或名称（可能包含中文）
                                String description = property.getString("description");
                                String label = property.getString("label");
                                String name = property.getString("name");
                                
                                // 检查是否为浊度
                                boolean isTurbidity = false;
                                if (propertyName != null) {
                                    isTurbidity = propertyName.toLowerCase().contains("turbidity") ||
                                                 propertyName.contains("浊度") ||
                                                 propertyName.contains("zhuo_du");
                                }
                                if (!isTurbidity && description != null) {
                                    isTurbidity = description.contains("浊度");
                                }
                                if (!isTurbidity && label != null) {
                                    isTurbidity = label.contains("浊度");
                                }
                                if (!isTurbidity && name != null) {
                                    isTurbidity = name.contains("浊度");
                                }
                                
                                // 检查是否为余氯
                                boolean isResidualChlorine = false;
                                if (propertyName != null) {
                                    isResidualChlorine = propertyName.toLowerCase().contains("residual") ||
                                                        propertyName.toLowerCase().contains("chlorine") ||
                                                        propertyName.contains("余氯") ||
                                                        propertyName.contains("yu_lv");
                                }
                                if (!isResidualChlorine && description != null) {
                                    isResidualChlorine = description.contains("余氯");
                                }
                                if (!isResidualChlorine && label != null) {
                                    isResidualChlorine = label.contains("余氯");
                                }
                                if (!isResidualChlorine && name != null) {
                                    isResidualChlorine = name.contains("余氯");
                                }
                                
                                // 检查是否为PH
                                boolean isPH = false;
                                if (propertyName != null) {
                                    isPH = propertyName.equalsIgnoreCase("ph") ||
                                           propertyName.toLowerCase().contains("ph_") ||
                                           propertyName.contains("PH") ||
                                           propertyName.contains("ph");
                                }
                                if (!isPH && description != null) {
                                    isPH = description.contains("PH") || description.contains("ph") || description.contains("pH");
                                }
                                if (!isPH && label != null) {
                                    isPH = label.contains("PH") || label.contains("ph") || label.contains("pH");
                                }
                                if (!isPH && name != null) {
                                    isPH = name.contains("PH") || name.contains("ph") || name.contains("pH");
                                }
                                
                                // 检查是否为水压
                                boolean isPressure = false;
                                if (propertyName != null) {
                                    isPressure = propertyName.toLowerCase().contains("pressure") ||
                                               propertyName.contains("水压") ||
                                               propertyName.contains("shui_ya") ||
                                               propertyName.contains("压力");
                                }
                                if (!isPressure && description != null) {
                                    isPressure = description.contains("水压") || description.contains("压力");
                                }
                                if (!isPressure && label != null) {
                                    isPressure = label.contains("水压") || label.contains("压力");
                                }
                                if (!isPressure && name != null) {
                                    isPressure = name.contains("水压") || name.contains("压力");
                                }
                                
                                // 获取属性值
                                Object value = property.get("value");
                                if (value == null) {
                                    value = property.get("numberValue");
                                    if (value == null) {
                                        value = property.get("formatValue");
                                    }
                                }
                                
                                if (isTurbidity && turbidityValue == null) {
                                    turbidityValue = value;
                                }
                                if (isResidualChlorine && residualChlorineValue == null) {
                                    residualChlorineValue = value;
                                }
                                if (isPH && phValue == null) {
                                    phValue = value;
                                }
                                if (isPressure && pressureValue == null) {
                                    pressureValue = value;
                                }
                            }
                        }
                        
                        // 累加各指标的值
                        if (turbidityValue != null) {
                            try {
                                turbiditySum += Double.parseDouble(turbidityValue.toString());
                                turbidityCount++;
                            } catch (NumberFormatException e) {
                                // 忽略转换失败的值
                            }
                        }
                        if (residualChlorineValue != null) {
                            try {
                                residualChlorineSum += Double.parseDouble(residualChlorineValue.toString());
                                residualChlorineCount++;
                            } catch (NumberFormatException e) {
                                // 忽略转换失败的值
                            }
                        }
                        if (phValue != null) {
                            try {
                                phSum += Double.parseDouble(phValue.toString());
                                phCount++;
                            } catch (NumberFormatException e) {
                                // 忽略转换失败的值
                            }
                        }
                        if (pressureValue != null) {
                            try {
                                pressureSum += Double.parseDouble(pressureValue.toString());
                                pressureCount++;
                            } catch (NumberFormatException e) {
                                // 忽略转换失败的值
                            }
                        }
                    }
                    
                    // 构建结果项（计算平均值）
                    Map<String, Object> item = new HashMap<>();
                    item.put("projectId", project.getId());
                    item.put("projectName", project.getName());
                    
                    // 处理浊度值（平均值）
                    if (turbidityCount > 0) {
                        item.put("turbidity", turbiditySum / turbidityCount);
                    } else {
                        item.put("turbidity", null);
                    }
                    
                    // 处理余氯值（平均值）
                    if (residualChlorineCount > 0) {
                        item.put("residualChlorine", residualChlorineSum / residualChlorineCount);
                    } else {
                        item.put("residualChlorine", null);
                    }
                    
                    // 处理PH值（平均值）
                    if (phCount > 0) {
                        item.put("ph", phSum / phCount);
                    } else {
                        item.put("ph", null);
                    }
                    
                    // 处理水压值（平均值）
                    if (pressureCount > 0) {
                        item.put("pressure", pressureSum / pressureCount);
                    } else {
                        item.put("pressure", null);
                    }
                    
                    resultList.add(item);
                } catch (Exception e) {
                    // 单个工程处理失败，继续处理下一个
                    System.err.println("处理水厂 " + project.getId() + " 失败: " + e.getMessage());
                    continue;
                }
            }
            
            return Result.OK("获取成功", resultList);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取水厂水质数据失败: " + e.getMessage());
        }
    }

    /**
     * 根据工程类型获取最新瞬时流量（一次性查询所有工程）
     * @param projectTypeId 工程类型ID
     * @return 所有工程的最新瞬时流量数据列表
     */
    @Operation(summary = "根据工程类型获取最新瞬时流量")
    @GetMapping(value = "/getLatestFlowByProjectType")
    public Result<List<Map<String, Object>>> getLatestFlowByProjectType(@RequestParam String projectTypeId) {
        try {
            if (projectTypeId == null || projectTypeId.trim().isEmpty()) {
                return Result.error("工程类型ID不能为空");
            }
            
            // 查询该类型的所有工程
            List<ProjectDevice> projects = projectDeviceService.list(
                    new QueryWrapper<ProjectDevice>().eq("project_type_id", projectTypeId));
            
            if (projects == null || projects.isEmpty()) {
                return Result.OK("暂无该类型的工程数据", new ArrayList<>());
            }
            
            List<Map<String, Object>> resultList = new ArrayList<>();
            
            // 遍历所有工程，获取每个工程的最新瞬时流量（累加所有设备的值）
            for (ProjectDevice project : projects) {
                try {
                    // 查询关联的所有设备
                    QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("project_id", project.getId());
                    List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);
                    
                    if (deviceList == null || deviceList.isEmpty()) {
                        continue; // 跳过未关联设备的工程
                    }
                    
                    String monitorName = "瞬时流量";
                    double totalFlow = 0.0;
                    boolean hasValue = false;
                    
                    // 遍历所有设备，累加瞬时流量值
                    for (ManageDevice device : deviceList) {
                        String deviceId = device.getDeviceId();
                        Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);
                        
                        if (!propertiesResult.isSuccess() || propertiesResult.getResult() == null) {
                            continue; // 跳过无法获取属性的设备
                        }
                        
                        JSONArray propertiesArray = propertiesResult.getResult();
                        // 查找瞬时流量属性（检查属性名和描述中是否包含"瞬时流量"）
                        Object flowValue = null;
                        
                        for (int i = 0; i < propertiesArray.size(); i++) {
                            JSONObject property = propertiesArray.getJSONObject(i);
                            if (property != null && property.containsKey("propertyName")) {
                                String propertyName = property.getString("propertyName");
                                // 获取属性描述、标签或名称（可能包含中文）
                                String description = property.getString("description");
                                String label = property.getString("label");
                                String name = property.getString("name");
                                
                                // 检查属性名、描述、标签或名称中是否包含"瞬时流量"
                                boolean isFlow = false;
                                if (propertyName != null) {
                                    isFlow = (propertyName.startsWith("liu_liang") && propertyName.endsWith("_1")) ||
                                            propertyName.contains("瞬时流量");
                                }
                                if (!isFlow && description != null) {
                                    isFlow = description.contains("瞬时流量");
                                }
                                if (!isFlow && label != null) {
                                    isFlow = label.contains("瞬时流量");
                                }
                                if (!isFlow && name != null) {
                                    isFlow = name.contains("瞬时流量");
                                }
                                
                                if (isFlow) {
                                    // 直接从属性中获取当前值
                                    flowValue = property.get("value");
                                    if (flowValue == null) {
                                        // 尝试其他可能的字段名
                                        flowValue = property.get("numberValue");
                                        if (flowValue == null) {
                                            flowValue = property.get("formatValue");
                                        }
                                    }
                                    break;
                                }
                            }
                        }
                        
                        // 累加该设备的瞬时流量值
                        if (flowValue != null) {
                            try {
                                double value = Double.parseDouble(flowValue.toString());
                                totalFlow += value;
                                hasValue = true;
                            } catch (NumberFormatException e) {
                                // 如果转换失败，忽略该值
                            }
                        }
                    }
                    
                    // 如果找到了瞬时流量值，添加到结果列表
                    if (hasValue) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("projectId", project.getId());
                        item.put("projectName", project.getName());
                        item.put("monitorName", monitorName);
                        item.put("monitorValue", totalFlow);
                        resultList.add(item);
                    }
                } catch (Exception e) {
                    // 单个工程处理失败，继续处理下一个
                    System.err.println("处理工程 " + project.getId() + " 失败: " + e.getMessage());
                    continue;
                }
            }
            
            return Result.OK("获取成功", resultList);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取最新瞬时流量失败: " + e.getMessage());
        }
    }

    /**
     * 根据工程类型获取最新出水口压力（一次性查询所有工程）
     * @param projectTypeId 工程类型ID
     * @return 所有工程的最新出水口压力数据列表
     */
    @Operation(summary = "根据工程类型获取最新出水口压力")
    @GetMapping(value = "/getLatestPressureByProjectType")
    public Result<List<Map<String, Object>>> getLatestPressureByProjectType(@RequestParam String projectTypeId) {
        try {
            if (projectTypeId == null || projectTypeId.trim().isEmpty()) {
                return Result.error("工程类型ID不能为空");
            }
            
            // 查询该类型的所有工程
            List<ProjectDevice> projects = projectDeviceService.list(
                    new QueryWrapper<ProjectDevice>().eq("project_type_id", projectTypeId));
            
            if (projects == null || projects.isEmpty()) {
                return Result.OK("暂无该类型的工程数据", new ArrayList<>());
            }
            
            List<Map<String, Object>> resultList = new ArrayList<>();
            
            // 遍历所有工程，获取每个工程的最新出水口压力（累加所有设备的值）
            for (ProjectDevice project : projects) {
                try {
                    // 查询关联的所有设备
                    QueryWrapper<ManageDevice> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("project_id", project.getId());
                    List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);
                    
                    if (deviceList == null || deviceList.isEmpty()) {
                        continue; // 跳过未关联设备的工程
                    }
                    
                    String monitorName = "出水口压力";
                    double totalPressure = 0.0;
                    boolean hasValue = false;
                    
                    // 遍历所有设备，累加出水口压力值
                    for (ManageDevice device : deviceList) {
                        String deviceId = device.getDeviceId();
                        Result<JSONArray> propertiesResult = deviceController.getPropertiesById(deviceId, new String[0]);
                        
                        if (!propertiesResult.isSuccess() || propertiesResult.getResult() == null) {
                            continue; // 跳过无法获取属性的设备
                        }
                        
                        JSONArray propertiesArray = propertiesResult.getResult();
                        // 查找出水口压力属性（检查属性名和描述中是否包含"出水口压力"）
                        Object pressureValue = null;
                        
                        for (int i = 0; i < propertiesArray.size(); i++) {
                            JSONObject property = propertiesArray.getJSONObject(i);
                            if (property != null && property.containsKey("propertyName")) {
                                String propertyName = property.getString("propertyName");
                                // 获取属性描述、标签或名称（可能包含中文）
                                String description = property.getString("description");
                                String label = property.getString("label");
                                String name = property.getString("name");
                                
                                // 检查属性名、描述、标签或名称中是否包含"出水口压力"或"压力"
                                boolean isPressure = false;
                                if (propertyName != null) {
                                    isPressure = propertyName.startsWith("ya_li") || 
                                                propertyName.contains("chu_shui_kou") || 
                                                propertyName.contains("压力") ||
                                                propertyName.contains("出水口压力");
                                }
                                if (!isPressure && description != null) {
                                    isPressure = description.contains("出水口压力") || description.contains("压力");
                                }
                                if (!isPressure && label != null) {
                                    isPressure = label.contains("出水口压力") || label.contains("压力");
                                }
                                if (!isPressure && name != null) {
                                    isPressure = name.contains("出水口压力") || name.contains("压力");
                                }
                                
                                if (isPressure) {
                                    // 直接从属性中获取当前值
                                    pressureValue = property.get("value");
                                    if (pressureValue == null) {
                                        // 尝试其他可能的字段名
                                        pressureValue = property.get("numberValue");
                                        if (pressureValue == null) {
                                            pressureValue = property.get("formatValue");
                                        }
                                    }
                                    break;
                                }
                            }
                        }
                        
                        // 累加该设备的出水口压力值
                        if (pressureValue != null) {
                            try {
                                double value = Double.parseDouble(pressureValue.toString());
                                totalPressure += value;
                                hasValue = true;
                            } catch (NumberFormatException e) {
                                // 如果转换失败，忽略该值
                            }
                        }
                    }
                    
                    // 如果找到了出水口压力值，添加到结果列表
                    if (hasValue) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("projectId", project.getId());
                        item.put("projectName", project.getName());
                        item.put("monitorName", monitorName);
                        item.put("monitorValue", totalPressure);
                        resultList.add(item);
                    }
                } catch (Exception e) {
                    // 单个工程处理失败，继续处理下一个
                    System.err.println("处理工程 " + project.getId() + " 失败: " + e.getMessage());
                    continue;
                }
            }
            
            return Result.OK("获取成功", resultList);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取最新出水口压力失败: " + e.getMessage());
        }
    }
}