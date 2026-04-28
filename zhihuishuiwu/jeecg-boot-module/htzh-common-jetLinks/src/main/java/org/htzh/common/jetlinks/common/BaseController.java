package org.htzh.common.jetlinks.common;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public abstract class BaseController<T> {

    @GetMapping("/queryAll")
    public Result<JSONArray> getAll(CommonRequestParam param) {
        return Result.ok(getService().getAll(param));
    }

    @PostMapping("/queryList")
    public Result<JSONObject> queryList(@RequestBody CommonRequestParam param) {
        return Result.ok(getService().getList(param));
    }

    protected abstract BaseService getService();
}