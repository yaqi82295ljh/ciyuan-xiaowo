package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.entity.Collection;

import java.util.List;

public interface CollectionService extends IService<Collection> {

    //获取用户的所有收藏夹
    List<Collection> getCollectionsByUserId(Integer userId);

}
