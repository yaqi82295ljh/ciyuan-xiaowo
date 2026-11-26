package org.example.ljh.ciyuan.dto;

import lombok.Data;

/**
 * 改资料入参。
 */
@Data
public class UserUpdateDTO {

    private String nickname;

    private String avatar;

    private Boolean darkMode;
}
