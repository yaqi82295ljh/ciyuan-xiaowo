package org.example.ljh.ciyuan.controller;

import org.example.ljh.ciyuan.common.Result;
import org.example.ljh.ciyuan.dto.ImageQueryDTO;
import org.example.ljh.ciyuan.service.ImageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/img")
public class ImageDisplayContr {

    private final ImageService imageService;

    public ImageDisplayContr(ImageService imageService) {
        this.imageService = imageService;
    }

    @GetMapping
    public Result<?> getImage(ImageQueryDTO query) {
        return Result.success(imageService.listImages(query));
    }
}
