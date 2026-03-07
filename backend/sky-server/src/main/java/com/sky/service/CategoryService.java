package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.CategoryDTO;
import com.sky.entity.Category;
import com.sky.result.Result;
import com.sky.vo.CategoryVO;

import java.util.List;

/**
 * 商品分类Service
 */
public interface CategoryService extends IService<Category> {

    /**
     * 添加分类
     */
    Result<Void> addCategory(CategoryDTO categoryDTO);

    /**
     * 更新分类
     */
    Result<Void> updateCategory(CategoryDTO categoryDTO);

    /**
     * 删除分类
     */
    Result<Void> deleteCategory(Long id);

    /**
     * 根据ID查询分类
     */
    Result<CategoryVO> getCategoryById(Long id);

    /**
     * 根据商家ID查询分类列表
     */
    Result<List<CategoryVO>> listByMerchantId(Long merchantId);

    /**
     * 启用/禁用分类
     */
    Result<Void> updateStatus(Long id, Integer status);
}
