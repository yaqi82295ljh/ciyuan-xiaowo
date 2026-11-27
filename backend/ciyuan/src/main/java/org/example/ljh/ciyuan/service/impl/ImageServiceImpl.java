package org.example.ljh.ciyuan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.example.ljh.ciyuan.common.PageResult;
import org.example.ljh.ciyuan.dto.ImageQueryDTO;
import org.example.ljh.ciyuan.entity.Image;
import org.example.ljh.ciyuan.mapper.ImageMapper;
import org.example.ljh.ciyuan.service.ImageService;
import org.example.ljh.ciyuan.service.TagService;
import org.example.ljh.ciyuan.utils.PageUtils;
import org.example.ljh.ciyuan.utils.UploadUtils;
import org.example.ljh.ciyuan.vo.ImageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ImageServiceImpl extends ServiceImpl<ImageMapper, Image> implements ImageService {

    private TagService tagService;

    @Autowired
    public void setTagService(TagService tagService) {
        this.tagService = tagService;
    }

    @Override
    public PageResult<ImageVO> listImages(ImageQueryDTO query) {

        int pageNo = PageUtils.page(query.getPage());
        int pageSize = PageUtils.size(query.getSize());

        String tags = query.getTags() == null ? "" : query.getTags();
        String keyword = query.getKeyword() == null ? "" : query.getKeyword();
        String ai = query.getAi() == null ? "all" : query.getAi();
        String sort = query.getSort() == null ? "new" : query.getSort();

        List<String> wantTags = new ArrayList<>();
        for (String part : tags.split("[,，、\\s]+")) {
            String name = part.trim();
            if (!name.isEmpty() && !wantTags.contains(name)) {
                wantTags.add(name);
            }
        }

        List<Long> tagIds = List.of();
        if (!wantTags.isEmpty()) {
            tagIds = tagService.idsByNames(wantTags);
            if (tagIds.size() < wantTags.size()) {
                return PageResult.empty(pageNo, pageSize);
            }
        }

        LambdaQueryWrapper<Image> w = new LambdaQueryWrapper<>();

        if (!tagIds.isEmpty()) {
            String ids = tagIds.stream().map(String::valueOf).collect(Collectors.joining(","));
            w.inSql(Image::getId,
                    "select image_id from image_tags where tag_id in (" + ids + ") "
                            + "group by image_id having count(distinct tag_id) = " + tagIds.size());
        }

        if (!keyword.isBlank()) {
            String kw = keyword.trim();
            w.and(x -> x.like(Image::getTitle, kw)
                    .or()
                    .apply("exists (select 1 from image_tags it join tags t on t.id = it.tag_id "
                            + "where it.image_id = images.id and t.name like {0})", "%" + kw + "%"));
        }

        if (!"all".equals(ai)) {
            w.eq(Image::getIsAi, "only".equals(ai));
        }

        if ("like".equals(sort)) {
            w.orderByDesc(Image::getLikeCount);
        } else if ("fav".equals(sort)) {
            w.orderByDesc(Image::getFavCount);
        } else {
            w.orderByDesc(Image::getCreatedAt);
        }
        w.orderByDesc(Image::getId);

        PageHelper.startPage(pageNo, pageSize);
        List<Image> rows = list(w);
        PageInfo<Image> info = new PageInfo<>(rows);

        fillTags(rows);

        List<ImageVO> vos = rows.stream().map(ImageVO::from).toList();
        return PageResult.of(vos, pageNo, pageSize, info.getTotal());
    }

    private void fillTags(List<Image> rows) {
        if (rows.isEmpty()) return;

        List<Long> ids = rows.stream().map(Image::getId).toList();

        Map<Long, List<String>> tagMap = new HashMap<>();
        for (Map<String, Object> row : tagService.listImageTags(ids)) {
            Long imageId = ((Number) row.get("imageId")).longValue();
            tagMap.computeIfAbsent(imageId, k -> new ArrayList<>()).add((String) row.get("name"));
        }

        for (Image img : rows) {
            List<String> t = tagMap.get(img.getId());
            img.setTags(t == null ? List.of() : t);
        }
    }

    @Override
    public List<ImageVO> listMy(Long userId) {
        return lambdaQuery()
                .eq(Image::getUserId, userId)
                .orderByDesc(Image::getCreatedAt)
                .list()
                .stream()
                .map(ImageVO::from)
                .toList();
    }

    @Override
    public boolean deleteImage(Long imageId, Long userId) {

        List<Image> myImg = lambdaQuery()
                .eq(Image::getId, imageId)
                .eq(Image::getUserId, userId)
                .list();
        if (myImg.isEmpty()) {
            return false;
        }

        boolean isDelete = removeById(imageId);
        if (isDelete) {
            UploadUtils.deleteByUrl(myImg.get(0).getUrl());
            UploadUtils.deleteByUrl(myImg.get(0).getThumbUrl());
        }

        return isDelete;
    }
}
