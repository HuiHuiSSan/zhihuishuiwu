package org.htzh.module.alarm.alarmRecord.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmHandleInfo;
import org.htzh.module.alarm.alarmRecord.entity.AlarmRecord;
import org.htzh.module.alarm.alarmRecord.service.IAlarmRecordService;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description: 告警记录
 * @Author: jeecg-boot
 * @Date: 2025-07-25
 * @Version: V1.0
 */
@Tag(name = "告警记录")
@RestController
@RequestMapping("/alarmRecord/alarmRecord")
@Slf4j
public class AlarmRecordController {
    @Autowired
    private IAlarmRecordService alarmRecordService;

    /**
     * 分页列表查询
     *
     * @param alarmRecord
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "告警记录-分页列表查询")
    @Operation(summary = "告警记录-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<AlarmRecord>> queryPageList(AlarmRecord alarmRecord,
                                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                    HttpServletRequest req) {
        Page<AlarmRecord> page = new Page<AlarmRecord>(pageNo, pageSize);
        IPage<AlarmRecord> pageList = alarmRecordService.getAlarmRecordPage(alarmRecord, page);
        return Result.OK(pageList);
    }


    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "告警记录-通过id查询")
    @Operation(summary = "告警记录-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<AlarmRecord> queryById(@RequestParam(name = "id", required = true) String id) {
        AlarmRecord alarmRecord = alarmRecordService.getAlarmRecordById(id);
        if (alarmRecord == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(alarmRecord);
    }

    @Operation(summary = "告警记录-通过id查询处理记录")
    @GetMapping(value = "/queryHandleById")
    public Result<AlarmRecord> queryHandleById(@RequestParam(name = "id", required = true) String id, CommonRequestParam commonRequestParam) {
        AlarmRecord alarmRecord = alarmRecordService.getAlarmRecordById(id);
        if (alarmRecord == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(alarmRecord);
    }

    @Operation(summary = "告警记录-处理告警记录")
    @PostMapping(value = "/handleAlarmRecord")
    public Result<JSONObject> handleAlarmRecord(@RequestBody AlarmHandleInfo alarmHandleInfo) {
        JSONObject alarmRecord = alarmRecordService.handleAlarmRecord(alarmHandleInfo);
        if (alarmRecord == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(alarmRecord);
    }


//    /**
//    * 导出excel
//    *
//    * @param request
//    * @param alarmRecord
//    */
//    @RequiresPermissions("alarmRecord:alarm_record:exportXls")
//    @RequestMapping(value = "/exportXls")
//    public ModelAndView exportXls(HttpServletRequest request, AlarmRecord alarmRecord) {
//        return super.exportXls(request, alarmRecord, AlarmRecord.class, "告警记录");
//    }
//
//    /**
//      * 通过excel导入数据
//    *
//    * @param request
//    * @param response
//    * @return
//    */
//    @RequiresPermissions("alarmRecord:alarm_record:importExcel")
//    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
//    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
//        return super.importExcel(request, response, AlarmRecord.class);
//    }

}
