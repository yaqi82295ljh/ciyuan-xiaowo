package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.common.PageResult;
import org.example.ljh.ciyuan.dto.ImageQueryDTO;
import org.example.ljh.ciyuan.entity.Image;
import org.example.ljh.ciyuan.vo.ImageVO;

import java.util.List;

public interface ImageService extends IService<Image> {

    PageResult<ImageVO> listImages(ImageQueryDTO query);

    List<ImageVO> listMy(Long userId);

    boolean deleteImage(Long imageId,Long userId);
}
