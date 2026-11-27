package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.entity.Comment;
import org.example.ljh.ciyuan.vo.CommentVO;

import java.util.List;

public interface CommentService extends IService<Comment> {

    List<CommentVO> listByImage(Long imageId);

    CommentVO addToImage(Long userId, Long imageId, String content);
}
