package org.example.ljh.ciyuan.utils;

/**
 * 分页参数归一化。
 *
 * <p>分页崩 500 的绝大多数原因都是参数没校验：{@code page=0} 会让
 * {@code (page-1)*size} 算出负数下标，{@code size=-1} 同理，最后在
 * {@code subList} / SQL 上炸掉。这里统一收敛到安全范围。</p>
 */
public final class PageUtils {

    /** 不传 size 时的默认条数 */
    public static final int DEFAULT_SIZE = 20;

    /** 每页上限：详情页会一次拉 200 条，再大就没有业务场景了，纯属给数据库添堵 */
    public static final int MAX_SIZE = 200;

    private PageUtils() {
    }

    /** 页码从 1 开始；null / 0 / 负数一律按第 1 页 */
    public static int page(Integer page) {
        return (page == null || page < 1) ? 1 : page;
    }

    /** 每页条数；null / 0 / 负数按默认 20，超过上限按 200 */
    public static int size(Integer size) {
        if (size == null || size < 1) return DEFAULT_SIZE;
        return Math.min(size, MAX_SIZE);
    }
}
