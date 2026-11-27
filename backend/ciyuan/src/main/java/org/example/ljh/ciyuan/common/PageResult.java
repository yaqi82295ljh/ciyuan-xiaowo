package org.example.ljh.ciyuan.common;

import lombok.Data;

import java.util.List;

@Data
public class PageResult<T> {

    private List<T> list;

    private int page;

    private int size;

    private long total;

    private int pages;

    private boolean hasMore;

    public static <T> PageResult<T> of(List<T> list, int page, int size, long total) {
        PageResult<T> r = new PageResult<>();
        r.setList(list == null ? List.of() : list);
        r.setPage(page);
        r.setSize(size);
        r.setTotal(total);

        int pages = (size <= 0) ? 0 : (int) Math.ceil((double) total / size);
        r.setPages(pages);
        r.setHasMore(page < pages);
        return r;
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return of(List.of(), page, size, 0);
    }
}
