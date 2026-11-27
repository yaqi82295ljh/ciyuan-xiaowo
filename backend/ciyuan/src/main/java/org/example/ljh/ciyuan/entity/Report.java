package org.example.ljh.ciyuan.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`reports`")
public class Report {

    private Long id;

    private Byte type;

    private Long targetId;

    private Long reporterId;

    private String reason;

    private String detail;

    private Byte status;

    private LocalDateTime createdAt;
}
