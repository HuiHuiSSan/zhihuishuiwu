package org.htzh.common.jetlinks.iot.service.rule;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmConfigEntity;
import org.htzh.common.jetlinks.utils.JetLinksHttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class AlarmConfigService extends BaseService<CommonRequestParam> {

    public static final String DEFAULT_ALARM_ID = "default-alarm-id";

    private static final String BASE_URL = "/alarm/config";

    @Autowired
    protected JetLinksHttpUtil httpUtil;


    /**
     * 新增单个告警配置
     * @return
     */
    public JSONObject addAlarmConfig(AlarmConfigEntity alarmConfig) {
        // 使用作为请求体
        JSONObject response = httpUtil.patchRequest(BASE_URL, alarmConfig);
        return response.getJSONObject("result");
    }

    /**
     * 删除单个告警配置
     * @return
     */
    public JSONObject delAlarmConfig(String id) {
        // 使用作为请求体
        JSONObject response = httpUtil.deleteRequest(BASE_URL+"/"+ id);
        return response.getJSONObject("result");
    }

    /**
     * 修改告警配置
     */
    public JSONObject editAlarmConfig(AlarmConfigEntity alarmConfig) {
        // 使用作为请求体
        JSONObject response = httpUtil.putRequest(BASE_URL+"/" + alarmConfig.getId(), alarmConfig);
        return response.getJSONObject("result");
    }

    /**
     * 查询告警配置详情
     */
    public JSONObject queryAlarmConfigDetail(CommonRequestParam param) {
        JSONObject response = httpUtil.postRequest(BASE_URL+"/detail/_query", param);
        return response.getJSONObject("result");
    }

    /**
     * 根据id查询
     * @return
     */
    public JSONObject getAlarmConfigById(String id){
        JSONObject response = httpUtil.getRequest(BASE_URL+"/" +id,null);
        return response.getJSONObject("result");
    }

    /**
     *获取支持的告警目标类型
     * @return
     */
    public JSONArray getAlarmTargetType(){
        JSONObject response = httpUtil.getRequest(BASE_URL+"/target-type"+SUPPORTS ,null);
        return response.getJSONArray("result");
    }

    /**
     * 启用告警配置
     * @return
     */
    public JSONObject enableAlarmConfig(String id){
        JSONObject response = httpUtil.postRequest(BASE_URL+"/"+id+"/_enable",null);
        return response.getJSONObject("result");
    }

    /**
     * 禁用告警配置
     * @return
     */
    public JSONObject disableAlarmConfig(String id){
        JSONObject response = httpUtil.postRequest(BASE_URL+"/"+id+"/_disable",null);
        return response.getJSONObject("result");
    }



    @Override
    protected String getEndpoint() {
        return BASE_URL+QUERY;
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


//    private AlarmConfigDetail convertDetail(AlarmConfigEntity entity) {
//        return sceneService
//                .createQuery()
//                .and(SceneEntity::getId, "alarm-bind-rule", entity.getId())
//                .fetch()
//                .collectList()
//                .map(sceneInfo -> AlarmConfigDetail
//                        .of(entity)
//                        .withScene(sceneInfo));
//    }
}
