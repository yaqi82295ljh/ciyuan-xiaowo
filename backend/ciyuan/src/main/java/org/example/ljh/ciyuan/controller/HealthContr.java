package org.example.ljh.ciyuan.controller;

import org.example.ljh.ciyuan.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthContr {

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("ok");
    }
}
