package org.example.ljh.ciyuan.vo;

import lombok.Data;
import org.example.ljh.ciyuan.entity.Comment;
import org.example.ljh.ciyuan.entity.User;

import java.time.LocalDateTime;

@Data
public class CommentVO {

    private Long id;
    private Long userId;

    private String nickname;
    private String avatar;

    private String content;
    private LocalDateTime createdAt;

    public static CommentVO from(Comment c, User u) {
        CommentVO vo = new CommentVO();
        vo.setId(c.getId());
        vo.setUserId(c.getUserId());
        vo.setContent(c.getContent());
        vo.setCreatedAt(c.getCreatedAt());
        if (u != null) {
            vo.setNickname(u.getNickname());
            vo.setAvatar(u.getAvatar());
        }
        return vo;
    }
}
