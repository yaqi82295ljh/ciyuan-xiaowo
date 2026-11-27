package org.example.ljh.ciyuan.controller;

import cn.dev33.satoken.stp.StpUtil;
import org.example.ljh.ciyuan.common.Result;
import org.example.ljh.ciyuan.dto.UserUpdateDTO;
import org.example.ljh.ciyuan.service.ImageService;
import org.example.ljh.ciyuan.service.UserService;
import org.example.ljh.ciyuan.vo.UserVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/me")
public class MeContr {

    private final UserService userService;
    private final ImageService imageService;

    public MeContr(UserService userService, ImageService imageService) {
        this.userService = userService;
        this.imageService = imageService;
    }

    @GetMapping
    public Result<?> me() {
        UserVO user = userService.getByIdSafe(StpUtil.getLoginIdAsLong());

        if (user == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(user);
    }

    @DeleteMapping
    public Result<?> logout() {
        StpUtil.logout();
        return Result.success();
    }

    @PostMapping
    public Result<?> updateUser(@RequestBody UserUpdateDTO dto) {
        UserVO user = userService.updateProfile(
                StpUtil.getLoginIdAsLong(),
                dto.getNickname(),
                dto.getAvatar(),
                dto.getDarkMode());

        return Result.success(user);
    }

    @GetMapping("/myImg")
    public Result<?> myImg() {
        return Result.success(imageService.listMy(StpUtil.getLoginIdAsLong()));
    }

}
