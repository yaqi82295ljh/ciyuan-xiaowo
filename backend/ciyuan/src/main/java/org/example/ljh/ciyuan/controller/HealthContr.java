package org.example.ljh.ciyuan.controller;

import org.example.ljh.ciyuan.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查：给部署脚本做启动验收用。
 * 只回一个 200，不碰数据库，避免把 DB 抖动误判成服务挂了。
 */
@RestController
public class HealthContr {

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("ok");
    }
}
