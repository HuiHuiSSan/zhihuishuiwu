package org.htzh.module.management.devices.controller;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.htzh.module.management.devices.entity.ManageDevice;
import org.htzh.module.management.devices.service.IManageDeviceService;
import org.htzh.module.management.devices.vo.DeviceHistoryDataExportVO;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecgframework.poi.excel.ExcelExportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.ArrayList;

/**
 * @Description: manage_device
 * @Author: jeecg-boot
 * @Date: 2025-07-03
 * @Version: V1.0
 */
@Tag(name = "manage_device")
@RestController
@RequestMapping("/management/manageDevice")
@Slf4j
public class ManageDeviceController extends JeecgController<ManageDevice, IManageDeviceService> {
    @Autowired
    private IManageDeviceService manageDeviceService;

    /**
     * 分页列表查询 - 按在线状态排序
     *
     * @param manageDevice
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "manage_device-分页列表查询")
    @Operation(summary = "manage_device-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<ManageDevice>> queryPageList(ManageDevice manageDevice,
                                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                     HttpServletRequest req) {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        customeRuleMap.put("projectTypeId", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("communicationProtocol", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("projectId", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);//行政区划
        customeRuleMap.put("deviceName", QueryRuleEnum.LIKE);
        QueryWrapper<ManageDevice> queryWrapper = QueryGenerator.initQueryWrapper(manageDevice, req.getParameterMap(), customeRuleMap);
        log.info("生成的查询条件: {}", queryWrapper.getCustomSqlSegment());

        // 手动添加deviceName的查询条件以确保正确处理
        if (manageDevice.getDeviceName() != null && !manageDevice.getDeviceName().isEmpty()) {
            queryWrapper.like("device_name", manageDevice.getDeviceName());
        }

        // 全量查询符合条件的数据
        List<ManageDevice> allDevices = manageDeviceService.list(queryWrapper);
        log.info("全量查询到 {} 条设备数据", allDevices.size());

        // 调用物联网接口，为所有数据赋值并获取在线状态
        // 如果前端传递了onlineStatus参数，则在物联网查询时加入状态过滤条件
        List<ManageDevice> enhancedDevices = manageDeviceService.enhanceDeviceList(allDevices, manageDevice.getOnlineStatus());
        
        // 按在线状态排序：在线设备在前
        enhancedDevices.sort((device1, device2) -> {
            boolean isOnline1 = "online".equals(device1.getOnlineStatus());
            boolean isOnline2 = "online".equals(device2.getOnlineStatus());
            
            if (isOnline1 && !isOnline2) {
                return -1; // device1 在前
            } else if (!isOnline1 && isOnline2) {
                return 1;  // device2 在前
            } else {
                return 0;  // 状态相同，保持原有顺序
            }
        });

        // 手动分页
        int totalCount = enhancedDevices.size();
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCount);
        
        List<ManageDevice> pagedDevices = new ArrayList<>();
        if (startIndex < totalCount) {
            pagedDevices = enhancedDevices.subList(startIndex, endIndex);
        }
        
        // 构造分页结果
        IPage<ManageDevice> pageResult = new Page<>(pageNo, pageSize);
        pageResult.setRecords(pagedDevices);
        pageResult.setTotal(totalCount);
        pageResult.setSize(pageSize);
        pageResult.setCurrent(pageNo);
        
        log.info("分页结果：第{}页，共{}条记录", pageNo, totalCount);
        
        return Result.OK(pageResult);
    }

    @Operation(summary = "manage_device-全量查询")
    @GetMapping(value = "/listAll")
    public Result<List<ManageDevice>> queryListAll(ManageDevice manageDevice,
                                                   HttpServletRequest req) {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        customeRuleMap.put("projectTypeId", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("communicationProtocol", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);//行政区划
        QueryWrapper<ManageDevice> queryWrapper = QueryGenerator.initQueryWrapper(manageDevice, req.getParameterMap(), customeRuleMap);
        List<ManageDevice> pageList = manageDeviceService.list(queryWrapper);
        return Result.OK(pageList);
    }

    @Operation(summary = "manage_device-获取远端设备Options")
    @GetMapping(value = "/getDevOptions")
    public Result<JSONArray> getDevOptions() {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        List<ManageDevice> hasDevList = manageDeviceService.list();

        JSONArray devOptions = manageDeviceService.getDevOptions(hasDevList);

        return Result.OK(devOptions);
    }

    @Operation(summary = "manage_device-上报统计")
    @PostMapping(value = "/reportStats")
    public Result<Map<String, Object>> DevReportStats(@RequestBody ManageDevice manageDevice,
                                                      HttpServletRequest req) {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        customeRuleMap.put("projectTypeId", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("communicationProtocol", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);//行政区划
        QueryWrapper<ManageDevice> queryWrapper = QueryGenerator.initQueryWrapper(manageDevice, req.getParameterMap(), customeRuleMap);
        List<ManageDevice> deviceList = manageDeviceService.list(queryWrapper);

        Map<String, Object> devReportStatsMap = manageDeviceService.devReportStats(deviceList);

        return Result.OK(devReportStatsMap);
    }

    /**
     * 设备统计信息（总数、正常运行数、完好率）
     *
     * @return
     */
    @Operation(summary = "设备统计信息")
    @GetMapping(value = "/deviceStatistics")
    public Result<Map<String, Object>> getDeviceStatistics() {
        Map<String, Object> statistics = manageDeviceService.getDeviceStatistics();
        return Result.OK(statistics);
    }


    /**
     * 根据deviceId获取设备历史数据分页列表
     *
     * @param deviceId
     * @param beginTime
     * @param endTime
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Operation(summary = "设备历史数据-分页列表查询")
    @GetMapping(value = "/deviceHistoryData")
    public Result<IPage<Map<String, Object>>> queryDeviceHistoryData(
            @RequestParam(name = "deviceId") String deviceId,
            @RequestParam(name = "beginTime", required = false) String beginTime,
            @RequestParam(name = "endTime", required = false) String endTime,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        IPage<Map<String, Object>> pageList = manageDeviceService.getDeviceHistoryData(deviceId, beginTime, endTime, pageNo, pageSize);
        return Result.OK(pageList);
    }

    /**
     * 获取不在线设备分页列表
     *
     * @param manageDevice 查询条件
     * @param pageNo 页码
     * @param pageSize 每页大小
     * @param req 请求对象
     * @return 不在线设备的分页列表
     */
    @Operation(summary = "不在线设备-分页列表查询")
    @PostMapping(value = "/offlineDevicePage")
    public Result<IPage<ManageDevice>> getOfflineDevicePage(
            @RequestBody(required = false) ManageDevice manageDevice,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {

        // 构造查询条件
        Map<String, QueryRuleEnum> customRuleMap = new HashMap<>();
        customRuleMap.put("projectTypeId", QueryRuleEnum.LIKE_WITH_OR);
        customRuleMap.put("communicationProtocol", QueryRuleEnum.LIKE_WITH_OR);
        customRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);
        customRuleMap.put("deviceName", QueryRuleEnum.LIKE);

        QueryWrapper<ManageDevice> queryWrapper = QueryGenerator.initQueryWrapper(
                manageDevice != null ? manageDevice : new ManageDevice(),
                req.getParameterMap(),
                customRuleMap);

        // 手动添加deviceName的查询条件
        if (manageDevice != null && manageDevice.getDeviceName() != null && !manageDevice.getDeviceName().isEmpty()) {
            queryWrapper.like("device_name", manageDevice.getDeviceName());
        }

        // 获取符合条件的所有设备
        List<ManageDevice> allDevices = manageDeviceService.list(queryWrapper);

        // 调用服务方法获取不在线设备的分页结果
        IPage<ManageDevice> pageList = manageDeviceService.getOfflineDevicePage(allDevices, pageNo, pageSize);

        return Result.OK(pageList);
    }

    /**
     * 导出不在线设备数据
     *
     * @param manageDevice 查询条件
     * @param request 请求对象
     * @return 导出结果
     */
    @Operation(summary = "导出不在线设备数据")
    @RequestMapping(value = "/exportOfflineDevices")
    public ModelAndView exportOfflineDevices(
            ManageDevice manageDevice,
            HttpServletRequest request) {

        try {
            // 构造查询条件
            Map<String, QueryRuleEnum> customRuleMap = new HashMap<>();
            customRuleMap.put("projectTypeId", QueryRuleEnum.LIKE_WITH_OR);
            customRuleMap.put("communicationProtocol", QueryRuleEnum.LIKE_WITH_OR);
            customRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);
            customRuleMap.put("deviceName", QueryRuleEnum.LIKE);

            QueryWrapper<ManageDevice> queryWrapper = QueryGenerator.initQueryWrapper(
                    manageDevice != null ? manageDevice : new ManageDevice(),
                    request.getParameterMap(),
                    customRuleMap);

            // 手动添加deviceName的查询条件
            if (manageDevice != null && manageDevice.getDeviceName() != null && !manageDevice.getDeviceName().isEmpty()) {
                queryWrapper.like("device_name", manageDevice.getDeviceName());
            }

            // 获取符合条件的所有设备
            List<ManageDevice> allDevices = manageDeviceService.list(queryWrapper);

            // 调用服务方法获取不在线设备的完整列表
            List<ManageDevice> offlineDevices = manageDeviceService.exportOfflineDevices(allDevices);

            // 手动构建导出ModelAndView
            ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
            mv.addObject(NormalExcelConstants.FILE_NAME, "未上报设备数据");
            mv.addObject(NormalExcelConstants.CLASS, ManageDevice.class);

            ExportParams exportParams = new ExportParams("未上报设备数据报表", "导出时间:" + new Date(), "未上报设备");
            mv.addObject(NormalExcelConstants.PARAMS, exportParams);
            mv.addObject(NormalExcelConstants.DATA_LIST, offlineDevices);

            return mv;

        } catch (Exception e) {
            log.error("导出不在线设备数据失败", e);
            // 返回错误页面或错误信息
            ModelAndView modelAndView = new ModelAndView();
            modelAndView.addObject("message", "导出失败: " + e.getMessage());
            modelAndView.setViewName("error");
            return modelAndView;
        }
    }

    /**
     * 导出设备历史数据
     *
     * @param deviceId  设备ID
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @param request   请求对象
     * @return CSV导出结果
     */
    @Operation(summary = "导出设备历史数据")
    @GetMapping(value = "/exportDeviceHistoryData")
    // @RequiresPermissions("management:manage_device:exportDeviceHistory") // 暂时移除权限注解用于测试
    public ModelAndView exportDeviceHistoryData(
            @RequestParam(name = "deviceId") String deviceId,
            @RequestParam(name = "beginTime", required = false) String beginTime,
            @RequestParam(name = "endTime", required = false) String endTime,
            HttpServletRequest request) {

        try {
            // 参数校验
            if (StringUtils.isBlank(deviceId)) {
                ModelAndView errorMv = new ModelAndView();
                errorMv.addObject("message", "设备ID不能为空");
                errorMv.setViewName("error");
                return errorMv;
            }
            
            // 调用服务方法获取设备历史数据（已转换为VO格式）
            List<DeviceHistoryDataExportVO> exportDataList = manageDeviceService.exportDeviceHistoryData(deviceId, beginTime, endTime);
            
            // 手动构建导出ModelAndView


            ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
            mv.addObject(NormalExcelConstants.FILE_NAME, "设备历史数据_" + deviceId);
            mv.addObject(NormalExcelConstants.CLASS, DeviceHistoryDataExportVO.class);
            
            ExportParams exportParams = new ExportParams("设备历史数据报表", "导出时间:" + new Date(), "设备历史数据");
            mv.addObject(NormalExcelConstants.PARAMS, exportParams);
            mv.addObject(NormalExcelConstants.DATA_LIST, exportDataList);

            return mv;
            
        } catch (Exception e) {
            log.error("导出设备历史数据失败", e);
            // 返回错误信息
            ModelAndView modelAndView = new ModelAndView();
            modelAndView.addObject("message", e.getMessage());
            modelAndView.setViewName("error");
            return modelAndView;
        }
    }

    /**
     *   添加
     *
     * @param manageDevice
     * @return
     */
    @AutoLog(value = "manage_device-添加")
    @Operation(summary = "manage_device-添加")
    @RequiresPermissions("management:manage_device:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody ManageDevice manageDevice) {
        manageDeviceService.save(manageDevice);
        return Result.OK("添加成功！");
    }

    /**
     *  编辑
     *
     * @param manageDevice
     * @return
     */
    @AutoLog(value = "manage_device-编辑")
    @Operation(summary = "manage_device-编辑")
    @RequiresPermissions("management:manage_device:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody ManageDevice manageDevice) {
        manageDeviceService.updateById(manageDevice);
        return Result.OK("编辑成功!");
    }

    /**
     *   通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "manage_device-通过id删除")
    @Operation(summary = "manage_device-通过id删除")
    @RequiresPermissions("management:manage_device:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        manageDeviceService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     *  批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "manage_device-批量删除")
    @Operation(summary = "manage_device-批量删除")
    @RequiresPermissions("management:manage_device:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.manageDeviceService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "manage_device-通过id查询")
    @Operation(summary = "manage_device-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<ManageDevice> queryById(@RequestParam(name = "id", required = true) String id) {
        ManageDevice manageDevice = manageDeviceService.getById(id);
        if (manageDevice == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(manageDevice);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param manageDevice
     */
    @RequiresPermissions("management:manage_device:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ManageDevice manageDevice) {
        return super.exportXls(request, manageDevice, ManageDevice.class, "manage_device");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("management:manage_device:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ManageDevice.class);
    }

}