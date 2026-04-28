package org.htzh.module.alarm.sceneLinkage.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.htzh.module.alarm.sceneLinkage.entity.SceneLinkage;
import org.htzh.module.alarm.sceneLinkage.entity.SceneRuleAlarm;

/**
 * @Description: 场景联动
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
public interface ISceneLinkageService {

    IPage<SceneLinkage> getSceneLinkagePage(SceneLinkage sceneLinkage, Page<SceneLinkage> page);

    JSONObject addScene(SceneRuleAlarm sceneRuleAlarm);

    JSONObject editScene(SceneRuleAlarm sceneRuleAlarm);

    JSONObject enableScene(String ids);

    JSONObject disableScene(String ids);

    JSONObject delScene(String id);

    SceneLinkage getSceneById(String id);
}
