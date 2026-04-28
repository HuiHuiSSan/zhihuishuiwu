package org.htzh.common.jetlinks.utils;

import com.alibaba.fastjson.JSONObject;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.poi.ss.formula.functions.T;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.conf.JetLinksConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Component
public class JetLinksHttpUtil {

    private final JetLinksConfig jetLinksConfig;
    private final JetLinksTokenUtils jetLinksTokenUtils;
    private final RestTemplate restTemplate;

    @Autowired
    public JetLinksHttpUtil(JetLinksConfig jetLinksConfig, JetLinksTokenUtils jetLinksTokenUtils) {
        this.jetLinksConfig = jetLinksConfig;
        this.jetLinksTokenUtils = jetLinksTokenUtils;
        // 替换为支持PATCH的RestTemplate配置
        this.restTemplate = new RestTemplate();
        this.restTemplate.setRequestFactory(new HttpComponentsClientHttpRequestFactory(
                HttpClientBuilder.create().build()
        ));
    }

    public JSONObject postRequest(String endpoint, Object requestBody) {
        Object processedBody = processRequestBody(requestBody);
        return executeRequest(endpoint, HttpMethod.POST, processedBody);
    }

    public JSONObject getRequest(String endpoint, Object requestBody) {
        Object processedBody = processRequestBody(requestBody);
        return executeRequest(endpoint, HttpMethod.GET, processedBody);
    }

    public JSONObject patchRequest(String endpoint, Object requestBody) {
        Object processedBody = processRequestBody(requestBody);
        return executeRequest(endpoint, HttpMethod.PATCH, processedBody);
    }

    public JSONObject putRequest(String endpoint, Object requestBody) {
        Object processedBody = processRequestBody(requestBody);
        return executeRequest(endpoint, HttpMethod.PUT, processedBody);
    }

    public JSONObject deleteRequest(String endpoint) {
        return executeRequest(endpoint, HttpMethod.DELETE, null);
    }

    public JSONObject deleteRequest(String endpoint, List<T> branchIndex) {
        return executeRequest(endpoint, HttpMethod.DELETE, branchIndex);
    }

    private Object processRequestBody(Object requestBody) {
        // 如果是 CommonRequestParam 类型，使用自定义序列化方法
        if (requestBody instanceof CommonRequestParam) {
            try {
                String json = JsonUtil.commonRequestParamToJsonWithoutNullTerms((CommonRequestParam) requestBody);
                return JSONObject.parse(json);
            } catch (Exception e) {
                // 如果序列化失败，使用原始对象
                return requestBody;
            }
        }
        
        // 如果是 Term 类型，使用自定义序列化方法
        if (requestBody instanceof Term) {
            try {
                String json = JsonUtil.termToJsonWithoutNullTerms((Term) requestBody);
                return JSONObject.parse(json);
            } catch (Exception e) {
                // 如果序列化失败，使用原始对象
                return requestBody;
            }
        }
        
        // 其他类型保持不变
        return requestBody;
    }

    private JSONObject executeRequest(String endpoint, HttpMethod method, Object requestBody) {
        HttpEntity<Object> requestEntity = new HttpEntity<>(requestBody, createHeaders());

        ResponseEntity<JSONObject> response = restTemplate.exchange(
                jetLinksConfig.getIot().getBaseUrl() + endpoint,
                method,
                requestEntity,
                JSONObject.class
        );

        validateResponse(response, endpoint);
        return response.getBody();
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("X-Access-Token", jetLinksTokenUtils.getIotToken());
        headers.add("Accept-Language", Locale.CHINA.toLanguageTag());
        return headers;
    }

    private void validateResponse(ResponseEntity<JSONObject> response, String endpoint) {
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new RuntimeException("JetLinks API请求失败: " + endpoint);
        }
    }
}