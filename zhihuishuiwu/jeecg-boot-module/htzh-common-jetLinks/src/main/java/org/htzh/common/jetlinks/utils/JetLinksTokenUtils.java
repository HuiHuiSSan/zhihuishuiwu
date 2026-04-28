package org.htzh.common.jetlinks.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.htzh.common.jetlinks.conf.JetLinksConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


/**
 * @Author: zy.wang
 * @Description 获取jetLinks系列平台token的工具类
 * @Date: Created in 2025/07/02
 * @Modifeied By:
 */

@Component
@RequiredArgsConstructor
public class JetLinksTokenUtils {

    private static final String IOT_TOKEN = "JetLinks_Iot_Token";
    private static final String VIEW_TOKEN = "JetLinks_View_Token";
    private static final String AUTO_TOKEN = "JetLinks_Auto_Token";

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private final JetLinksConfig jetLinksConfig;

    public String getIotToken() {
        try {
            return getToken(IOT_TOKEN, jetLinksConfig.getIot());
        } catch (IOException e) {
            throw new RuntimeException("获取 IoT Token 失败", e);
        }
    }

    public String getViewToken() {
        try {
            return getToken(VIEW_TOKEN, jetLinksConfig.getView());
        } catch (IOException e) {
            throw new RuntimeException("获取 View Token 失败", e);
        }
    }

    public String getAutoToken() {
        try {
            return getToken(AUTO_TOKEN, jetLinksConfig.getAuto());
        } catch (IOException e) {
            throw new RuntimeException("获取 Auto Token 失败", e);
        }
    }

    private String getToken(String cacheKey, JetLinksConfig.ApiConfig config) throws IOException {
        Optional<Object> cachedToken = Optional.ofNullable(redisTemplate.opsForValue().get(cacheKey));
        if (cachedToken.isPresent()) {
            return cachedToken.get().toString();
        }

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(config.getBaseUrl() + "/token");
            String body = "{\"expires\": -1}";
            // 创建请求头
            Map<String, String> headers = createHeadersOfJsonString(body, config.getClientId(), config.getSecureKey());
            httpPost.setHeader("X-Sign", headers.get("X-Sign"));
            httpPost.setHeader("X-Client-Id", headers.get("X-Client-Id"));
            httpPost.setHeader("X-Timestamp", headers.get("X-Timestamp"));
            httpPost.setHeader("Content-Type", "application/json");

            // 设置请求体
            httpPost.setEntity(new StringEntity(body, StandardCharsets.UTF_8));

            // 执行请求
            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();

            if (entity != null) {
                String responseBody = EntityUtils.toString(entity, StandardCharsets.UTF_8);
                JSONObject jsonObject = JSONObject.parseObject(responseBody);
                String result = jsonObject.getString("result");

                // 缓存token
                redisTemplate.opsForValue().set(cacheKey, result);
                return result;
            }
        } catch (IOException e) {
            throw new IOException("Failed to retrieve token from " + config.getBaseUrl(), e);
        }

        throw new IOException("No token retrieved from " + config.getBaseUrl());
    }

    public Map<String, String> createHeadersOfJsonString(String jsonString, String clientId, String secureKey) {
        String xTimestamp = String.valueOf(new Date().getTime());
        MessageDigest digest = DigestUtils.getMd5Digest();

        // 更新摘要：参数 + 时间戳 + 密钥
        digest.update(jsonString.getBytes(StandardCharsets.UTF_8));
        digest.update(xTimestamp.getBytes(StandardCharsets.UTF_8));
        digest.update(secureKey.getBytes(StandardCharsets.UTF_8));

        Map<String, String> headers = new HashMap<>();
        headers.put("X-Sign", Hex.encodeHexString(digest.digest()));
        headers.put("X-Client-Id", clientId);
        headers.put("X-Timestamp", xTimestamp);
        
        return headers;
    }
}