package org.htzh.common.jetlinks.iot.service.scene;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.entity.scene.SceneRule;
import org.htzh.common.jetlinks.utils.JetLinksHttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SceneService extends BaseService<CommonRequestParam> {
    private static final String BASE_URL = "/scene";

    @Autowired
    protected JetLinksHttpUtil httpUtil;


    /**
     * 	创建场景
     * @return
     */
    public JSONObject addScene(SceneRule scene) {
        // 使用作为请求体
        JSONObject response = httpUtil.postRequest(BASE_URL, scene);
        return response.getJSONObject("result");
    }

    /**
     * 删除场景
     * @return
     */
    public JSONObject delScene(String id) {
        // 使用作为请求体
        JSONObject response = httpUtil.deleteRequest(BASE_URL + "/" + id);
        return response;
    }

    /**
     * 更新场景
     */
    public JSONObject editScene(SceneRule scene) {
        // 使用作为请求体
        JSONObject response = httpUtil.putRequest(BASE_URL + "/" + scene.getId(), scene);
        return response.getJSONObject("result");
    }

    /**
     * 根据id查询
     * @return
     */
    public JSONObject getSceneById(String id) {
        JSONObject response = httpUtil.getRequest(BASE_URL + "/" + id, null);
        return response.getJSONObject("result");
    }

    /**
     * 启用场景
     * @return
     */
    public JSONObject enableScene(String id){
        JSONObject response = httpUtil.putRequest(BASE_URL+"/"+id+"/_enable",null);
        return response;
    }

    /**
     * 禁用场景
     * @return
     */
    public JSONObject disableScene(String id){
        JSONObject response = httpUtil.putRequest(BASE_URL+"/"+id+"/_disable",null);
        return response;
    }

    /**
     *获取支持的触发器类型
     * @return
     */
    public JSONArray getTriggerSupports(){
        JSONObject response = httpUtil.getRequest(BASE_URL+"/trigger"+SUPPORTS ,null);
        return response.getJSONArray("result");
    }

    /**
     *获取支持的设备选择器
     * @return
     */
    public JSONArray getDeviceSelectors(){
        JSONObject response = httpUtil.getRequest(BASE_URL+"/device-selectors" ,null);
        return response.getJSONArray("result");
    }

    /**
     *获取支持的聚合函数
     * @return
     */
    public JSONArray getAggregationSupports(){
        JSONObject response = httpUtil.getRequest(BASE_URL+"/aggregation"+SUPPORTS ,null);
        return response.getJSONArray("result");
    }

    /**
     *获取支持的动作类型
     * @return
     */
    public JSONArray getActionSupports(){
        JSONObject response = httpUtil.getRequest(BASE_URL+"/action"+SUPPORTS ,null);
        return response.getJSONArray("result");
    }

    /**
     *解析规则中输出的变量
     * @return
     */
    public JSONArray parseVariables(SceneRule sceneRule){//该方法入参未测试结构
        JSONObject response = httpUtil.postRequest(BASE_URL+"/parse-variables" ,sceneRule);
        return response.getJSONArray("result");
    }

    /**
     *根据触发器解析出支持的条件列
     * @return
     */
    public JSONArray getTermColumn(SceneRule sceneRule){
        JSONObject response = httpUtil.postRequest(BASE_URL+"/parse-term-column" ,sceneRule);
        return response.getJSONArray("result");
    }

    /**
     *解析数组需要的子元素支持的条件列
     * @return
     */
    public JSONArray getChildTermColumn(SceneRule sceneRule){
        JSONObject response = httpUtil.postRequest(BASE_URL+"/parse-array-child-term-column" ,sceneRule);
        return response.getJSONArray("result");
    }


    @Override
    protected String getEndpoint() {
        return BASE_URL+QUERY;
    }
}
