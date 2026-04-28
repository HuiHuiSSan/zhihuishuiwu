package org.htzh.common.jetlinks.iot.service.rule;

import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmHandleInfo;
import org.htzh.common.jetlinks.utils.JetLinksHttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AlarmRecordService extends BaseService<CommonRequestParam> {

    public static final String BASE_URL = "/alarm/record";
    public static final String HANDLE = "/_handle";
    public static final String HANDLE_HISTORY = "/handle-history";
    
    private static final String STATUS_KEY = "status";
    private static final String MESSAGE_KEY = "message";
    private static final String RESULT_KEY = "result";
    private static final String SUCCESS_MESSAGE = "success";
    private static final int SUCCESS_STATUS = 200;

    @Autowired
    protected JetLinksHttpUtil httpUtil;

    /**
     * 根据id查询
     * @return
     */
    public JSONObject getAlarmRecordById(String id) {
        JSONObject response = httpUtil.getRequest(BASE_URL + "/" + id, null);
        return response.getJSONObject("result");
    }


    /**
     * 处理告警
     * @return
     */
    public JSONObject handleAlarmRecord(AlarmHandleInfo alarmHandleInfo) {
        JSONObject response = httpUtil.postRequest(BASE_URL + HANDLE, alarmHandleInfo);
        
        // 检查response是否为空
        if (response == null) {
            JSONObject errorResponse = new JSONObject();
            errorResponse.put(STATUS_KEY, 500);
            errorResponse.put(RESULT_KEY, "请求无响应");
            return errorResponse;
        }
        
        // 检查状态码
        Integer status = response.getInteger(STATUS_KEY);
        if (status != null && status == SUCCESS_STATUS) {
            // 检查是否有消息且包含成功标识
            if (response.containsKey(MESSAGE_KEY)) {
                String message = response.getString(MESSAGE_KEY);
                if (message != null && message.contains(SUCCESS_MESSAGE)) {
                    JSONObject newResponse = new JSONObject();
                    newResponse.put(STATUS_KEY, SUCCESS_STATUS);
                    newResponse.put(RESULT_KEY, "处理成功！");
                    return newResponse;
                }
            }
            // 如果没有message字段或不包含success关键字，直接返回原response
            return response;
        }
        
        // 其他情况返回result字段
        if (response.containsKey(RESULT_KEY)) {
            return response.getJSONObject(RESULT_KEY);
        } else {
            return response;
        }
    }

    /**
     * 告警处理历史查询
     * @return
     */
    public JSONObject getAlarmRecordHandleHistory(CommonRequestParam param) {
        JSONObject response = httpUtil.postRequest(BASE_URL + HANDLE_HISTORY + QUERY, param);
        return response.getJSONObject("result");
    }

    /**
     * 按告警记录查询告警处理历史
     * @return
     */
    public JSONObject getAlarmRecordHandleHistoryByRecordId(String recordId, CommonRequestParam param) {
        JSONObject response = httpUtil.postRequest(BASE_URL + "/" + recordId + HANDLE_HISTORY + QUERY, param);
        return response.getJSONObject("result");
    }

    /**
     * 根据维度查询告警处理历史
     * @return
     */
    public JSONObject getAlarmRecordHandleHistoryByDimensionTypeAndRecordId(String dimensionType, String recordId, CommonRequestParam param) {
        JSONObject response = httpUtil.postRequest(BASE_URL + "/" + dimensionType + "/" + recordId + HANDLE_HISTORY + QUERY, param);
        return response.getJSONObject("result");
    }

    /**
     * 按维度处理告警
     * @return
     */
    public JSONObject handleAlarmRecordByDimensionType(String dimensionType, CommonRequestParam param) {
        JSONObject response = httpUtil.postRequest(BASE_URL + "/" + dimensionType + HANDLE_HISTORY + QUERY, param);
        return response.getJSONObject("result");
    }

    /**
     * 按不同维度查询告警记录
     * @return
     */
    public JSONObject getAlarmRecordByDimensionType(String dimensionType, CommonRequestParam param) {
        JSONObject response = httpUtil.postRequest(BASE_URL + "/" + dimensionType + QUERY, param);
        return response.getJSONObject("result");
    }

    /**
     * 按告警记录查询告警历史
     * @return
     */
    public JSONObject getAlarmRecordHistoryByRecordId(String recordId, CommonRequestParam param) {
        JSONObject response = httpUtil.postRequest("/alarm/history/alarm-record" + "/" + recordId + QUERY, param);
        return response.getJSONObject("result");
    }



    @Override
    protected String getEndpoint() {
        return BASE_URL + QUERY;
    }


}
