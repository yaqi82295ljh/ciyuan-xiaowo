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

    /**
     * 图片列表：过滤、排序、分页全部交给数据库，只把当前页捞回内存。
     *
     * <p>改造前是 {@code list()} 全表加载 + 内存 removeIf/sort/subList，
     * 2000 条数据时 QPS 从 551 掉到 10.6 —— 数据量越大越慢，是线性的。</p>
     */
    @Override
    public PageResult<ImageVO> listImages(ImageQueryDTO query) {

        // 参数先归一化：page=0 / size=-1 这类值以前会把下标算成负数，直接 500
        int pageNo = PageUtils.page(query.getPage());
        int pageSize = PageUtils.size(query.getSize());

        String tags = query.getTags() == null ? "" : query.getTags();
        String keyword = query.getKeyword() == null ? "" : query.getKeyword();
        String ai = query.getAi() == null ? "all" : query.getAi();
        String sort = query.getSort() == null ? "new" : query.getSort();

        // 要筛选的标签名，去重
        List<String> wantTags = new ArrayList<>();
        for (String part : tags.split("[,，、\\s]+")) {
            String name = part.trim();
            if (!name.isEmpty() && !wantTags.contains(name)) {
                wantTags.add(name);
            }
        }

        // 标签名 → 标签 id。名字是用户输入的，必须参数化查询，不能拼进 SQL
        List<Long> tagIds = List.of();
        if (!wantTags.isEmpty()) {
            tagIds = tagService.idsByNames(wantTags);
            // 选中的标签里有一个压根不存在，那结果必然为空，不用白跑一次数据库
            if (tagIds.size() < wantTags.size()) {
                return PageResult.empty(pageNo, pageSize);
            }
        }

        LambdaQueryWrapper<Image> w = new LambdaQueryWrapper<>();

        // 多标签是 AND 语义：group by 之后要求命中的标签数等于选中的个数
        if (!tagIds.isEmpty()) {
            String ids = tagIds.stream().map(String::valueOf).collect(Collectors.joining(","));
            w.inSql(Image::getId,
                    "select image_id from image_tags where tag_id in (" + ids + ") "
                            + "group by image_id having count(distinct tag_id) = " + tagIds.size());
        }

        // 关键词：标题包含 或者 某个标签名包含。
        // apply 里的 {0} 会被预编译成占位符，kw 不会直接拼进 SQL（防注入）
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
        // 第二排序键兜底：时间戳完全相同的时候没有稳定顺序，翻页会出现重复或漏项
        w.orderByDesc(Image::getId);

        // PageHelper 只对「紧接着的第一次查询」生效，所以 startPage 必须紧贴 list(w)
        PageHelper.startPage(pageNo, pageSize);
        List<Image> rows = list(w);
        PageInfo<Image> info = new PageInfo<>(rows);

        fillTags(rows);

        List<ImageVO> vos = rows.stream().map(ImageVO::from).toList();
        return PageResult.of(vos, pageNo, pageSize, info.getTotal());
    }

    /** 只给当前页这 20 条打标签（原来是每次请求都把全表标签关联查一遍） */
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

    /** 删除自己上传的图片：先删库，成功了再删磁盘文件 */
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
