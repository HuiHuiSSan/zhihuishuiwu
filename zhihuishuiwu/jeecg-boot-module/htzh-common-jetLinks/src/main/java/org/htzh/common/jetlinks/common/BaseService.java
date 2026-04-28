package org.htzh.common.jetlinks.common;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.utils.JetLinksHttpUtil;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class BaseService<T> {

    public static final String QUERY = "/_query";
    public static final String SUPPORTS = "/supports";

    protected abstract String getEndpoint();
    protected String getNoPagingEndpoint(){
        return getEndpoint() + "/no-paging";
    };
    
    public JSONArray getAll(CommonRequestParam param) {
        if (param != null) {
            param.setPaging(false);
        }
        JSONObject response = httpUtil.postRequest(getNoPagingEndpoint(), param);
        return response.getJSONArray("result");
    }

    public JSONObject getList(T param) {
        JSONObject response = httpUtil.postRequest(getEndpoint(), param);
        return response.getJSONObject("result");
    }
    
    @Autowired
    protected JetLinksHttpUtil httpUtil;
}