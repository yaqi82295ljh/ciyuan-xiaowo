package org.example.ljh.ciyuan.dto;

import lombok.Data;

@Data
public class ImageQueryDTO {

    private Integer page = 1;

    private Integer size = 20;

    private String tags = "";

    private String keyword = "";

    private String ai = "all";

    private String sort = "new";
}
