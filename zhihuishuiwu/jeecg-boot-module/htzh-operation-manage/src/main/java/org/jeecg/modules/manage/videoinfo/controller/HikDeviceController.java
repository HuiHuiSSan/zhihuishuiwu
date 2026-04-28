package org.jeecg.modules.manage.videoinfo.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hikvision.artemis.sdk.ArtemisHttpUtil;
import com.hikvision.artemis.sdk.config.ArtemisConfig;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.manage.videoinfo.entity.HikCamera;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 海康设备接口控制器（解析JSON为List对象版）
 */
@RestController
@RequestMapping("/hik/device")
public class HikDeviceController {
	// ========== 你的海康配置 ==========
	private static final String HIK_HOST = "192.168.11.13:1443";
	private static final String HIK_APP_KEY = "21353600";
	private static final String HIK_APP_SECRET = "zkN4faRCcNCiqWaaKQOT";
	private static final String ARTEMIS_PATH = "/artemis";

	/**
	 * 获取视频点位列表（解析为List<HikCamera>返回）
	 * @param pageNo 页码（默认1）
	 * @param pageSize 页大小（默认30）
	 * @return Result<List<HikCamera>> 结构化的摄像头列表
	 */
	@GetMapping("/list")
	public Result<List<HikCamera>> getCameraList(
			@RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
			@RequestParam(name = "pageSize", defaultValue = "30") Integer pageSize) {
		try {
			// 1. 初始化海康配置
			ArtemisConfig config = new ArtemisConfig();
			config.setHost(HIK_HOST);
			config.setAppKey(HIK_APP_KEY);
			config.setAppSecret(HIK_APP_SECRET);

			// 2. 接口路径
			final String cameraApi = ARTEMIS_PATH + "/api/resource/v1/cameras";

			// 3. 入参（支持前端传分页参数）
			Map<String, Object> paramMap = new HashMap<>();
			paramMap.put("pageNo", pageNo);
			paramMap.put("pageSize", pageSize);
			String body = JSON.toJSONString(paramMap);

			// 4. 路径映射
			Map<String, String> pathMap = new HashMap<>(2) {{
				put("https://", cameraApi);
			}};

			// 5. 调用海康接口获取JSON字符串
			String hikResultStr = ArtemisHttpUtil.doPostStringArtemis(
					config, pathMap, body, null, null,
					"application/json;charset=UTF-8"
			);

			// 6. 解析JSON字符串为JSONObject
			JSONObject hikResult = JSON.parseObject(hikResultStr);
			if (hikResult == null || !"0".equals(hikResult.getString("code"))) {
				String errMsg = hikResult != null ? hikResult.getString("msg") : "获取摄像头列表失败";
				return Result.error(errMsg);
			}

			// 7. 解析data中的list为List<HikCamera>
			JSONObject dataObj = hikResult.getJSONObject("data");
			List<HikCamera> cameraList = dataObj.getJSONArray("list").toJavaList(HikCamera.class);

			// 8. 返回结构化的List对象
			return Result.OK(cameraList);
		} catch (Exception e) {
			e.printStackTrace();
			return Result.error("解析摄像头列表失败：" + e.getMessage());
		}
	}

	/**
	 * 获取单个视频点位播放地址（保留原有逻辑，优化返回格式）
	 * @param cameraIndexCode 摄像头唯一标识
	 * @return Result<JSONObject> 播放地址信息
	 */
	@GetMapping("/getUrl")
	public Result<JSONObject> getCameraPreviewUrl(@RequestParam String cameraIndexCode) {
		try {
			ArtemisConfig config = new ArtemisConfig();
			config.setHost(HIK_HOST);
			config.setAppKey(HIK_APP_KEY);
			config.setAppSecret(HIK_APP_SECRET);

			final String previewApi = ARTEMIS_PATH + "/api/video/v2/cameras/previewURLs";

			Map<String, Object> paramMap = new HashMap<>();
			paramMap.put("cameraIndexCode", cameraIndexCode);
			paramMap.put("protocol", "ws");
			paramMap.put("transmode", 1);
			String body = JSON.toJSONString(paramMap);

			Map<String, String> pathMap = new HashMap<>(2) {{
				put("https://", previewApi);
			}};

			String resultStr = ArtemisHttpUtil.doPostStringArtemis(
					config, pathMap, body, null, null,
					"application/json;charset=UTF-8"
			);

			JSONObject resultObj = JSON.parseObject(resultStr);
			if (resultObj == null || !"0".equals(resultObj.getString("code"))) {
				String errMsg = resultObj != null ? resultObj.getString("msg") : "获取播放地址失败";
				return Result.error(errMsg);
			}
			JSONObject dataObj = resultObj.getJSONObject("data");
			String newUrl = dataObj.getString("url")
					.replace("192.168.11.13", "124.128.219.6");
			dataObj.put("url", newUrl);
			return Result.OK(dataObj);
		} catch (Exception e) {
			e.printStackTrace();
			return Result.error("获取摄像头播放地址失败：" + e.getMessage());
		}
	}
}
