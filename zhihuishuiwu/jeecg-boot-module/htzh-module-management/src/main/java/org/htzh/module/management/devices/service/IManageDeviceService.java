package org.htzh.module.management.devices.service;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.htzh.module.management.devices.entity.ManageDevice;
import com.baomidou.mybatisplus.extension.service.IService;
import org.htzh.module.management.devices.vo.DeviceHistoryDataExportVO;

import java.util.List;
import java.util.Map;

public interface IManageDeviceService extends IService<ManageDevice> {

    Map<String, Object> devReportStats(List<ManageDevice> deviceList);

    JSONArray getDevOptions(List<ManageDevice> deviceList);
    
    /**
     * 获取设备统计信息（总数、正常运行数、完好率）
     * @return
     */
    Map<String, Object> getDeviceStatistics();
    
    /**
     * 增强分页列表数据，调用物联网接口为每条数据赋值
     * @param pageList 原始分页数据
     * @return 增强后的分页数据
     */
    IPage<ManageDevice> enhancePageList(IPage<ManageDevice> pageList);
    
    /**
     * 增强设备列表数据，调用物联网接口为每条数据赋值
     * @param deviceList 原始设备列表
     * @return 增强后的设备列表
     */
    List<ManageDevice> enhanceDeviceList(List<ManageDevice> deviceList);
    
    /**
     * 增强设备列表数据，调用物联网接口为每条数据赋值，支持状态过滤
     * @param deviceList 原始设备列表
     * @param onlineStatus 在线状态参数，如果为空则不过滤
     * @return 增强后的设备列表
     */
    List<ManageDevice> enhanceDeviceList(List<ManageDevice> deviceList, String onlineStatus);
    
    /**
     * 根据deviceId获取设备历史数据分页列表
     *
     * @param deviceId  设备ID
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @param pageNo    页码
     * @param pageSize  每页大小
     * @return 设备历史数据分页列表
     */
    IPage<Map<String, Object>> getDeviceHistoryData(String deviceId, String beginTime, String endTime, Integer pageNo, Integer pageSize);
    
    /**
     * 获取不在线设备分页列表
     * 根据传入的设备列表过滤出状态为不在线的设备，并返回分页结果
     *
     * @param deviceList 设备列表
     * @param pageNo     页码
     * @param pageSize   每页大小
     * @return 不在线设备的分页列表
     */
    IPage<ManageDevice> getOfflineDevicePage(List<ManageDevice> deviceList, Integer pageNo, Integer pageSize);
    
    /**
     * 导出不在线设备数据
     * 根据传入的设备列表过滤出状态为不在线的设备，并返回完整列表用于导出
     *
     * @param deviceList 设备列表
     * @return 不在线设备的完整列表
     */
    List<ManageDevice> exportOfflineDevices(List<ManageDevice> deviceList);
    
    /**
     * 导出设备历史数据
     * 根据设备ID和时间范围导出CSV格式的历史数据
     *
     * @param deviceId  设备ID
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @return 设备历史数据列表(VO格式)
     * @throws Exception 当数据量过大时抛出异常
     */
    List<DeviceHistoryDataExportVO> exportDeviceHistoryData(String deviceId, String beginTime, String endTime) throws Exception;
}