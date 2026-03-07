package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 通用分页响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResultVO<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<T> list;

    private Long total;

    private Long page;

    private Long pageSize;
}
