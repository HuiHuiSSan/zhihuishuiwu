package org.htzh.common.jetlinks.iot.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.springframework.stereotype.Service;

@Service
public class ProductService extends BaseService<Void> {

    private static final String QUERY_URL = "/device-product/_query";

    @Override
    public JSONArray getAll(CommonRequestParam param) {
        // 使用空JSONObject作为请求体
        JSONObject response = httpUtil.postRequest(getNoPagingEndpoint(), new JSONObject());
        return response.getJSONArray("result");
    }

    @Override
    protected String getEndpoint() {
        return QUERY_URL;
    }


}