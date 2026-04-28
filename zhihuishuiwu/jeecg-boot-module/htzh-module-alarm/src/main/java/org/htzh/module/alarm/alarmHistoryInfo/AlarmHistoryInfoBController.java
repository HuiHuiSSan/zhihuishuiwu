package org.htzh.module.alarm.alarmHistoryInfo;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.htzh.module.alarm.alarmHandleHistory.AlarmHandleHistory;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@Tag(name = "告警处理")
@RestController
@RequestMapping("/alarmhandle/alarmHistoryInfo")
@Slf4j
public class AlarmHistoryInfoBController {

    @Autowired
    IAlarmHistoryInfoBService alarmHistoryInfoBService;

    /**
     * 分页列表查询
     *
     * @param alarmHistoryInfoB
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @Operation(summary = "告警处理记录-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<AlarmHistoryInfoB>> queryPageList(AlarmHistoryInfoB alarmHistoryInfoB,
                                                           @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                           @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                           HttpServletRequest req) {

        Page<AlarmHistoryInfoB> page = new Page<AlarmHistoryInfoB>(pageNo, pageSize);
        IPage<AlarmHistoryInfoB> pageList = alarmHistoryInfoBService.getAlarmHandleHistoryPage(alarmHistoryInfoB, page);
        return Result.OK(pageList);
    }

}
