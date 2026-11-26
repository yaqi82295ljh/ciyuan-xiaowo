package org.example.ljh.ciyuan.common;

import lombok.Data;

import java.util.List;

/**
 * 通用分页返回体。
 *
 * <p>字段刻意和原来的 {@code ImageListVO} 保持一致（{@code list / page / total / hasMore}），
 * 前端不用改一行就能直接吃；额外的 {@code size / pages} 前端不用也不影响。</p>
 *
 * @param <T> 列表元素类型
 */
@Data
public class PageResult<T> {

    private List<T> list;

    /** 当前页码，从 1 开始 */
    private int page;

    /** 每页条数（已归一化过的值，不是前端传的原值） */
    private int size;

    /** 满足条件的总条数（不是当前页条数） */
    private long total;

    /** 总页数 */
    private int pages;

    /** 后面还有没有下一页 */
    private boolean hasMore;

    public static <T> PageResult<T> of(List<T> list, int page, int size, long total) {
        PageResult<T> r = new PageResult<>();
        r.setList(list == null ? List.of() : list);
        r.setPage(page);
        r.setSize(size);
        r.setTotal(total);

        int pages = (size <= 0) ? 0 : (int) Math.ceil((double) total / size);
        r.setPages(pages);
        // 用「当前页 < 总页数」判断，比「已返回条数 < 总数」更直观，size=0 时也不会自相矛盾
        r.setHasMore(page < pages);
        return r;
    }

    /** 空页：比如标签压根不存在，不用再查库 */
    public static <T> PageResult<T> empty(int page, int size) {
        return of(List.of(), page, size, 0);
    }
}
