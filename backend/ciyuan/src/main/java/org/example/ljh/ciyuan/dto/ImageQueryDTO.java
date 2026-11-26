package org.example.ljh.ciyuan.dto;

import lombok.Data;

/**
 * 图片列表查询入参。
 */
@Data
public class ImageQueryDTO {

    private Integer page = 1;

    private Integer size = 20;

    private String tags = "";

    private String keyword = "";

    /** all / only / none */
    private String ai = "all";

    /** new / like / fav */
    private String sort = "new";
}
