package org.htzh.module.management.devices.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.service.DeviceService;
import org.htzh.module.management.devices.entity.DevReportStats;
import org.htzh.module.management.devices.entity.ManageDevice;
import org.htzh.module.management.devices.mapper.ManageDeviceMapper;
import org.htzh.module.management.devices.service.IManageDeviceService;
import org.htzh.module.management.devices.vo.DeviceHistoryDataExportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;

@Service
@Slf4j
public class ManageDeviceServiceImpl extends ServiceImpl<ManageDeviceMapper, ManageDevice> implements IManageDeviceService {

    @Autowired
    private DeviceService deviceService;

    // 常量定义
    private static final List<String> SUPPORTED_SOURCES = Arrays.asList("htzh", "ys");
    private static final String UNDEFINED_SOURCE = "undefined";
    private static final String SOURCE_FIELD = "source";

    @Override
    public JSONArray getDevOptions(List<ManageDevice> deviceList) {
        JSONArray jsonArray = new JSONArray();

        // 1. 分组处理
        Map<String, List<ManageDevice>> sourceGroupMap = groupDevicesBySource(deviceList);

        try {
            // 2. 处理所有支持的来源
            for (String source : SUPPORTED_SOURCES) {
                List<ManageDevice> devices = sourceGroupMap.getOrDefault(source, Collections.emptyList());
                JSONArray sourceDevices = processSource(source, devices);
                jsonArray.addAll(sourceDevices);
            }

            // 3. 处理未定义来源的设备
            handleUndefinedSource(sourceGroupMap);
        } catch (Exception e) {
            log.error("Error processing device options", e);
        }

        return jsonArray;
    }

    private Map<String, List<ManageDevice>> groupDevicesBySource(List<ManageDevice> deviceList) {
        if (deviceList == null || deviceList.isEmpty()) {
            return Collections.emptyMap();
        }

        return deviceList.stream()
                .collect(Collectors.groupingBy(
                        device -> StringUtils.isBlank(device.getSource()) ?
                                UNDEFINED_SOURCE :
                                device.getSource()
                ));
    }

    private JSONArray processSource(String source, List<ManageDevice> devices) {
        JSONArray sourceDevices;

        switch (source) {
            case "htzh":
                sourceDevices = handleHtzhSource(devices);
                break;
            case "ys":
                sourceDevices = handleYsSource(devices);
                break;
            default:
                log.warn("Unhandled source: {}", source);
                sourceDevices = new JSONArray();
        }

        // 为每个设备添加来源标识
        addSourceToDevices(sourceDevices, source);
        return sourceDevices;
    }

    private JSONArray handleHtzhSource(List<ManageDevice> devices) {
        CommonRequestParam param = new CommonRequestParam();

        if (devices != null && !devices.isEmpty()) {
            List<String> validIds = devices.stream()
                    .map(ManageDevice::getDeviceId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            if (!validIds.isEmpty()) {
                String deviceIds = String.join(",", validIds);
                Term term = new Term(Term.Type.or, deviceIds, "nin", "id");
                param.setTerms(Collections.singletonList(term));
                log.debug("Querying htzh devices with exclusion filter: {}", deviceIds);
            }
        }

        JSONArray serviceResult = deviceService.getAll(param);
        return serviceResult != null ? serviceResult : new JSONArray();
    }

    private JSONArray handleYsSource(List<ManageDevice> devices) {
        // TODO: 实现YS源的实际查询逻辑
        JSONArray result = new JSONArray();

        return result;
    }

    private void handleUndefinedSource(Map<String, List<ManageDevice>> sourceGroupMap) {
        List<ManageDevice> undefinedDevices = sourceGroupMap.get(UNDEFINED_SOURCE);
        if (undefinedDevices != null && !undefinedDevices.isEmpty()) {
            log.warn("Found {} devices with undefined source", undefinedDevices.size());
            // 可以扩展处理逻辑，如添加到结果集中并标记为未定义--暂时不需要
        }
    }

    private void addSourceToDevices(JSONArray devices, String source) {
        if (devices == null) return;

        for (Object item : devices) {
            if (item instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> device = (Map<String, Object>) item;
                // 确保不覆盖已有的source字段
                if (!device.containsKey(SOURCE_FIELD)) {
                    device.put(SOURCE_FIELD, source);
                }
            } else {
                // 记录非Map类型的元素信息
                log.warn("Unexpected element type in device list: {}",
                        item != null ? item.getClass().getName() : "null");
            }
        }
    }


    @Override
    public Map<String, Object> devReportStats(List<ManageDevice> deviceList) {
        // 检查deviceList是否为null
        if (deviceList == null) {
            deviceList = new ArrayList<>();
        }
        
        // 构建结果集map和DevReportStatsList，将deviceList.size的值赋给map的total
        Map<String, Object> resultMap = new HashMap<>();
        List<DevReportStats> statsList = new ArrayList<>();
        resultMap.put("total", deviceList.size());

        // 1. 根据deviceList的region属性进行聚合，key为region，value为List<ManageDevice>
        Map<String, List<ManageDevice>> regionGroupMap = deviceList.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        device -> device.getRegion() != null ? device.getRegion() : "未定义"
                ));

        // 如果regionGroupMap为空，直接返回空结果
        if (regionGroupMap.isEmpty()) {
            resultMap.put("normal", 0L);
            resultMap.put("notReported", 0L);
            resultMap.put("notActivated", 0L);
            resultMap.put("reportRate", 0.0);
            resultMap.put("data", statsList);
            return resultMap;
        }
        
        // 2. 根据聚合后结果批量并发调用iot的getDeviceAll接口
        ExecutorService executorService = Executors.newFixedThreadPool(Math.min(regionGroupMap.size(), 10));
        List<Future<DevReportStats>> futureList = new ArrayList<>();

        for (Map.Entry<String, List<ManageDevice>> entry : regionGroupMap.entrySet()) {
            String region = entry.getKey();
            List<ManageDevice> devices = entry.getValue();

            futureList.add(executorService.submit(() -> {
                DevReportStats stats = new DevReportStats();
                stats.setRegion(region);
                stats.setTotal((long) devices.size());

                // 2.1 封装入参
                String deviceIds = devices.stream()
                        .map(ManageDevice::getDeviceId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(","));

                if (deviceIds.isEmpty()) {
                    return stats;
                }

                Term term = new Term(Term.Type.or, deviceIds, "in", "id");
                CommonRequestParam param = new CommonRequestParam();
                param.setTerms(Collections.singletonList(term));

                // 2.2 得到返回结果
                Object result = deviceService.getAll(param);
                if (result == null) {
                    return stats;
                }

                // 假设result是JSONArray类型，这里需要根据实际情况转换
                List<Map<String, Object>> deviceStates = convertToDeviceStates(result);

                // 聚合计数state属性的value种类及个数
                Map<String, Long> stateCountMap = deviceStates.stream()
                        .map(device -> (String) ((Map<String, Object>) device.get("state")).get("value"))
                        .filter(Objects::nonNull)
                        .collect(Collectors.groupingBy(state -> state, Collectors.counting()));

                // 2.3 计算各种状态的设备数量
                long normal = stateCountMap.getOrDefault("online", 0L);
                long notReported = stateCountMap.getOrDefault("offline", 0L);
                long notActivated = stateCountMap.entrySet().stream()
                        .filter(e -> !"online".equals(e.getKey()) && !"offline".equals(e.getKey()))
                        .mapToLong(Map.Entry::getValue)
                        .sum();

                stats.setNormal(normal);
                stats.setNotReported(notReported);
                stats.setNotActivated(notActivated);

                // 计算上报率，保留两位小数
                if (stats.getTotal() > 0) {
                    double reportRate = (double) normal / stats.getTotal();
                    stats.setReportRate((long) BigDecimal.valueOf(reportRate)
                            .setScale(2, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100))
                            .doubleValue());
                }

                return stats;
            }));
        }

        //todo 后期与亿水对接物联网设备增加其数据

        // 等待所有任务完成并收集结果
        for (Future<DevReportStats> future : futureList) {
            try {
                statsList.add(future.get());
            } catch (InterruptedException | ExecutionException e) {
                Thread.currentThread().interrupt();
                log.error("获取设备统计信息失败", e);
            }
        }
        executorService.shutdown();

        // 3. 计算总统计数据
        long totalNormal = statsList.stream().mapToLong(DevReportStats::getNormal).sum();
        long totalNotReported = statsList.stream().mapToLong(DevReportStats::getNotReported).sum();
        long totalNotActivated = statsList.stream().mapToLong(DevReportStats::getNotActivated).sum();

        resultMap.put("normal", totalNormal);
        resultMap.put("notReported", totalNotReported);
        resultMap.put("notActivated", totalNotActivated);

        // 计算总上报率，保留两位小数
        int totalDevices = (int) resultMap.get("total");
        if (totalDevices > 0) {
            double totalReportRate = (double) totalNormal / totalDevices;
            resultMap.put("reportRate", BigDecimal.valueOf(totalReportRate)
                    .setScale(2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue());
        }

        // 4. 把DevReportStatsList赋给map的data
        resultMap.put("data", statsList);

        return resultMap;
    }


    @Override
    public Map<String, Object> getDeviceStatistics() {
        // 获取所有设备ID
        List<ManageDevice> allDevices = this.list();
        
        // 构造返回结果
        Map<String, Object> result = new HashMap<>();
        
        // 提取所有设备的deviceId并用逗号连接
        String deviceIds = allDevices.stream()
                .map(ManageDevice::getDeviceId)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(","));

        // 查询总设备数（传空的param，但增加基于deviceIds的查询条件）
        CommonRequestParam totalParam = new CommonRequestParam();
        if (!deviceIds.isEmpty()) {
            Term totalTerm = new Term(Term.Type.or, deviceIds, "in", "id");
            totalParam.setTerms(Collections.singletonList(totalTerm));
        }
        Object totalResult = deviceService.getAll(totalParam);
        int total = 0;
        if (totalResult instanceof List) {
            total = ((List<?>) totalResult).size();
        }
        
        // 查询正常运行设备数
        CommonRequestParam normalParam = new CommonRequestParam();
        List<Term> normalTerms = new ArrayList<>();
        // 添加基于deviceIds的查询条件
        if (!deviceIds.isEmpty()) {
            Term idTerm = new Term(Term.Type.or, deviceIds, "in", "id");
            normalTerms.add(idTerm);
        }
        // 添加基于state的查询条件
        Term stateTerm = new Term(Term.Type.and, "online", "eq", "state");
        normalTerms.add(stateTerm);
        
        normalParam.setTerms(normalTerms);
        Object normalResult = deviceService.getAll(normalParam);
        int normalRunning = 0;
        if (normalResult instanceof List) {
            normalRunning = ((List<?>) normalResult).size();
        }
        
        // 计算设备完好率（正常运行设备数/总设备数）
        double integrityRate = total > 0 ? (double) normalRunning / total : 0;
        
        // 格式化为百分比形式，保留2位小数
        double integrityRatePercent = new BigDecimal(integrityRate * 100)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
        
        result.put("total", total);
        result.put("normalRunning", normalRunning);
        result.put("integrityRate", integrityRatePercent);
        
        return result;
    }
    
    @Override
    public IPage<ManageDevice> enhancePageList(IPage<ManageDevice> pageList) {
        // 获取当前页的设备列表
        List<ManageDevice> records = pageList.getRecords();
        
        if (records == null || records.isEmpty()) {
            return pageList;
        }
        
        // 调用增强列表方法处理
        List<ManageDevice> enhancedRecords = enhanceDeviceList(records);
        pageList.setRecords(enhancedRecords);
        
        return pageList;
    }
    
    @Override
    public List<ManageDevice> enhanceDeviceList(List<ManageDevice> deviceList) {
        return enhanceDeviceList(deviceList, null);
    }
    
    @Override
    public List<ManageDevice> enhanceDeviceList(List<ManageDevice> deviceList, String onlineStatus) {
        if (deviceList == null || deviceList.isEmpty()) {
            return deviceList;
        }
        
        // 收集所有设备ID
        List<String> deviceIds = deviceList.stream()
                .map(ManageDevice::getDeviceId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        if (deviceIds.isEmpty()) {
            return deviceList;
        }
        
        // 构造查询参数，通过设备ID列表查询物联网接口
        String deviceIdStr = String.join(",", deviceIds);
        CommonRequestParam param = new CommonRequestParam();
        List<Term> terms = new ArrayList<>();
        
        // 添加设备ID查询条件
        Term idTerm = new Term(Term.Type.or, deviceIdStr, "in", "id");
        terms.add(idTerm);
        
        // 如果前端传递了onlineStatus参数，则添加状态过滤条件
        if (onlineStatus != null && !onlineStatus.isEmpty()) {
            Term statusTerm = new Term(Term.Type.and, onlineStatus, "eq", "state");
            terms.add(statusTerm);
            log.info("添加状态过滤条件: state = {}", onlineStatus);
        }
        
        param.setTerms(terms);
        
        // 调用物联网接口获取设备详细信息
        Object result = deviceService.getAll(param);
        
        if (result instanceof List) {
            List<Map<String, Object>> deviceDetails = (List<Map<String, Object>>) result;
            
            // 创建deviceId到设备详细信息的映射
            Map<String, Map<String, Object>> deviceDetailMap = deviceDetails.stream()
                    .filter(Objects::nonNull)
                    .filter(device -> device.get("id") != null)
                    .collect(Collectors.toMap(
                        device -> (String) device.get("id"),
                        device -> device,
                        (existing, replacement) -> existing
                    ));
            
            // 为每个设备赋值物联网接口返回的详细信息
            // 如果有状态过滤条件，只保留符合状态的设备
            List<ManageDevice> filteredDevices = new ArrayList<>();
            for (ManageDevice device : deviceList) {
                String deviceId = device.getDeviceId();
                if (deviceId != null && deviceDetailMap.containsKey(deviceId)) {
                    Map<String, Object> detail = deviceDetailMap.get(deviceId);
                    // 从detail中提取state的value值并设置到设备的onlineStatus字段
                    device.setPublishTime(String.valueOf(detail.get("registryTime")));
                    Object stateObj = detail.get("state");
                    if (stateObj instanceof Map) {
                        Map<String, Object> stateMap = (Map<String, Object>) stateObj;
                        Object valueObj = stateMap.get("value");
                        String currentState = String.valueOf(valueObj);
                        device.setOnlineStatus(currentState);
                        
                        // 如果有状态过滤条件，只添加符合条件的设备
                        if (onlineStatus != null && !onlineStatus.isEmpty()) {
                            if (onlineStatus.equals(currentState)) {
                                filteredDevices.add(device);
                            }
                        } else {
                            // 没有状态过滤条件时，添加所有设备
                            filteredDevices.add(device);
                        }
                    }
                } else if (onlineStatus == null || onlineStatus.isEmpty()) {
                    // 物联网接口没有返回该设备信息，且没有状态过滤条件时也添加
                    filteredDevices.add(device);
                }
            }
            
            // 如果有状态过滤，返回过滤后的列表
            if (onlineStatus != null && !onlineStatus.isEmpty()) {
                log.info("状态过滤后设备数量: {} (原始数量: {})", filteredDevices.size(), deviceList.size());
                return filteredDevices;
            }
        }
        
        return deviceList;
    }

    // 辅助方法：将结果转换为设备状态列表
    private List<Map<String, Object>> convertToDeviceStates(Object result) {
        // 需要根据实际情况调整
        List<Map<String, Object>> states = new ArrayList<>();
        if (result instanceof List) {
            for (Object item : (List<?>) result) {
                if (item instanceof Map) {
                    states.add((Map<String, Object>) item);
                }
            }
        }
        return states;
    }

    @Override
    public IPage<Map<String, Object>> getDeviceHistoryData(String deviceId, String beginTime, String endTime, Integer pageNo, Integer pageSize) {
        // 构造查询参数
        CommonRequestParam param = new CommonRequestParam();
        List<Term> terms = new ArrayList<>();
        
//        // 添加设备ID条件
//        if (StringUtils.isNotBlank(deviceId)) {
//            Term idTerm = new Term(Term.Type.and, deviceId, "eq", "id");
//            terms.add(idTerm);
//        }
        
        // 添加时间范围条件
        if (StringUtils.isNotBlank(beginTime)) {
            Term beginTimeTerm = new Term(Term.Type.and, beginTime, "gte", "createTime");
            terms.add(beginTimeTerm);
        }
        
        if (StringUtils.isNotBlank(endTime)) {
            Term endTimeTerm = new Term(Term.Type.and, endTime, "lte", "createTime");
            terms.add(endTimeTerm);
        }
        
        param.setTerms(terms);
        
        // 设置分页参数
        int pageIndex = pageNo-1;
        param.setPageIndex(pageNo-1);
        param.setPageSize(pageSize);
        
        // 调用物联网接口获取设备历史数据
        // 先获取设备的所有属性值
        JSONArray propertiesArray = deviceService.getPropertiesById(deviceId, new String[0]);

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

        // 5. 获取历史数据并按时间分组
        Map<Long, Map<String, Object>> timeGroupedData = new LinkedHashMap<>();

        // 分页信息（从第一个属性的查询结果中获取）
        Integer total = 0;

        // 为每个属性获取历史数据
        for (String propertyName : propertyNames) {
            try {
                CommonRequestParam historyParam = param;

                JSONObject historyData = deviceService.getPropertyHisById(
                        deviceId, propertyName, historyParam);

                    if (historyData != null && historyData.containsKey("data")) {
                        // 获取分页信息（只取第一个属性的分页信息）
                        if (pageIndex == 1 && total == 0) {
                            pageIndex = historyData.getInteger("pageIndex");
                            pageSize = historyData.getInteger("pageSize");
                            total = historyData.getInteger("total");
                        }

                        if (total ==0){
                            total += historyData.getInteger("total");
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
                                    record.put("properties", new HashMap<String, Object>());
                                    return record;
                                });

                                // 添加属性数据
                                @SuppressWarnings("unchecked")
                                Map<String, Object> properties = (Map<String, Object>) timeRecord.get("properties");
                                Map<String, Object> propertyData = new HashMap<>();
                                propertyData.put("propertyName", historyItem.getString("propertyName"));
                                propertyData.put("formatValue", historyItem.getString("formatValue"));
                                propertyData.put("propertyCode", historyItem.getString("property"));

                                properties.put(propertyName, propertyData);
                            }
                        }
                    }

            } catch (Exception e) {
                // 异常处理，不影响其他属性
            }
        }

        // 6. 转换为列表并按时间排序
        List<Map<String, Object>> resultList = new ArrayList<>(timeGroupedData.values());
        resultList.sort((a, b) -> {
            Long timestampA = (Long) a.get("timestamp");
            Long timestampB = (Long) b.get("timestamp");
            return timestampB.compareTo(timestampA); // 降序排列
        });


        // 构造返回的分页数据
        IPage<Map<String, Object>> page = new Page<>(pageIndex, pageSize);
        page.setTotal(total);
        page.setRecords(resultList);

        
        return page;
    }
    
    @Override
    public IPage<ManageDevice> getOfflineDevicePage(List<ManageDevice> deviceList, Integer pageNo, Integer pageSize) {
        // 检查deviceList是否为null
        if (deviceList == null) {
            deviceList = new ArrayList<>();
        }
        
        // 参数校验
        if (pageNo == null || pageNo <= 0) {
            pageNo = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }
        
        // 1. 过滤出有效的设备（有deviceId的设备）
        List<ManageDevice> validDevices = deviceList.stream()
                .filter(Objects::nonNull)
                .filter(device -> device.getDeviceId() != null && !device.getDeviceId().trim().isEmpty())
                .collect(Collectors.toList());
        
        if (validDevices.isEmpty()) {
            // 返回空的分页结果
            Page<ManageDevice> emptyPage = new Page<>(pageNo, pageSize);
            emptyPage.setTotal(0L);
            emptyPage.setRecords(new ArrayList<>());
            return emptyPage;
        }
        
        // 2. 构造查询参数，通过设备ID列表查询物联网接口
        String deviceIds = validDevices.stream()
                .map(ManageDevice::getDeviceId)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(","));
        
        CommonRequestParam param = new CommonRequestParam();
        Term term = new Term(Term.Type.or, deviceIds, "in", "id");
        param.setTerms(Collections.singletonList(term));
        
        // 3. 调用物联网接口获取设备详细信息
        Object result = deviceService.getAll(param);
        List<ManageDevice> offlineDevices = new ArrayList<>();
        
        if (result instanceof List) {
            List<Map<String, Object>> deviceDetails = (List<Map<String, Object>>) result;
            
            // 创建deviceId到设备对象的映射
            Map<String, ManageDevice> deviceMap = validDevices.stream()
                    .collect(Collectors.toMap(
                        ManageDevice::getDeviceId,
                        device -> device,
                        (existing, replacement) -> existing
                    ));
            
            // 4. 过滤出状态为不在线的设备
            for (Map<String, Object> detail : deviceDetails) {
                if (detail == null || detail.get("id") == null) {
                    continue;
                }
                
                String deviceId = (String) detail.get("id");
                ManageDevice device = deviceMap.get(deviceId);
                
                if (device != null) {
                    // 设置设备的物联网相关信息
                    device.setPublishTime(String.valueOf(detail.get("registryTime")));
                    Object stateObj = detail.get("state");
                    
                    if (stateObj instanceof Map) {
                        Map<String, Object> stateMap = (Map<String, Object>) stateObj;
                        Object valueObj = stateMap.get("value");
                        String stateValue = String.valueOf(valueObj);
                        device.setOnlineStatus(stateValue);
                        
                        // 只保留状态为不在线的设备
                        if ("offline".equalsIgnoreCase(stateValue)) {
                            offlineDevices.add(device);
                        }
                    }
                }
            }
        }
        
        // 5. 执行分页
        int total = offlineDevices.size();
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);
        
        List<ManageDevice> pageRecords;
        if (startIndex >= total) {
            pageRecords = new ArrayList<>();
        } else {
            pageRecords = offlineDevices.subList(startIndex, endIndex);
        }
        
        // 6. 构造返回的分页数据
        Page<ManageDevice> page = new Page<>(pageNo, pageSize);
        page.setTotal((long) total);
        page.setRecords(pageRecords);
        
        return page;
    }
    
    @Override
    public List<ManageDevice> exportOfflineDevices(List<ManageDevice> deviceList) {
        // 检查deviceList是否为null
        if (deviceList == null) {
            return new ArrayList<>();
        }
        
        // 1. 过滤出有效的设备（有deviceId的设备）
        List<ManageDevice> validDevices = deviceList.stream()
                .filter(Objects::nonNull)
                .filter(device -> device.getDeviceId() != null && !device.getDeviceId().trim().isEmpty())
                .collect(Collectors.toList());
        
        if (validDevices.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 2. 构造查询参数，通过设备ID列表查询物联网接口
        String deviceIds = validDevices.stream()
                .map(ManageDevice::getDeviceId)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(","));
        
        CommonRequestParam param = new CommonRequestParam();
        Term term = new Term(Term.Type.or, deviceIds, "in", "id");
        param.setTerms(Collections.singletonList(term));
        
        // 3. 调用物联网接口获取设备详细信息
        Object result = deviceService.getAll(param);
        List<ManageDevice> offlineDevices = new ArrayList<>();
        
        if (result instanceof List) {
            List<Map<String, Object>> deviceDetails = (List<Map<String, Object>>) result;
            
            // 创建deviceId到设备对象的映射
            Map<String, ManageDevice> deviceMap = validDevices.stream()
                    .collect(Collectors.toMap(
                        ManageDevice::getDeviceId,
                        device -> device,
                        (existing, replacement) -> existing
                    ));
            
            // 4. 过滤出状态为不在线的设备
            for (Map<String, Object> detail : deviceDetails) {
                if (detail == null || detail.get("id") == null) {
                    continue;
                }
                
                String deviceId = (String) detail.get("id");
                ManageDevice device = deviceMap.get(deviceId);
                
                if (device != null) {
                    // 设置设备的物联网相关信息
                    device.setPublishTime(String.valueOf(detail.get("registryTime")));
                    Object stateObj = detail.get("state");
                    
                    if (stateObj instanceof Map) {
                        Map<String, Object> stateMap = (Map<String, Object>) stateObj;
                        Object valueObj = stateMap.get("value");
                        String stateValue = String.valueOf(valueObj);
                        device.setOnlineStatus(stateValue);
                        
                        // 只保留状态为不在线的设备
                        if ("offline".equalsIgnoreCase(stateValue)) {
                            offlineDevices.add(device);
                        }
                    }
                }
            }
        }
        
        return offlineDevices;
    }
    
    @Override
    public List<DeviceHistoryDataExportVO> exportDeviceHistoryData(String deviceId, String beginTime, String endTime) throws Exception {
        // 数据量限制，防止导出过多数据
        final int MAX_EXPORT_SIZE = 10000; // 最大导出数据量
        
        // 构造查询参数
        CommonRequestParam param = new CommonRequestParam();
        List<Term> terms = new ArrayList<>();
        
        // 添加时间范围条件
        if (StringUtils.isNotBlank(beginTime)) {
            Term beginTimeTerm = new Term(Term.Type.and, beginTime, "gte", "createTime");
            terms.add(beginTimeTerm);
        }
        
        if (StringUtils.isNotBlank(endTime)) {
            Term endTimeTerm = new Term(Term.Type.and, endTime, "lte", "createTime");
            terms.add(endTimeTerm);
        }
        
        param.setTerms(terms);
        
        // 先检查数据总量
        param.setPageIndex(0);
        param.setPageSize(1); // 只查询一条记录来获取总数
        
        // 调用物联网接口获取设备的所有属性值
        JSONArray propertiesArray = deviceService.getPropertiesById(deviceId, new String[0]);
        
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
        
        // 检查第一个属性的数据总量
        if (!propertyNames.isEmpty()) {
            String firstProperty = propertyNames.get(0);
            JSONObject totalCountData = deviceService.getPropertyHisById(deviceId, firstProperty, param);
            if (totalCountData != null && totalCountData.containsKey("total")) {
                Integer total = totalCountData.getInteger("total");
                if (total != null && total > MAX_EXPORT_SIZE) {
                    throw new Exception("数据量过大，请尝试缩小查询时间范围");
                }
            }
        }
        
        // 获取完整数据
        param.setPageIndex(0);
        param.setPageSize(MAX_EXPORT_SIZE); // 设置较大的页大小以获取所有数据
        
        // 5. 获取历史数据并按时间分组
        Map<Long, Map<String, Object>> timeGroupedData = new LinkedHashMap<>();
        
        // 为每个属性获取历史数据
        for (String propertyName : propertyNames) {
            try {
                JSONObject historyData = deviceService.getPropertyHisById(deviceId, propertyName, param);
                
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
                                record.put("properties", new HashMap<String, Object>());
                                return record;
                            });
                            
                            // 添加属性数据
                            @SuppressWarnings("unchecked")
                            Map<String, Object> properties = (Map<String, Object>) timeRecord.get("properties");
                            Map<String, Object> propertyData = new HashMap<>();
                            propertyData.put("propertyName", historyItem.getString("propertyName"));
                            propertyData.put("formatValue", historyItem.getString("formatValue"));
                            propertyData.put("propertyCode", historyItem.getString("property"));
                            
                            properties.put(propertyName, propertyData);
                        }
                    }
                }
            } catch (Exception e) {
                log.error("获取属性 {} 的历史数据失败", propertyName, e);
                // 继续处理其他属性
            }
        }
        
        // 6. 转换为VO列表并按时间排序
        List<DeviceHistoryDataExportVO> resultList = new ArrayList<>();
        List<Map<String, Object>> sortedRecords = new ArrayList<>(timeGroupedData.values());
        sortedRecords.sort((a, b) -> {
            Long timestampA = (Long) a.get("timestamp");
            Long timestampB = (Long) b.get("timestamp");
            return timestampB.compareTo(timestampA); // 降序排列
        });
        
        // 转换为VO格式
        for (Map<String, Object> record : sortedRecords) {
            Long timestamp = (Long) record.get("timestamp");
            String timeStr = (String) record.get("timeStr");

            // 构建数据JSON数组
            @SuppressWarnings("unchecked")
            Map<String, Object> properties = (Map<String, Object>) record.get("properties");
            JSONArray dataArray = new JSONArray();

            if (properties != null) {
                for (Map.Entry<String, Object> entry : properties.entrySet()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> propertyData = (Map<String, Object>) entry.getValue();
                    JSONObject dataItem = new JSONObject();
                    dataItem.put("name", propertyData.get("propertyName"));
                    dataItem.put("formatValue", propertyData.get("formatValue"));
                    dataArray.add(dataItem);
                }
            }

            DeviceHistoryDataExportVO vo = new DeviceHistoryDataExportVO();
            vo.setTimestamp(timestamp);
            vo.setTimeStr(timeStr);
            vo.setDataJson(dataArray.toJSONString());
            resultList.add(vo);
        }

        return resultList;
    }
}