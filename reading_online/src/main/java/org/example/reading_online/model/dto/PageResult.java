package org.example.reading_online.model.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@Accessors(chain = true)
public class PageResult<R> {
    private List<R> data;          // 分页数据（DTO/VO）
    private Long total;            // 总记录数
    private Integer current;       // 当前页码
    private Integer size;          // 每页数量
    private Integer pages;         // 总页数
    private Boolean first;         // 是否第一页
    private Boolean last;          // 是否最后一页

    /**
     * 转换 MyBatis-Plus 分页对象（无需记录转换）
     *
     * @param mpPage MyBatis-Plus 分页对象（原始实体）
     * @param <E>    实体类型
     * @return 通用分页结果
     */
    public static <E> PageResult<E> fromMPPage(Page<E> mpPage) {
        return fromMPPage(mpPage, Function.identity());
    }

    /**
     * 转换 MyBatis-Plus 分页对象（带记录转换器）
     *
     * @param mpPage    MyBatis-Plus 分页对象（原始实体）
     * @param converter 记录转换函数（实体 -> DTO/VO）
     * @param <E>       实体类型
     * @param <R>       结果类型
     * @return 通用分页结果
     */
    public static <E, R> PageResult<R> fromMPPage(
            Page<E> mpPage,
            Function<? super E, ? extends R> converter) {

        Objects.requireNonNull(mpPage, "MyBatis-Plus Page cannot be null");
        Objects.requireNonNull(converter, "Converter function cannot be null");

        return new PageResult<R>()
                .setData(convertRecords(mpPage.getRecords(), converter))
                .setTotal(mpPage.getTotal())
                .setCurrent((int) mpPage.getCurrent())
                .setSize((int) mpPage.getSize())
                .setPages((int) mpPage.getPages())
                .setFirst(mpPage.getCurrent() == 1)
                .setLast(isLastPage(mpPage));
    }

    /**
     * 安全转换记录列表
     */
    private static <E, R> List<R> convertRecords(
            List<E> records,
            Function<? super E, ? extends R> converter) {

        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.stream()
                .map(converter)
                .collect(Collectors.toList());
    }

    /**
     * 判断是否为末页（兼容总页数为0的场景）
     */
    private static <E> boolean isLastPage(Page<E> mpPage) {
        return mpPage.getPages() == 0 || mpPage.getCurrent() >= mpPage.getPages();
    }

    public static <T> PageResult<T> from(Page<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setData(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPages((int) page.getPages());
        result.setSize((int) page.getSize());
        result.setCurrent((int) page.getCurrent());
        result.setFirst(page.getCurrent() == 1);
        result.setLast(page.getPages() == 0 || page.getCurrent() >= page.getPages());
        return result;
    }
}