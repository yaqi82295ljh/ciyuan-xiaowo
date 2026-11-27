package org.example.ljh.ciyuan.controller;

import org.example.ljh.ciyuan.common.Result;
import org.example.ljh.ciyuan.utils.UploadUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
public class UploadContr {

    @PostMapping("/upload")
    public Result<?> upload(@RequestParam(value = "file", required = false) MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {
            return Result.error("没有上传文件");
        }

        String name = UploadUtils.save(file);

        return Result.success(UploadUtils.urlOf(name));
    }

}
