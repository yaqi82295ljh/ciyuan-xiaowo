package org.example.ljh.ciyuan.vo;

import lombok.Data;

@Data
public class ImageDetailVO {

    private ImageVO image;

    private UserVO author;

    private String authorName;

    private boolean liked;

    private boolean faved;
}
