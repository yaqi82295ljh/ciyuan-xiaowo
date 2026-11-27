package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.entity.User;
import org.example.ljh.ciyuan.vo.UserVO;

public interface UserService extends IService<User> {

    UserVO login(String username, String password);

    boolean usernameExists(String username);

    UserVO create(String username, String rawPassword, String nickname);

    UserVO getByIdSafe(Long userId);

    UserVO updateProfile(Long userId, String nickname, String avatar, Boolean darkMode);
}
