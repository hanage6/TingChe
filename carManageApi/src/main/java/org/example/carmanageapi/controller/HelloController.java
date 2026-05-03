package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

/**
 * 测试控制器
 */
@RestController
public class HelloController {

    /**
     * 访问 /hello 返回欢迎消息
     */
    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("欢迎使用车辆管理系统!");
    }

    /**
     * 访问 /hello/test 返回测试信息
     */
    @GetMapping("/hello/test")
    public Result<String> test() {
        return Result.success("这是一个测试接口，系统运行正常!");
    }

    /**
     * 访问 /hello/info 返回系统信息
     */
    @GetMapping("/hello/info")
    public Result<Object> info() {
        HashMap<String, Object> info = new HashMap<>();
        info.put("status", "success");
        info.put("message", "车辆综合管理系统");
        info.put("version", "v1.0.0");
        info.put("timestamp", System.currentTimeMillis());
        return Result.success(info);
    }
}
