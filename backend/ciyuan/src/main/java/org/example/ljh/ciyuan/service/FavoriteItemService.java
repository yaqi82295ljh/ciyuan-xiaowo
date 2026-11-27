package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.entity.FavoriteItem;
import org.example.ljh.ciyuan.vo.FavoriteVO;

public interface FavoriteItemService extends IService<FavoriteItem> {

    boolean toggle(Long userId, Long imageId);

    FavoriteVO toggleAndCount(Long userId, Long imageId);

    boolean isFaved(Long userId, Long imageId);
}
