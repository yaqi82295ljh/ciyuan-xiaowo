package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.entity.Tag;

import java.util.List;
import java.util.Map;

public interface TagService extends IService<Tag> {

    List<Map<String, Object>> listImageTags();

    List<Map<String, Object>> listImageTags(List<Long> imageIds);

    List<Long> idsByNames(List<String> names);

    void bindTags(Long imageId, Long categoryId, String raw);
}
