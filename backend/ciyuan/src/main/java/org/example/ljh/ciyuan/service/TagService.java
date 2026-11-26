package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.entity.Tag;

import java.util.List;
import java.util.Map;

public interface TagService extends IService<Tag> {

    List<Map<String, Object>> listImageTags();

    /** 只查这批图片的标签（分页之后给当前页打标签用，别再用全表那个） */
    List<Map<String, Object>> listImageTags(List<Long> imageIds);

    /** 标签名 → 标签 id；不存在的名字会被丢掉，所以返回数量可能少于入参 */
    List<Long> idsByNames(List<String> names);

    /** 把标签绑到某张图片上 */
    void bindTags(Long imageId, Long categoryId, String raw);
}
