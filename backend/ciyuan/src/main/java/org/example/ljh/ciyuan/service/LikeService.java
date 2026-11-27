package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.entity.Like;
import org.example.ljh.ciyuan.vo.LikeVO;

public interface LikeService extends IService<Like> {

    LikeVO toggle(Long userId, Long imageId);

    boolean isLiked(Long userId, Long imageId);
}
