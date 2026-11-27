package org.example.ljh.ciyuan.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`loli_applications`")
public class LoliApplication {

    private Long id;

    private Long userId;

    private String reason;

    private Byte status;

    private Long reviewedBy;

    private LocalDateTime createdAt;
}
