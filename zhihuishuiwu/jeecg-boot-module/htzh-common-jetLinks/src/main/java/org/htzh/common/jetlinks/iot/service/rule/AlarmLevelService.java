package org.htzh.common.jetlinks.iot.service.rule;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmLevelEntity;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmLevelInfo;
import org.htzh.common.jetlinks.utils.JetLinksHttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlarmLevelService {

    public static final String DEFAULT_ALARM_ID = "default-alarm-id";

    private static final String QUERY_URL = "/alarm/config";

    private static final String LEVEL_URL = "/default/level";


    @Autowired
    protected JetLinksHttpUtil httpUtil;


    //默认的（物联网叫法：）告警中心-基础配置是不能删除的，只能查和改
    /**
     *获取默认告警级别
     */
    public JSONObject getDefaultAlarmLevel() {
        // 使用空JSONObject作为请求体
        JSONObject response = httpUtil.getRequest(QUERY_URL + LEVEL_URL, new JSONObject());
        return response.getJSONObject("result");
    }

    /**
     * 修改默认告警级别配置
     */
    public JSONObject editDefaultAlarmLevel(List<AlarmLevelInfo> jsonArray) {
        // 使用作为请求体
        JSONObject response = httpUtil.patchRequest(QUERY_URL + LEVEL_URL, jsonArray);
        return response.getJSONObject("result");
    }



//    private Mono<Void> initDefaultData() {
//        return findById(DEFAULT_ALARM_ID)
//            .switchIfEmpty(
//                Mono.fromCallable(() -> {
//                    ClassPathResource resource = new ClassPathResource("alarm-level.json");
//                    try (InputStream stream = resource.getInputStream()) {
//                        String json = StreamUtils.copyToString(stream, StandardCharsets.UTF_8);
//                        List<AlarmLevelInfo> levelInfo = JSON.parseArray(json, AlarmLevelInfo.class);
//                        return AlarmLevelEntity.defaultOf(levelInfo);
//                    }
//                })
//                    .flatMap(e -> save(e)
//                        .thenReturn(e))
//            )
//            .then();
//
//    }
//
//
//    @Override
//    public void run(String... args) throws Exception {
//        initDefaultData()
//            .subscribe();
//    }
}
