package org.example.ljh.ciyuan.service;

import com.baomidou.mybatisplus.spring.service.IService;
import org.example.ljh.ciyuan.common.PageResult;
import org.example.ljh.ciyuan.dto.ImageQueryDTO;
import org.example.ljh.ciyuan.entity.Image;
import org.example.ljh.ciyuan.vo.ImageVO;

import java.util.List;

public interface ImageService extends IService<Image> {

    /** 图片列表：过滤/排序/分页都在 SQL 里做，只返回当前页 */
    PageResult<ImageVO> listImages(ImageQueryDTO query);

    /** 某个用户上传的作品，按时间倒序 */
    List<ImageVO> listMy(Long userId);

    /** 删除自己上传的图片，返回是否已经删除 */
    boolean deleteImage(Long imageId,Long userId);
}