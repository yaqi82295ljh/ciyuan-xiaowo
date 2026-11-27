package org.example.ljh.ciyuan.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`comments`")
public class Comment {

    private Long id;

    private Long imageId;

    private Long userId;

    private Long parentId;

    private String content;

    private Integer likeCount;

    private Byte status;

    private LocalDateTime createdAt;
}
